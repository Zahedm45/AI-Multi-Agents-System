import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.*;

/**
 * Enhanced Environmentally-Constrained CBS (EECBS)
 * - Fixed implementation with more efficient conflict resolution and path finding
 * - Uses focal search to balance optimality and efficiency
 * - Includes adaptive suboptimality bounds to find solutions within time constraints
 */
public class EECBS {
    private State initialState;
    private double suboptimalityBound; // W parameter for bounded suboptimality
    private long timeLimit; // in milliseconds
    private long startTime;
    
    // Improved constants for performance
    private static final double DEFAULT_SUBOPTIMALITY = 1.2;  // 20% suboptimality by default
    private static final int MAX_ITERATIONS = 100000; // Hard limit on search iterations
    private static final int TIME_CHECK_INTERVAL = 1000; // Check time every 1000 iterations
    
    // Data structures
    private PriorityQueue<CBSNode> openList; // Sorted by cost
    private PriorityQueue<CBSNode> focalList; // Sorted by conflicts
    
    /**
     * Node for A* pathfinding
     */
    private static class PathNode {
        int position;
        int time;
        int gScore;
        int fScore;
        PathNode parent;
        
        public PathNode(int position, int time) {
            this.position = position;
            this.time = time;
            this.gScore = Integer.MAX_VALUE;
            this.fScore = Integer.MAX_VALUE;
            this.parent = null;
        }
        
        public int getFScore() {
            return fScore;
        }
        
        public String getKey() {
            return position + ":" + time;
        }
    }
    
    /**
     * Creates an EECBS instance with default parameters.
     */
    public EECBS(State initialState) {
        this(initialState, DEFAULT_SUBOPTIMALITY);
    }
    
    /**
     * Creates an EECBS instance with a specified suboptimality bound.
     */
    public EECBS(State initialState, double suboptimalityBound) {
        this.initialState = initialState;
        this.suboptimalityBound = suboptimalityBound;
        this.timeLimit = 30000; // Default 30 seconds
        
        // Initialize priority queues
        this.openList = new PriorityQueue<>(Comparator.comparingInt(CBSNode::getCost));
        this.focalList = new PriorityQueue<>((a, b) -> {
            // First compare by conflicts
            int conflictComparison = Integer.compare(a.conflicts.size(), b.conflicts.size());
            if (conflictComparison != 0) {
                return conflictComparison;
            }
            // If conflicts are equal, break ties by cost
            return Integer.compare(a.getCost(), b.getCost());
        });
    }
    
    /**
     * Sets the time limit for search.
     */
    public void setTimeLimit(long milliseconds) {
        this.timeLimit = milliseconds;
    }
    
    /**
     * Main search method that returns a plan for all agents.
     */
    public Action[][] search() {
        System.err.println("Starting EECBS search with " + initialState.agentPos.length + 
                          " agents, suboptimality: " + suboptimalityBound);
        startTime = System.currentTimeMillis();
        
        // Initialize the root CBS node
        CBSNode root = new CBSNode();
        root.constraints = new ArrayList<>();
        root.state = initialState;
        root.solution = new HashMap<>();
        
        // Find initial paths for each agent
        boolean allPathsFound = true;
        for (int i = 0; i < initialState.agentPos.length; i++) {
            List<PathEntry> path = findInitialPath(i);
            if (path == null) {
                System.err.println("EECBS: Failed to find initial path for agent " + i);
                allPathsFound = false;
                break;
            }
            root.solution.put(i, path);
        }
        
        if (!allPathsFound) {
            System.err.println("EECBS: Cannot find initial paths, trying simpler search");
            // Fall back to standard A* for simplicity
            return new GraphSearch().search(initialState, 
                   new FrontierBestFirst(new HeuristicAStar(initialState)));
        }
        
        // Compute conflicts and cost for root node
        root.computeConflicts();
        
        // Add root to open list
        openList.add(root);
        updateFocalList();
        
        int iterations = 0;
        
        // Main EECBS loop
        while (!openList.isEmpty() && !timeExceeded()) {
            iterations++;
            
            // Check timeout periodically
            if (iterations % TIME_CHECK_INTERVAL == 0) {
                // Adjust suboptimality if needed (increase if running out of time)
                if (timeRatio() > 0.7 && suboptimalityBound < 1.5) {
                    suboptimalityBound += 0.1;
                    updateFocalList();
                    System.err.println("EECBS: Increasing suboptimality to " + suboptimalityBound);
                }
            }
            
            // Enforce iteration limit
            if (iterations > MAX_ITERATIONS) {
                System.err.println("EECBS: Maximum iterations exceeded");
                if (!focalList.isEmpty()) {
                    // Return best solution so far
                    CBSNode best = focalList.peek();
                    return generatePlan(best);
                }
                return null;
            }
            
            // Get node from focal list
            if (focalList.isEmpty()) {
                System.err.println("EECBS: Focal list empty, increasing suboptimality bound");
                suboptimalityBound += 0.2;
                updateFocalList();
                continue;
            }
            
            CBSNode current = focalList.poll();
            openList.remove(current);
            
            if (iterations % 1000 == 0) {
                System.err.println("EECBS: Iteration " + iterations + 
                                  ", Open: " + openList.size() +
                                  ", Focal: " + focalList.size() + 
                                  ", Conflicts: " + current.conflicts.size() +
                                  ", Cost: " + current.getCost());
            }
            
            // Check if we found a solution
            if (current.conflicts.isEmpty()) {
                long duration = System.currentTimeMillis() - startTime;
                System.err.println("EECBS: Solution found in " + iterations + 
                                  " iterations, " + duration + "ms");
                return generatePlan(current);
            }
            
            // Choose the most promising conflict
            Conflict conflict = selectBestConflict(current);
            
            // Generate two child nodes by adding constraints
            for (int a = 0; a < 2; a++) {
                int agentId = (a == 0) ? conflict.agent1 : conflict.agent2;
                
                // Create constraint
                Constraint constraint;
                if (conflict.type == Conflict.Type.VERTEX) {
                    constraint = createVertexConstraint(agentId, conflict.time, conflict.location);
                } else {
                    // Edge constraint
                    constraint = createEdgeConstraint(
                        agentId, conflict.time, 
                        conflict.location, conflict.location2
                    );
                }
                
                // Create child node with new constraint
                CBSNode child = new CBSNode(current);
                child.constraints.add(constraint);
                
                // Find new path for constrained agent
                List<PathEntry> newPath = findPathWithConstraint(
                    agentId, 
                    child.constraints, 
                    getOtherAgentPaths(child.solution, agentId)
                );
                
                if (newPath != null) {
                    // Update solution and compute conflicts
                    child.solution.put(agentId, newPath);
                    child.computeConflicts();
                    
                    // Add to open list
                    openList.add(child);
                    
                    // Check if it belongs in focal list
                    if (child.getCost() <= getOpenListBound()) {
                        focalList.add(child);
                    }
                }
            }
        }
        
        // If we reach here, either time limit exceeded or open list emptied
        System.err.println("EECBS: Search terminated after " + iterations + " iterations");
        
        // Return best solution found even if it has conflicts
        if (!focalList.isEmpty()) {
            CBSNode best = focalList.peek();
            System.err.println("EECBS: Returning best partial solution with " + 
                              best.conflicts.size() + " conflicts");
            return generatePlan(best);
        }
        
        return null;
    }
    
    /**
     * Selects the best conflict to resolve based on heuristics.
     * Prioritizes conflicts that appear early in the plans.
     */
    private Conflict selectBestConflict(CBSNode node) {
        if (node.conflicts.isEmpty()) {
            return null;
        }
        
        // Simple heuristic: choose the earliest conflict
        Conflict earliest = node.conflicts.get(0);
        for (Conflict conflict : node.conflicts) {
            if (conflict.time < earliest.time) {
                earliest = conflict;
            }
        }
        
        return earliest;
    }
    
    /**
     * Finds a path for an agent while respecting constraints.
     */
    private List<PathEntry> findInitialPath(int agentId) {
        // Make sure agentId is within valid range
        if (agentId < 0 || agentId >= initialState.agentPos.length) {
            System.err.println("EECBS: Invalid agent ID: " + agentId + " (max: " + (initialState.agentPos.length - 1) + ")");
            return null;
        }
        
        // First, try to find a path to the goal
        Goal agentGoal = null;
        for (Goal goal : State.agentGoals) {
            if (goal.name == State.agents[agentId].numChar) {
                agentGoal = goal;
                break;
            }
        }
        
        if (agentGoal == null) {
            System.err.println("EECBS: No goal found for agent " + agentId);
            return null; // No goal found
        }
        
        int startPos = initialState.agentPos[agentId];
        int goalPos = agentGoal.flattenedIdx;
        
        return findShortestPath(startPos, goalPos, new ArrayList<>(), new HashMap<>());
    }
    
    /**
     * Finds a path for an agent with the given constraints, avoiding other agents.
     */
    private List<PathEntry> findPathWithConstraint(
            int agentId, 
            List<Constraint> constraints,
            Map<Integer, List<PathEntry>> otherPaths) {
            
        // Find the agent's goal
        Goal agentGoal = null;
        for (Goal goal : State.agentGoals) {
            if (goal.name == State.agents[agentId].numChar) {
                agentGoal = goal;
                break;
            }
        }
        
        if (agentGoal == null) {
            return null; // No goal found
        }
        
        int startPos = initialState.agentPos[agentId];
        int goalPos = agentGoal.flattenedIdx;
        
        return findShortestPath(startPos, goalPos, constraints, otherPaths);
    }
    
    /**
     * Returns all paths except for the specified agent's.
     */
    private Map<Integer, List<PathEntry>> getOtherAgentPaths(
            Map<Integer, List<PathEntry>> allPaths, int excludeAgentId) {
        Map<Integer, List<PathEntry>> result = new HashMap<>();
        for (int agentId : allPaths.keySet()) {
            if (agentId != excludeAgentId) {
                result.put(agentId, allPaths.get(agentId));
            }
        }
        return result;
    }
    
    /**
     * Converts a CBS node's solution to an action plan.
     */
    private Action[][] generatePlan(CBSNode node) {
        // Determine max path length
        int maxLength = 0;
        for (List<PathEntry> path : node.solution.values()) {
            if (path != null) {
                maxLength = Math.max(maxLength, path.size());
            }
        }
        
        if (maxLength == 0) {
            System.err.println("EECBS: No valid paths in solution");
            return null;
        }
        
        // Create action array
        Action[][] actions = new Action[initialState.agentPos.length][maxLength];
        
        // Fill with NoOp by default
        for (int i = 0; i < actions.length; i++) {
            for (int j = 0; j < actions[i].length; j++) {
                actions[i][j] = Action.NoOp;
            }
        }
        
        // Add actual actions
        for (int agentId : node.solution.keySet()) {
            if (agentId < 0 || agentId >= initialState.agentPos.length) {
                System.err.println("EECBS: Invalid agent ID in solution: " + agentId);
                continue;
            }
            
            List<PathEntry> path = node.solution.get(agentId);
            if (path == null || path.isEmpty()) {
                System.err.println("EECBS: Empty path for agent " + agentId);
                continue;
            }
            
            int currentPos = initialState.agentPos[agentId];
            
            for (int t = 0; t < path.size() - 1 && t < maxLength - 1; t++) {
                if (t + 1 < path.size()) {
                    int nextPos = path.get(t + 1).location;
                    actions[agentId][t] = getAction(currentPos, nextPos);
                    currentPos = nextPos;
                }
            }
        }
        
        return actions;
    }
    
    /**
     * Determines the action needed to move from one position to another.
     */
    private Action getAction(int from, int to) {
        if (from == to) {
            return Action.NoOp;
        }
        
        int[] fromRC = Util.unflattenedIdx(from);
        int[] toRC = Util.unflattenedIdx(to);
        
        if (fromRC[0] + 1 == toRC[0]) return Action.MoveS;
        if (fromRC[0] - 1 == toRC[0]) return Action.MoveN;
        if (fromRC[1] + 1 == toRC[1]) return Action.MoveE;
        if (fromRC[1] - 1 == toRC[1]) return Action.MoveW;
        
        return Action.NoOp; // Default fallback
    }
    
    /**
     * Check if we have exceeded the time limit
     */
    private boolean timeExceeded() {
        return System.currentTimeMillis() - startTime > timeLimit;
    }
    
    /**
     * Update the focal list based on the current open list and suboptimality bound
     */
    private void updateFocalList() {
        if (openList.isEmpty()) return;
        
        // Get the best cost in the open list
        int bestCost = openList.peek().getCost();
        int threshold = (int)(bestCost * suboptimalityBound);
        
        // Clear the focal list
        focalList.clear();
        
        // Add all nodes from the open list that are within the suboptimality bound
        for (CBSNode node : openList) {
            if (node.getCost() <= threshold) {
                focalList.add(node);
            }
        }
    }
    
    /**
     * Calculate the time ratio
     */
    private double timeRatio() {
        return (double)(System.currentTimeMillis() - startTime) / timeLimit;
    }
    
    /**
     * Finds the shortest path between two positions with constraints.
     */
    private List<PathEntry> findShortestPath(
            int startPos, int goalPos, 
            List<Constraint> constraints,
            Map<Integer, List<PathEntry>> otherPaths) {
            
        // Use A* search
        PriorityQueue<PathNode> openList = new PriorityQueue<>(
            Comparator.comparingInt(PathNode::getFScore)
        );
        
        Map<String, PathNode> allNodes = new HashMap<>();
        Set<String> closedSet = new HashSet<>();
        
        // Create start node
        PathNode startNode = new PathNode(startPos, 0);
        startNode.gScore = 0;
        startNode.fScore = manhattanDistance(startPos, goalPos);
        
        // Add start node to open list
        openList.add(startNode);
        allNodes.put(startNode.getKey(), startNode);
        
        int iterations = 0;
        int maxIterations = 10000; // Prevent infinite search
        
        while (!openList.isEmpty() && iterations < maxIterations) {
            iterations++;
            
            // Get node with lowest f-score
            PathNode current = openList.poll();
            
            // Check if we've reached the goal
            if (current.position == goalPos) {
                return reconstructPath(current);
            }
            
            // Add to closed set
            String currentKey = current.getKey();
            if (closedSet.contains(currentKey)) {
                continue;
            }
            
            closedSet.add(currentKey);
            
            // Generate neighbors
            List<Integer> neighbors = getNeighbors(current.position);
            neighbors.add(current.position); // Allow waiting in place
            
            for (int neighbor : neighbors) {
                // Skip if this violates a constraint
                if (violatesConstraint(current.position, neighbor, current.time + 1, constraints)) {
                    continue;
                }
                
                // Skip if this conflicts with other agents' paths
                if (conflictsWithOtherPaths(neighbor, current.time + 1, otherPaths)) {
                    continue;
                }
                
                // Create new node
                PathNode neighborNode = new PathNode(neighbor, current.time + 1);
                neighborNode.parent = current;
                
                // Calculate scores
                int tentativeGScore = current.gScore + 1;
                
                String neighborKey = neighborNode.getKey();
                if (closedSet.contains(neighborKey)) {
                    continue;
                }
                
                PathNode existingNode = allNodes.get(neighborKey);
                if (existingNode == null || tentativeGScore < existingNode.gScore) {
                    // This is a better path to neighbor
                    neighborNode.gScore = tentativeGScore;
                    neighborNode.fScore = tentativeGScore + manhattanDistance(neighbor, goalPos);
                    
                    // Add or update in open list
                    if (existingNode != null) {
                        openList.remove(existingNode);
                    }
                    
                    openList.add(neighborNode);
                    allNodes.put(neighborKey, neighborNode);
                }
            }
        }
        
        // If we get here, no path was found
        return null;
    }
    
    /**
     * Returns valid neighbor positions for a given position.
     */
    private List<Integer> getNeighbors(int position) {
        List<Integer> neighbors = new ArrayList<>(4);
        int[] rc = Util.unflattenedIdx(position);
        int r = rc[0];
        int c = rc[1];
        
        // Check each direction
        if (r > 0 && !isWall(r - 1, c)) {
            neighbors.add(Util.flattenedIdx(r - 1, c)); // North
        }
        
        if (r < Main.numRows - 1 && !isWall(r + 1, c)) {
            neighbors.add(Util.flattenedIdx(r + 1, c)); // South
        }
        
        if (c > 0 && !isWall(r, c - 1)) {
            neighbors.add(Util.flattenedIdx(r, c - 1)); // West
        }
        
        if (c < Main.numCols - 1 && !isWall(r, c + 1)) {
            neighbors.add(Util.flattenedIdx(r, c + 1)); // East
        }
        
        return neighbors;
    }
    
    /**
     * Checks if a position is a wall.
     */
    private boolean isWall(int r, int c) {
        int idx = Util.flattenedIdx(r, c);
        return initialState.cells[idx].wall;
    }
    
    /**
     * Calculates Manhattan distance between two positions.
     */
    private int manhattanDistance(int pos1, int pos2) {
        int[] rc1 = Util.unflattenedIdx(pos1);
        int[] rc2 = Util.unflattenedIdx(pos2);
        return Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
    }
    
    /**
     * Checks if a move violates any constraints.
     */
    private boolean violatesConstraint(int from, int to, int time, List<Constraint> constraints) {
        for (Constraint constraint : constraints) {
            if (constraint.time == time) {
                if (constraint.type == Constraint.Type.VERTEX && constraint.location == to) {
                    return true;
                } else if (constraint.type == Constraint.Type.EDGE && 
                          constraint.location == from && 
                          constraint.location2 == to) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Checks if a position conflicts with other agents' paths.
     */
    private boolean conflictsWithOtherPaths(int location, int time, Map<Integer, List<PathEntry>> otherPaths) {
        for (List<PathEntry> path : otherPaths.values()) {
            if (time < path.size()) {
                PathEntry entry = path.get(time);
                if (entry.location == location) {
                    return true;
                }
                
                // Check for edge conflicts too (swapping positions)
                if (time > 0 && time < path.size()) {
                    PathEntry prevEntry = path.get(time - 1);
                    if (prevEntry.location == location && entry.location == location) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Reconstructs a path from the goal node.
     */
    private List<PathEntry> reconstructPath(PathNode goalNode) {
        List<PathEntry> path = new ArrayList<>();
        
        PathNode current = goalNode;
        while (current != null) {
            path.add(0, new PathEntry(current.position, current.time));
            current = current.parent;
        }
        
        return path;
    }
    
    /**
     * CBS Node representing a node in the high-level search tree
     */
    private class CBSNode {
        private State state;
        private List<Constraint> constraints;
        private Map<Integer, List<PathEntry>> solution;
        private int cost;
        private List<Conflict> conflicts;
        private CBSNode parent;
        
        public CBSNode() {
            this.constraints = new ArrayList<>();
            this.solution = new HashMap<>();
            this.cost = 0;
            this.conflicts = new ArrayList<>();
        }
        
        // Deep copy constructor
        public CBSNode(CBSNode other) {
            this.state = other.state; // We're not changing the state, so reference is fine
            this.constraints = new ArrayList<>(other.constraints);
            this.solution = new HashMap<>(other.solution);
            this.cost = other.cost;
            this.conflicts = new ArrayList<>(other.conflicts);
            this.parent = other;
        }
        
        public int getCost() {
            return cost;
        }
        
        /**
         * Check if all agents have valid paths
         */
        public boolean isValid() {
            return solution.size() == state.agentPos.length;
        }
        
        /**
         * Compute initial paths for all agents
         */
        public void computeInitialPaths() {
            for (int i = 0; i < state.agentPos.length; i++) {
                boolean success = computeSingleAgentPath(i);
                if (!success) {
                    System.err.println("EECBS: Failed to find path for agent " + i);
                }
            }
            
            // After computing all paths, calculate conflicts
            computeConflicts();
        }
        
        /**
         * Calculate conflicts between all agent paths
         */
        void computeConflicts() {
            conflicts.clear();
            
            // For each pair of agents
            for (int i = 0; i < state.agentPos.length; i++) {
                for (int j = i + 1; j < state.agentPos.length; j++) {
                    List<PathEntry> path1 = solution.get(i);
                    List<PathEntry> path2 = solution.get(j);
                    
                    if (path1 == null || path2 == null) continue;
                    
                    // Check for conflicts up to the maximum time step
                    int maxTimeSteps = Math.max(path1.size(), path2.size());
                    
                    for (int t = 0; t < maxTimeSteps; t++) {
                        // Get positions at time t, or last position if path ended
                        PathEntry pos1 = t < path1.size() ? path1.get(t) : 
                                        path1.get(path1.size() - 1);
                        PathEntry pos2 = t < path2.size() ? path2.get(t) : 
                                        path2.get(path2.size() - 1);
                        
                        // Check for vertex conflict (same position)
                        if (pos1.location == pos2.location) {
                            conflicts.add(new Conflict(i, j, t, pos1.location, Conflict.Type.VERTEX));
                        }
                        
                        // Check for edge conflict (agents swap positions)
                        if (t > 0) {
                            PathEntry prev1 = t - 1 < path1.size() ? path1.get(t - 1) : 
                                            path1.get(path1.size() - 1);
                            PathEntry prev2 = t - 1 < path2.size() ? path2.get(t - 1) : 
                                            path2.get(path2.size() - 1);
                            
                            if (pos1.location == prev2.location && 
                                pos2.location == prev1.location) {
                                conflicts.add(new Conflict(i, j, t, prev1.location, 
                                                          Conflict.Type.EDGE, pos1.location));
                            }
                        }
                    }
                }
            }
        }
        
        /**
         * Compute a path for a single agent considering constraints
         */
        private boolean computeSingleAgentPath(int agentId) {
            // Find relevant constraints for this agent
            List<Constraint> agentConstraints = new ArrayList<>();
            for (Constraint c : constraints) {
                if (c.agentId == agentId) {
                    agentConstraints.add(c);
                }
            }
            
            // Create a specialized frontier for single-agent pathfinding
            SingleAgentFrontier frontier = new SingleAgentFrontier(state, agentId, agentConstraints);
            
            // Find a path for this agent
            List<PathEntry> path = frontier.findPath();
            if (path == null) {
                return false;
            }
            
            // Update the agent's path
            solution.put(agentId, path);
            
            // Update the cost (sum of path lengths)
            recalculateCost();
            
            return true;
        }
        
        /**
         * Recalculate the cost of the solution (sum of path lengths)
         */
        private void recalculateCost() {
            cost = 0;
            for (List<PathEntry> path : solution.values()) {
                cost += path.size() - 1; // Length of the path (minus 1 since the first step is t=0)
            }
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            CBSNode other = (CBSNode) obj;
            
            // Compare the constraint sets
            if (this.constraints.size() != other.constraints.size()) {
                return false;
            }
            
            // Deep comparison of constraints
            for (Constraint c1 : this.constraints) {
                boolean found = false;
                for (Constraint c2 : other.constraints) {
                    if (c1.equals(c2)) {
                        found = true;
                        break;
                    }
                }
                if (!found) return false;
            }
            
            return true;
        }
        
        @Override
        public int hashCode() {
            return constraints.hashCode();
        }
    }
    
    /**
     * Frontier for single-agent pathfinding with constraints
     */
    private class SingleAgentFrontier {
        private State state;
        private int agentId;
        private List<Constraint> constraints;
        private Int2IntMap distances;
        
        public SingleAgentFrontier(State state, int agentId, List<Constraint> constraints) {
            this.state = state;
            this.agentId = agentId;
            this.constraints = constraints;
        }
        
        /**
         * Find a path for the agent while respecting constraints
         * Uses A* search with Manhattan distance heuristic
         */
        public List<PathEntry> findPath() {
            // Initial position
            int startPos = state.agentPos[agentId];
            
            // Find goal for this agent
            int goalPos = -1;
            for (Goal goal : State.agentGoals) {
                if (goal.name == State.agents[agentId].numChar) {
                    goalPos = goal.flattenedIdx;
                    break;
                }
            }
            
            if (goalPos == -1) {
                // If agent has no goal, just stay in place
                List<PathEntry> path = new ArrayList<>();
                path.add(new PathEntry(startPos, 0));
                return path;
            }
            
            // A* data structures
            PriorityQueue<PathNode> openSet = new PriorityQueue<>(
                Comparator.comparingInt(PathNode::getFScore)
            );
            Set<String> closedSet = new HashSet<>();
            Map<String, PathNode> allNodes = new HashMap<>();
            
            // Start node
            PathNode startNode = new PathNode(startPos, 0);
            startNode.gScore = 0;
            startNode.fScore = manhattanDistance(startPos, goalPos);
            
            openSet.add(startNode);
            allNodes.put(startNode.getKey(), startNode);
            
            int maxIterations = 10000;
            int iterations = 0;
            
            while (!openSet.isEmpty() && iterations < maxIterations) {
                iterations++;
                
                PathNode current = openSet.poll();
                
                // Check if we've reached the goal
                if (current.position == goalPos) {
                    return reconstructPath(current);
                }
                
                // Add to closed set
                closedSet.add(current.getKey());
                
                // Explore neighbors
                List<Integer> neighbors = getNeighbors(current.position);
                for (int nextPos : neighbors) {
                    // Skip if the neighbor is a wall
                    if (State.cells[nextPos].wall) continue;
                    
                    // Skip if this would violate a constraint
                    if (violatesConstraint(current.position, nextPos, current.time + 1)) {
                        continue;
                    }
                    
                    int newG = current.gScore + 1;
                    PathNode neighbor = new PathNode(nextPos, current.time + 1);
                    neighbor.gScore = newG;
                    neighbor.fScore = newG + manhattanDistance(nextPos, goalPos);
                    neighbor.parent = current;
                    
                    String neighborKey = neighbor.getKey();
                    
                    if (closedSet.contains(neighborKey)) {
                        continue;
                    }
                    
                    PathNode existingNode = allNodes.get(neighborKey);
                    if (existingNode == null || newG < existingNode.gScore) {
                        // This is a better path, update or add
                        allNodes.put(neighborKey, neighbor);
                        openSet.add(neighbor);
                    }
                }
                
                // Also consider waiting at the current position
                if (!violatesConstraint(current.position, current.position, current.time + 1)) {
                    int newG = current.gScore + 1;
                    PathNode waitNode = new PathNode(current.position, current.time + 1);
                    waitNode.gScore = newG;
                    waitNode.fScore = newG + manhattanDistance(current.position, goalPos);
                    waitNode.parent = current;
                    
                    String waitKey = waitNode.getKey();
                    
                    if (!closedSet.contains(waitKey)) {
                        PathNode existingNode = allNodes.get(waitKey);
                        if (existingNode == null || newG < existingNode.gScore) {
                            allNodes.put(waitKey, waitNode);
                            openSet.add(waitNode);
                        }
                    }
                }
            }
            
            System.err.println("EECBS: Path finding for agent " + agentId + " failed after " + iterations + " iterations");
            return null;
        }
        
        /**
         * Check if a move from one position to another at a specific time violates any constraint
         */
        private boolean violatesConstraint(int from, int to, int time) {
            for (Constraint c : constraints) {
                if (c.time == time) {
                    if (c.type == Constraint.Type.VERTEX && c.location == to) {
                        return true;
                    } else if (c.type == Constraint.Type.EDGE && 
                               c.location == from && c.location2 == to) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        /**
         * Get neighboring positions
         */
        private List<Integer> getNeighbors(int position) {
            List<Integer> neighbors = new ArrayList<>();
            int[] rc = Util.unflattenedIdx(position);
            int r = rc[0];
            int c = rc[1];
            
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] dir : directions) {
                int nr = r + dir[0];
                int nc = c + dir[1];
                
                // Check bounds
                if (nr >= 0 && nr < Main.numRows && nc >= 0 && nc < Main.numCols) {
                    int nextPos = Util.flattenedIdx(nr, nc);
                    neighbors.add(nextPos);
                }
            }
            
            return neighbors;
        }
        
        /**
         * Calculate Manhattan distance between two positions
         */
        private int manhattanDistance(int pos1, int pos2) {
            int[] rc1 = Util.unflattenedIdx(pos1);
            int[] rc2 = Util.unflattenedIdx(pos2);
            return Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
        }
        
        /**
         * Reconstruct the path from the goal node
         */
        private List<PathEntry> reconstructPath(PathNode goalNode) {
            List<PathEntry> path = new ArrayList<>();
            PathNode current = goalNode;
            
            while (current != null) {
                path.add(0, new PathEntry(current.position, current.time));
                current = current.parent;
            }
            
            return path;
        }
    }
    
    /**
     * Entry in a path, with position and time
     */
    private static class PathEntry {
        int location;
        int time;
        
        public PathEntry(int location, int time) {
            this.location = location;
            this.time = time;
        }
    }
    
    /**
     * Constraint for CBS
     */
    private static class Constraint {
        enum Type { VERTEX, EDGE }
        
        int agentId;
        int time;
        int location;
        Type type;
        int location2; // For edge constraints
        
        public Constraint(int agentId, int time, int location, Type type) {
            this.agentId = agentId;
            this.time = time;
            this.location = location;
            this.type = type;
            this.location2 = -1;
        }
        
        public Constraint(int agentId, int time, int location, Type type, int location2) {
            this(agentId, time, location, type);
            this.location2 = location2;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Constraint other = (Constraint) obj;
            return agentId == other.agentId && 
                   time == other.time && 
                   location == other.location && 
                   type == other.type && 
                   location2 == other.location2;
        }
        
        @Override
        public int hashCode() {
            int result = 17;
            result = 31 * result + agentId;
            result = 31 * result + time;
            result = 31 * result + location;
            result = 31 * result + type.hashCode();
            result = 31 * result + location2;
            return result;
        }
    }
    
    /**
     * Conflict between two agents
     */
    private static class Conflict {
        enum Type { VERTEX, EDGE }
        
        int agent1;
        int agent2;
        int time;
        int location;
        Type type;
        int location2; // For edge conflicts
        
        public Conflict(int agent1, int agent2, int time, int location, Type type) {
            this.agent1 = agent1;
            this.agent2 = agent2;
            this.time = time;
            this.location = location;
            this.type = type;
            this.location2 = -1;
        }
        
        public Conflict(int agent1, int agent2, int time, int location, Type type, int location2) {
            this(agent1, agent2, time, location, type);
            this.location2 = location2;
        }
    }
    
    // Fix constraint constructor to include type
    private Constraint createVertexConstraint(int agentId, int time, int location) {
        return new Constraint(agentId, time, location, Constraint.Type.VERTEX);
    }
    
    private Constraint createEdgeConstraint(int agentId, int time, int from, int to) {
        return new Constraint(agentId, time, from, Constraint.Type.EDGE, to);
    }
    
    /**
     * Calculate bounds for the open list based on the current suboptimality factor
     */
    private int getOpenListBound() {
        if (openList.isEmpty()) return Integer.MAX_VALUE;
        
        int bestCost = openList.peek().getCost();
        return (int)(bestCost * suboptimalityBound);
    }
}