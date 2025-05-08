import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.*;

/**
 * HierarchicalSearch implements a divide-and-conquer approach to multi-agent path finding.
 * It works by:
 * 1. Partitioning the environment into regions
 * 2. Assigning agents to regions
 * 3. Solving each region independently
 * 4. Merging solutions and resolving conflicts
 */
public class HierarchicalSearch {
    private State initialState;
    private final int numRegions;
    private List<Region> regions;
    private final int agentThreshold = 5; // Maximum number of agents per region
    
    public HierarchicalSearch(State initialState) {
        this.initialState = initialState;
        
        // Determine number of regions based on number of agents
        int numAgents = initialState.agentPos.length;
        this.numRegions = Math.max(2, (int) Math.ceil((double) numAgents / agentThreshold));
        System.err.println("Creating " + numRegions + " regions for " + numAgents + " agents");
        
        this.regions = new ArrayList<>(numRegions);
    }
    
    /**
     * Main method to find a solution using hierarchical search
     */
    public Action[][] search() {
        System.err.println("Starting hierarchical search...");
        // Step 1: Partition the environment into regions
        partitionEnvironment();
        
        // Step 2: Assign agents and goals to regions
        assignAgentsToRegions();
        
        // Step 3: Solve each region independently
        List<Action[][]> regionalPlans = solveRegions();
        
        // Step 4: Merge solutions and resolve conflicts
        Action[][] mergedPlan = mergePlans(regionalPlans);
        
        return mergedPlan;
    }
    
    /**
     * Partition the environment into regions using spectral clustering
     */
    private void partitionEnvironment() {
        // Create regions using distance information
        System.err.println("Partitioning environment into " + numRegions + " regions");
        
        // 1. Create connectivity graph for the environment
        int[][] distances = createDistanceMatrix();
        
        // 2. Use k-means to partition the environment
        int[] cellAssignments = kmeansClustering(distances);
        
        // 3. Create region objects
        for (int i = 0; i < numRegions; i++) {
            regions.add(new Region(i));
        }
        
        // 4. Assign cells to regions
        Cell[] cells = State.cells;
        for (int i = 0; i < cells.length; i++) {
            if (!cells[i].wall) {
                int regionId = cellAssignments[i];
                regions.get(regionId).addCell(i);
            }
        }
        
        System.err.println("Environment partitioned into " + regions.size() + " regions");
        for (Region region : regions) {
            System.err.println("Region " + region.id + " has " + region.cells.size() + " cells");
        }
    }
    
    /**
     * Create distance matrix for cells
     */
    private int[][] createDistanceMatrix() {
        int numberOfCells = Main.numberOfCells;
        int[][] distances = new int[numberOfCells][numberOfCells];
        
        for (int i = 0; i < numberOfCells; i++) {
            for (int j = 0; j < numberOfCells; j++) {
                if (i == j) {
                    distances[i][j] = 0;
                } else {
                    Int2IntMap distMap = Main.distances.get(i);
                    if (distMap != null && distMap.containsKey(j)) {
                        distances[i][j] = distMap.get(j);
                    } else {
                        distances[i][j] = Integer.MAX_VALUE;
                    }
                }
            }
        }
        
        return distances;
    }
    
    /**
     * Use k-means clustering to partition the environment
     */
    private int[] kmeansClustering(int[][] distances) {
        int numberOfCells = Main.numberOfCells;
        int[] assignments = new int[numberOfCells];
        Arrays.fill(assignments, -1);
        
        // Initialize centroids randomly from non-wall cells
        List<Integer> nonWallCells = new ArrayList<>();
        for (int i = 0; i < State.cells.length; i++) {
            if (!State.cells[i].wall) {
                nonWallCells.add(i);
            }
        }
        
        if (nonWallCells.size() < numRegions) {
            // If we have fewer non-wall cells than regions, adjust the number of regions
            System.err.println("Warning: Fewer non-wall cells than regions. Adjusting number of regions.");
            return new int[numberOfCells]; // All cells assigned to region 0
        }
        
        // Shuffle to get random centroids
        Collections.shuffle(nonWallCells);
        int[] centroids = new int[numRegions];
        for (int i = 0; i < numRegions; i++) {
            centroids[i] = nonWallCells.get(i);
        }
        
        boolean changed = true;
        int maxIterations = 20;
        int iteration = 0;
        
        while (changed && iteration < maxIterations) {
            changed = false;
            
            // Assign cells to centroids
            for (int cell : nonWallCells) {
                int minDist = Integer.MAX_VALUE;
                int bestRegion = 0;
                
                for (int r = 0; r < numRegions; r++) {
                    int centroid = centroids[r];
                    int dist = distances[cell][centroid];
                    if (dist < minDist) {
                        minDist = dist;
                        bestRegion = r;
                    }
                }
                
                if (assignments[cell] != bestRegion) {
                    assignments[cell] = bestRegion;
                    changed = true;
                }
            }
            
            // Update centroids
            for (int r = 0; r < numRegions; r++) {
                List<Integer> regionCells = new ArrayList<>();
                for (int cell : nonWallCells) {
                    if (assignments[cell] == r) {
                        regionCells.add(cell);
                    }
                }
                
                if (!regionCells.isEmpty()) {
                    int bestCentroid = findMedianCell(regionCells, distances);
                    centroids[r] = bestCentroid;
                }
            }
            
            iteration++;
        }
        
        System.err.println("K-means clustering completed in " + iteration + " iterations");
        return assignments;
    }
    
    /**
     * Find the median cell in a region (cell with minimum average distance to others)
     */
    private int findMedianCell(List<Integer> cells, int[][] distances) {
        int bestCell = cells.get(0);
        double minAvgDist = Double.MAX_VALUE;
        
        for (int candidate : cells) {
            double sumDist = 0;
            for (int other : cells) {
                sumDist += distances[candidate][other];
            }
            double avgDist = sumDist / cells.size();
            
            if (avgDist < minAvgDist) {
                minAvgDist = avgDist;
                bestCell = candidate;
            }
        }
        
        return bestCell;
    }
    
    /**
     * Assign agents and their related boxes and goals to regions 
     */
    private void assignAgentsToRegions() {
        System.err.println("Assigning agents to regions...");
        int[] agentPos = initialState.agentPos;
        Agent[] agents = State.agents;
        Box[] boxes = State.boxes;
        int[] boxPos = initialState.boxPos;
        
        // Count agents per region initially
        int[] agentCounts = new int[numRegions];
        
        // First pass: determine initial region assignments based on agent positions
        for (int i = 0; i < agentPos.length; i++) {
            int cellIdx = agentPos[i];
            Agent agent = agents[i];
            
            // Find which region contains this cell
            for (Region region : regions) {
                if (region.cells.contains(cellIdx)) {
                    region.addAgent(i);
                    agentCounts[region.id]++;
                    break;
                }
            }
        }
        
        // Balance agents across regions if needed
        balanceAgentDistribution(agentCounts);
        
        // Now assign boxes and goals related to each agent's color
        for (Region region : regions) {
            for (int agentIdx : region.agentIndices) {
                Color agentColor = agents[agentIdx].color;
                
                // Find boxes of this agent's color
                for (int b = 0; b < boxPos.length; b++) {
                    if (boxes[b].color == agentColor) {
                        region.addBox(b);
                    }
                }
                
                // Find goals for this agent's color
                for (Goal goal : State.goals) {
                    if (goal.type == GoalType.agent && goal.name == agents[agentIdx].numChar) {
                        region.addGoal(goal);
                    } else if (goal.type == GoalType.box) {
                        for (int boxIdx : region.boxIndices) {
                            if (boxes[boxIdx].name == goal.name && boxes[boxIdx].color == agentColor) {
                                region.addGoal(goal);
                                break;
                            }
                        }
                    }
                }
            }
        }
        
        // Ensure all goals are assigned to at least one region
        assignRemainingGoals();
        
        System.err.println("Agent assignment completed");
        for (Region region : regions) {
            System.err.println("Region " + region.id + " has " + region.agentIndices.size() + 
                              " agents, " + region.boxIndices.size() + " boxes, " + 
                              region.goals.size() + " goals");
        }
    }
    
    /**
     * Balance agent distribution across regions
     */
    private void balanceAgentDistribution(int[] agentCounts) {
        int totalAgents = initialState.agentPos.length;
        int avgAgentsPerRegion = totalAgents / numRegions;
        
        for (int iteration = 0; iteration < 5; iteration++) { // Try to balance a few times
            boolean balanced = true;
            
            for (int i = 0; i < numRegions; i++) {
                for (int j = 0; j < numRegions; j++) {
                    if (i == j) continue;
                    
                    // If region i has too many agents and region j has too few
                    if (agentCounts[i] > avgAgentsPerRegion + 1 && 
                        agentCounts[j] < avgAgentsPerRegion) {
                        
                        // Find an agent to move from region i to j
                        Region fromRegion = regions.get(i);
                        Region toRegion = regions.get(j);
                        
                        for (int agentIdx : new ArrayList<>(fromRegion.agentIndices)) {
                            int agentCellIdx = initialState.agentPos[agentIdx];
                            
                            // If this agent is close to region j
                            if (isNearRegion(agentCellIdx, toRegion)) {
                                // Move the agent
                                fromRegion.agentIndices.remove(Integer.valueOf(agentIdx));
                                toRegion.agentIndices.add(agentIdx);
                                agentCounts[i]--;
                                agentCounts[j]++;
                                balanced = false;
                                break;
                            }
                        }
                    }
                }
            }
            
            if (balanced) break;
        }
    }
    
    /**
     * Check if a cell is near a region
     */
    private boolean isNearRegion(int cellIdx, Region region) {
        for (int regionCell : region.cells) {
            Int2IntMap distMap = Main.distances.get(cellIdx);
            if (distMap != null && distMap.containsKey(regionCell) && distMap.get(regionCell) <= 3) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Assign any remaining goals to appropriate regions
     */
    private void assignRemainingGoals() {
        // First, collect all already assigned goals
        Set<Goal> assignedGoals = new HashSet<>();
        for (Region region : regions) {
            assignedGoals.addAll(region.goals);
        }
        
        // Find any unassigned goals
        for (Goal goal : State.goals) {
            if (!assignedGoals.contains(goal)) {
                // Find the closest region to this goal
                Region closestRegion = null;
                int minDistance = Integer.MAX_VALUE;
                
                for (Region region : regions) {
                    for (int cell : region.cells) {
                        Int2IntMap distMap = Main.distances.get(Util.flattenedIdx(goal.row, goal.col));
                        if (distMap != null && distMap.containsKey(cell)) {
                            int dist = distMap.get(cell);
                            if (dist < minDistance) {
                                minDistance = dist;
                                closestRegion = region;
                            }
                        }
                    }
                }
                
                if (closestRegion != null) {
                    closestRegion.addGoal(goal);
                } else {
                    // If no region found with a path to goal, add to first region with space
                    regions.get(0).addGoal(goal);
                }
            }
        }
    }
    
    /**
     * Solve each region independently
     */
    private List<Action[][]> solveRegions() {
        List<Action[][]> regionalPlans = new ArrayList<>(regions.size());
        
        for (Region region : regions) {
            System.err.println("Solving region " + region.id + 
                              " with " + region.agentIndices.size() + " agents");
            
            if (region.agentIndices.isEmpty()) {
                regionalPlans.add(new Action[0][]);
                continue;
            }
            
            // Create a substate for this region
            State regionState = createRegionState(region);
            
            // Choose solver based on number of agents
            Action[][] regionPlan;
            if (region.agentIndices.size() <= 5) {
                // For small regions, use A* search
                System.err.println("Using A* search for region " + region.id);
                Frontier frontier = new FrontierBestFirst(new HeuristicAStar(regionState));
                regionPlan = GraphSearch.search(regionState, frontier);
            } else {
                // For larger regions, use EECBS
                System.err.println("Using EECBS for region " + region.id + " with " + 
                                  region.agentIndices.size() + " agents");
                
                // Create EECBS with appropriate suboptimality bound based on number of agents
                double suboptimalityBound = Math.min(1.0 + (region.agentIndices.size() - 5) * 0.1, 1.8);
                EECBS eecbs = new EECBS(regionState, suboptimalityBound);
                
                // Set reasonable time limit based on problem size
                eecbs.setTimeLimit(15000 + region.agentIndices.size() * 1000);
                
                regionPlan = eecbs.search();
            }
            
            if (regionPlan == null) {
                System.err.println("Failed to solve region " + region.id);
                regionPlan = new Action[0][];
            } else {
                System.err.println("Solved region " + region.id + 
                                  " with plan length " + regionPlan.length);
            }
            
            regionalPlans.add(regionPlan);
        }
        
        return regionalPlans;
    }
    
    /**
     * Create a state for a specific region
     */
    private State createRegionState(Region region) {
        // Create agent positions array
        int[] regionAgentPos = new int[region.agentIndices.size()];
        Agent[] regionAgents = new Agent[region.agentIndices.size()];
        
        for (int i = 0; i < region.agentIndices.size(); i++) {
            int agentIdx = region.agentIndices.get(i);
            regionAgentPos[i] = initialState.agentPos[agentIdx];
            regionAgents[i] = State.agents[agentIdx];
        }
        
        // Create box positions array
        int[] regionBoxPos = new int[region.boxIndices.size()];
        Box[] regionBoxes = new Box[region.boxIndices.size()];
        
        for (int i = 0; i < region.boxIndices.size(); i++) {
            int boxIdx = region.boxIndices.get(i);
            regionBoxPos[i] = initialState.boxPos[boxIdx];
            regionBoxes[i] = State.boxes[boxIdx];
        }
        
        // Create goals
        Goal[] regionGoals = region.goals.toArray(new Goal[0]);
        
        // Split goals into box goals and agent goals
        List<Goal> boxGoalsList = new ArrayList<>();
        List<Goal> agentGoalsList = new ArrayList<>();
        
        for (Goal goal : regionGoals) {
            if (goal.type == GoalType.box) {
                boxGoalsList.add(goal);
            } else if (goal.type == GoalType.agent) {
                agentGoalsList.add(goal);
            }
        }
        
        Goal[] regionBoxGoals = boxGoalsList.toArray(new Goal[0]);
        Goal[] regionAgentGoals = agentGoalsList.toArray(new Goal[0]);
        
        // Create a copy of the cells
        Cell[] cells = new Cell[State.cells.length];
        for (int i = 0; i < cells.length; i++) {
            Cell originalCell = State.cells[i];
            cells[i] = new Cell(originalCell.wall, originalCell.goal());
        }
        
        // Create a new StaticValueKeeper instance with the constructor
        StaticValueKeeper staticValues = new StaticValueKeeper(
            cells, regionAgents, regionBoxes, regionGoals, regionBoxGoals, regionAgentGoals
        );
        
        State regionState = new State(regionAgentPos, regionBoxPos);
        State.setStaticValues(staticValues);
        
        return regionState;
    }
    
    /**
     * Merge regional plans into a single plan, resolving conflicts
     */
    private Action[][] mergePlans(List<Action[][]> regionalPlans) {
        // Find maximum plan length
        int maxPlanLength = 0;
        for (Action[][] plan : regionalPlans) {
            maxPlanLength = Math.max(maxPlanLength, plan.length);
        }
        
        // Create the merged plan with NoOp for non-acting agents
        Action[][] mergedPlan = new Action[maxPlanLength][initialState.agentPos.length];
        
        // Initialize all actions to NoOp
        for (Action[] jointAction : mergedPlan) {
            Arrays.fill(jointAction, Action.NoOp);
        }
        
        // Fill in actions from each region
        for (int r = 0; r < regions.size(); r++) {
            Region region = regions.get(r);
            Action[][] regionPlan = regionalPlans.get(r);
            
            for (int step = 0; step < regionPlan.length; step++) {
                for (int i = 0; i < region.agentIndices.size(); i++) {
                    int globalAgentIdx = region.agentIndices.get(i);
                    mergedPlan[step][globalAgentIdx] = regionPlan[step][i];
                }
            }
        }
        
        // Resolve conflicts in the merged plan
        mergedPlan = resolveConflicts(mergedPlan);
        
        return mergedPlan;
    }
    
    /**
     * Resolve conflicts between agents from different regions
     */
    private Action[][] resolveConflicts(Action[][] plan) {
        System.err.println("Resolving conflicts in merged plan...");
        
        // Simulate plan execution to detect conflicts
        State currentState = initialState;
        List<Action[]> resolvedPlan = new ArrayList<>();
        
        for (Action[] jointAction : plan) {
            // Check if this joint action has conflicts
            while (hasConflicts(currentState, jointAction)) {
                // Resolve conflicts by making conflicting agents wait
                jointAction = resolveStepConflicts(currentState, jointAction);
            }
            
            // Apply the conflict-free joint action
            resolvedPlan.add(jointAction);
            currentState = new State(currentState, jointAction);
        }
        
        return resolvedPlan.toArray(new Action[0][]);
    }
    
    /**
     * Check if a joint action has conflicts in the given state
     */
    private boolean hasConflicts(State state, Action[] jointAction) {
        // Using a similar logic to State.isConflicting but for conflicts in execution
        BitSet occupiedCells = new BitSet(Main.numberOfCells);
        
        for (int i = 0; i < jointAction.length; i++) {
            Action action = jointAction[i];
            int agentPos = state.agentPos[i];
            int[] agentRC = Util.unflattenedIdx(agentPos);
            int agentRow = agentRC[0];
            int agentCol = agentRC[1];
            
            int agentDestRow = agentRow + action.agentRowDelta;
            int agentDestCol = agentCol + action.agentColDelta;
            int agentDestPos = Util.flattenedIdx(agentDestRow, agentDestCol);
            
            switch (action.type) {
                case NoOp:
                    // Check if current position conflicts with another agent's destination
                    if (occupiedCells.get(agentPos)) {
                        return true;
                    }
                    occupiedCells.set(agentPos);
                    break;
                    
                case Move:
                    // Check destination cell
                    if (occupiedCells.get(agentDestPos)) {
                        return true;
                    }
                    occupiedCells.set(agentDestPos);
                    break;
                    
                case Push:
                    // Check agent destination and box destination
                    int boxDestRow = agentDestRow + action.boxRowDelta;
                    int boxDestCol = agentDestCol + action.boxColDelta;
                    int boxDestPos = Util.flattenedIdx(boxDestRow, boxDestCol);
                    
                    if (occupiedCells.get(agentDestPos) || occupiedCells.get(boxDestPos)) {
                        return true;
                    }
                    occupiedCells.set(agentDestPos);
                    occupiedCells.set(boxDestPos);
                    break;
                    
                case Pull:
                    // Check agent destination and current box position
                    int boxRow = agentRow - action.boxRowDelta;
                    int boxCol = agentCol - action.boxColDelta;
                    int boxPos = Util.flattenedIdx(boxRow, boxCol);
                    
                    if (occupiedCells.get(agentDestPos) || occupiedCells.get(boxPos)) {
                        return true;
                    }
                    occupiedCells.set(agentDestPos);
                    occupiedCells.set(agentPos); // Box will move to agent's position
                    break;
            }
        }
        
        return false;
    }
    
    /**
     * Resolve conflicts in a single step by making some agents wait
     */
    private Action[] resolveStepConflicts(State state, Action[] jointAction) {
        Action[] resolvedAction = Arrays.copyOf(jointAction, jointAction.length);
        
        // Detect conflicts and make agents wait
        for (int i = 0; i < jointAction.length; i++) {
            for (int j = i + 1; j < jointAction.length; j++) {
                Action actionI = jointAction[i];
                Action actionJ = jointAction[j];
                
                if (actionI == Action.NoOp || actionJ == Action.NoOp) {
                    continue;
                }
                
                // Check if agents i and j have a conflict
                if (agentsConflict(state, i, j, actionI, actionJ)) {
                    // Choose one agent to wait (lower priority agent)
                    int agentToWait = priorityAgent(i, j);
                    resolvedAction[agentToWait] = Action.NoOp;
                }
            }
        }
        
        return resolvedAction;
    }
    
    /**
     * Check if two agents conflict when performing their actions
     */
    private boolean agentsConflict(State state, int agentI, int agentJ, Action actionI, Action actionJ) {
        int posI = state.agentPos[agentI];
        int posJ = state.agentPos[agentJ];
        int[] coordsI = Util.unflattenedIdx(posI);
        int[] coordsJ = Util.unflattenedIdx(posJ);
        
        int destRowI = coordsI[0] + actionI.agentRowDelta;
        int destColI = coordsI[1] + actionI.agentColDelta;
        int destPosI = Util.flattenedIdx(destRowI, destColI);
        
        int destRowJ = coordsJ[0] + actionJ.agentRowDelta;
        int destColJ = coordsJ[1] + actionJ.agentColDelta;
        int destPosJ = Util.flattenedIdx(destRowJ, destColJ);
        
        // Check direct conflicts (same destination)
        if (destPosI == destPosJ) {
            return true;
        }
        
        // Check swap conflicts (agents swap positions)
        if (destPosI == posJ && destPosJ == posI) {
            return true;
        }
        
        // Check for conflicts with boxes
        if (actionI.type == ActionType.Push) {
            int boxDestRowI = destRowI + actionI.boxRowDelta;
            int boxDestColI = destColI + actionI.boxColDelta;
            int boxDestPosI = Util.flattenedIdx(boxDestRowI, boxDestColI);
            
            if (boxDestPosI == destPosJ || boxDestPosI == posJ) {
                return true;
            }
        }
        
        if (actionJ.type == ActionType.Push) {
            int boxDestRowJ = destRowJ + actionJ.boxRowDelta;
            int boxDestColJ = destColJ + actionJ.boxColDelta;
            int boxDestPosJ = Util.flattenedIdx(boxDestRowJ, boxDestColJ);
            
            if (boxDestPosJ == destPosI || boxDestPosJ == posI) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Determine which agent should wait (lower priority)
     */
    private int priorityAgent(int agentI, int agentJ) {
        // Simple priority scheme: lower agent index has higher priority
        return Math.max(agentI, agentJ);
    }
    
    /**
     * Region class to store information about a partition of the environment
     */
    private class Region {
        int id;
        Set<Integer> cells;
        List<Integer> agentIndices;
        List<Integer> boxIndices;
        List<Goal> goals;
        
        public Region(int id) {
            this.id = id;
            this.cells = new HashSet<>();
            this.agentIndices = new ArrayList<>();
            this.boxIndices = new ArrayList<>();
            this.goals = new ArrayList<>();
        }
        
        public void addCell(int cellIdx) {
            cells.add(cellIdx);
        }
        
        public void addAgent(int agentIdx) {
            agentIndices.add(agentIdx);
        }
        
        public void addBox(int boxIdx) {
            boxIndices.add(boxIdx);
        }
        
        public void addGoal(Goal goal) {
            goals.add(goal);
        }
    }
}