import it.unimi.dsi.fastutil.ints.Int2IntMap;
import java.util.*;

/**
 * CommunicativeSearch implements a collaborative MAPF approach where agents communicate
 * to resolve conflicts more efficiently. Key improvements in this version:
 * 1. More efficient conflict detection and resolution
 * 2. Better prioritization of agents
 * 3. Faster path finding with conflict avoidance
 * 4. Adaptive timeouts for each search phase
 */
public class CommunicativeSearch {
    private State initialState;
    private Map<Integer, AgentPlanner> agentPlanners;
    private int maxPriority;
    private int maxIterations;
    private long timeLimit;
    private long startTime;
    
    // Improved thresholds for different strategies
    private static final int SMALL_AGENT_THRESHOLD = 3;
    private static final int MEDIUM_AGENT_THRESHOLD = 7;
    private static final int LARGE_AGENT_THRESHOLD = 15;
    
    /**
     * Constructor for CommunicativeSearch
     */
    public CommunicativeSearch(State initialState) {
        this.initialState = initialState;
        this.agentPlanners = new HashMap<>();
        this.maxPriority = initialState.agentPos.length;
        this.maxIterations = 100000; // Increased max iterations for complex scenarios
        this.timeLimit = 30000; // 30 seconds default
        
        // Create planners for each agent with improved initialization
        for (int i = 0; i < initialState.agentPos.length; i++) {
            agentPlanners.put(i, new AgentPlanner(initialState, i));
        }
    }
    
    /**
     * Set time limit for the search
     */
    public void setTimeLimit(long milliseconds) {
        this.timeLimit = milliseconds;
    }
    
    /**
     * Main search method - improved with better fallback strategies
     */
    public Action[][] search() {
        startTime = System.currentTimeMillis();
        int numAgents = initialState.agentPos.length;
        System.err.println("Starting communicative search with " + numAgents + " agents");
        
        // Choose appropriate strategy based on agent count with improved thresholds
        if (numAgents <= SMALL_AGENT_THRESHOLD) {
            System.err.println("Using optimized A* search for small agent count");
            return searchImprovedAstar();
        } else if (numAgents <= MEDIUM_AGENT_THRESHOLD) {
            System.err.println("Using improved prioritized planning");
            Action[][] plan = searchPrioritizedPlanning();
            
            // If prioritized planning fails, fall back to CBS
            if (plan == null && !timeExceeded()) {
                System.err.println("Prioritized planning failed. Falling back to CBS.");
                return CBS.search(initialState, 
                       new FrontierBestFirst(new HeuristicAStar(initialState)));
            }
            return plan;
        } else if (numAgents <= LARGE_AGENT_THRESHOLD) {
            System.err.println("Using full communicative search with conflict resolution");
            Action[][] plan = searchWithCommunication();
            
            // If communication-based search fails, try EECBS approach
            if (plan == null && !timeExceeded()) {
                System.err.println("Communication-based search failed. Trying EECBS approach.");
                EECBS eecbs = new EECBS(initialState, 1.3); // Allow 30% suboptimality
                eecbs.setTimeLimit(remainingTime());
                return eecbs.search();
            }
            return plan;
        } else {
            // For very large agent counts, go straight to EECBS with higher suboptimality
            System.err.println("Large agent count detected. Using EECBS with higher suboptimality.");
            EECBS eecbs = new EECBS(initialState, 1.5); // Allow 50% suboptimality
            eecbs.setTimeLimit(timeLimit);
            return eecbs.search();
        }
    }
    
    /**
     * Improved A* search for problems with few agents
     */
    private Action[][] searchImprovedAstar() {
        System.err.println("Using A* search with enhanced heuristic");
        // Use enhanced A* with a specialized heuristic for small agent problems
        Frontier frontier = new FrontierBestFirst(new SmallProblemHeuristic(initialState));
        return GraphSearch.search(initialState, frontier);
    }
    
    /**
     * Enhanced heuristic for small problems that avoids many node expansions
     */
    private class SmallProblemHeuristic extends Heuristic {
        public SmallProblemHeuristic(State initialState) {
            super(initialState);
        }
        
        @Override
        public int f(State state) {
            return state.g() + h(state);
        }
        
        // Custom heuristic with conflict awareness
        private int h(State state) {
            int sum = 0;
            
            // Sum Manhattan distances of each agent to its goal
            for (int i = 0; i < state.agentPos.length; i++) {
                int agentPos = state.agentPos[i];
                
                // Find goal for this agent
                for (Goal goal : State.agentGoals) {
                    if (goal.name == State.agents[i].numChar) {
                        int goalPos = goal.flattenedIdx;
                        int[] agentRC = Util.unflattenedIdx(agentPos);
                        int[] goalRC = Util.unflattenedIdx(goalPos);
                        int distance = Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
                        sum += distance;
                        break;
                    }
                }
            }
            
            // Add penalty for agent proximity - penalize configurations that lead to conflicts
            for (int i = 0; i < state.agentPos.length; i++) {
                for (int j = i + 1; j < state.agentPos.length; j++) {
                    int pos1 = state.agentPos[i];
                    int pos2 = state.agentPos[j];
                    
                    int[] rc1 = Util.unflattenedIdx(pos1);
                    int[] rc2 = Util.unflattenedIdx(pos2);
                    int distance = Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
                    
                    // Penalize very close agents more severely
                    if (distance == 0) {
                        sum += 10; // Severe penalty for same position
                    } else if (distance == 1) {
                        sum += 5;  // High penalty for adjacent positions
                    } else if (distance == 2) {
                        sum += 2;  // Moderate penalty for nearby positions
                    }
                }
            }
            
            return sum;
        }
    }
    
    /**
     * Prioritized planning for medium-sized problems - improved implementation
     */
    private Action[][] searchPrioritizedPlanning() {
        // Calculate better agent priorities
        List<Integer> agentOrder = calculateImprovedAgentPriorities();
        
        // Plan for each agent in order
        Map<Integer, List<PathEntry>> agentPaths = new HashMap<>();
        
        // Generate individual paths in priority order
        for (int agentId : agentOrder) {
            AgentPlanner planner = agentPlanners.get(agentId);
            List<PathEntry> path = planner.findPath(initialState, extractExistingPaths(agentPaths));
            
            if (path == null) {
                // If a high-priority agent fails, try another ordering
                if (agentOrder.indexOf(agentId) < agentOrder.size() / 2) {
                    System.err.println("High-priority agent " + agentId + " failed. Trying alternate order.");
                    return retryWithAlternateOrder(agentOrder, agentId);
                }
                
                System.err.println("Failed to find path for agent " + agentId);
                return null;
            }
            
            agentPaths.put(agentId, path);
        }
        
        // Convert paths to actions
        return convertPathsToActions(agentPaths);
    }
    
    /**
     * Retry planning with an alternate agent ordering (moving the failed agent later)
     */
    private Action[][] retryWithAlternateOrder(List<Integer> originalOrder, int failedAgentId) {
        // Create a new order placing the failed agent later
        List<Integer> newOrder = new ArrayList<>(originalOrder);
        newOrder.remove(Integer.valueOf(failedAgentId));
        newOrder.add(Math.min(newOrder.size(), originalOrder.size() / 2), failedAgentId);
        
        // Plan for each agent in new order
        Map<Integer, List<PathEntry>> agentPaths = new HashMap<>();
        
        for (int agentId : newOrder) {
            AgentPlanner planner = agentPlanners.get(agentId);
            List<PathEntry> path = planner.findPath(initialState, extractExistingPaths(agentPaths));
            
            if (path == null) {
                System.err.println("Still failed to find path for agent " + agentId);
                return null;
            }
            
            agentPaths.put(agentId, path);
        }
        
        return convertPathsToActions(agentPaths);
    }
    
    /**
     * Full communicative search for large problems - improved with better conflict resolution
     */
    private Action[][] searchWithCommunication() {
        int iteration = 0;
        boolean pathsChanged = true;
        
        // Calculate initial paths for all agents
        Map<Integer, List<PathEntry>> agentPaths = new HashMap<>();
        for (int i = 0; i < initialState.agentPos.length; i++) {
            AgentPlanner planner = agentPlanners.get(i);
            List<PathEntry> initialPath = planner.findInitialPath();
            if (initialPath == null) {
                System.err.println("Failed to find initial path for agent " + i);
                return null;
            }
            agentPaths.put(i, initialPath);
        }
        
        // Main loop for conflict resolution
        while (pathsChanged && iteration < maxIterations && !timeExceeded()) {
            iteration++;
            
            if (iteration % 10 == 0) {
                System.err.println("Communication iteration " + iteration + ", time elapsed: " + 
                                  (System.currentTimeMillis() - startTime) + "ms");
            }
            
            // Detect conflicts between paths
            List<Conflict> conflicts = detectConflicts(agentPaths);
            
            if (conflicts.isEmpty()) {
                System.err.println("No conflicts found after " + iteration + " iterations");
                return convertPathsToActions(agentPaths);
            }
            
            // Sort conflicts by time (resolve earlier conflicts first)
            conflicts.sort(Comparator.comparingInt(c -> c.time));
            
            // Try to resolve conflicts
            pathsChanged = false;
            for (Conflict conflict : conflicts) {
                boolean resolved = resolveConflictThroughCommunication(conflict, agentPaths);
                if (resolved) {
                    pathsChanged = true;
                    break; // Restart with new paths
                }
            }
            
            // If we couldn't resolve conflicts through communication, try delay strategy
            if (!pathsChanged && !conflicts.isEmpty()) {
                resolveRemainingConflictsByDelay(conflicts, agentPaths);
                pathsChanged = true;
            }
        }
        
        // Check if we found a valid solution
        List<Conflict> remainingConflicts = detectConflicts(agentPaths);
        if (remainingConflicts.isEmpty()) {
            System.err.println("Found solution through communication in " + iteration + " iterations");
            return convertPathsToActions(agentPaths);
        }
        
        // If we still have conflicts but ran out of iterations or time
        if (iteration >= maxIterations) {
            System.err.println("Reached max iterations without resolving all conflicts");
        } else if (timeExceeded()) {
            System.err.println("Time limit exceeded without resolving all conflicts");
        }
        
        return null;
    }
    
    /**
     * Calculate improved agent priorities based on goal distance and potential conflicts
     */
    private List<Integer> calculateImprovedAgentPriorities() {
        // Calculate agent scores based on multiple factors
        Map<Integer, Integer> agentScores = new HashMap<>();
        
        for (int i = 0; i < initialState.agentPos.length; i++) {
            int score = 0;
            
            // Factor 1: Distance to goal
            int distToGoal = calculateDistanceToGoal(i);
            score += distToGoal * 2; // Higher distance = higher score = lower priority
            
            // Factor 2: Number of potential conflicts with other agents
            int potentialConflicts = estimatePotentialConflicts(i);
            score += potentialConflicts * 3; // More potential conflicts = lower priority
            
            // Factor 3: Constrained environment around agent
            int constraintScore = estimateConstraints(i);
            score -= constraintScore; // More constrained = higher priority
            
            agentScores.put(i, score);
        }
        
        // Sort agents by score (lower is higher priority)
        List<Integer> sortedAgents = new ArrayList<>();
        for (int i = 0; i < initialState.agentPos.length; i++) {
            sortedAgents.add(i);
        }
        
        sortedAgents.sort(Comparator.comparing(agentScores::get));
        return sortedAgents;
    }
    
    /**
     * Calculate the Manhattan distance from an agent to its goal
     */
    private int calculateDistanceToGoal(int agentId) {
        int agentPos = initialState.agentPos[agentId];
        
        // Find the agent's goal
        for (Goal goal : State.agentGoals) {
            if (goal.name == State.agents[agentId].numChar) {
                int goalPos = goal.flattenedIdx;
                int[] agentRC = Util.unflattenedIdx(agentPos);
                int[] goalRC = Util.unflattenedIdx(goalPos);
                return Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
            }
        }
        
        return 0; // No goal found
    }
    
    /**
     * Estimate how many potential conflicts an agent might have
     * based on proximity to other agents
     */
    private int estimatePotentialConflicts(int agentId) {
        int agentPos = initialState.agentPos[agentId];
        int[] agentRC = Util.unflattenedIdx(agentPos);
        int conflictCount = 0;
        
        // Look at other agents
        for (int i = 0; i < initialState.agentPos.length; i++) {
            if (i == agentId) continue;
            
            int otherPos = initialState.agentPos[i];
            int[] otherRC = Util.unflattenedIdx(otherPos);
            
            // Agents near each other are likely to conflict
            int distance = Math.abs(agentRC[0] - otherRC[0]) + Math.abs(agentRC[1] - otherRC[1]);
            if (distance < 5) { // Adjust threshold as needed
                conflictCount++;
            }
        }
        
        return conflictCount;
    }
    
    /**
     * Estimate how constrained an agent's environment is
     * (more constrained environments should be handled with higher priority)
     */
    private int estimateConstraints(int agentId) {
        int agentPos = initialState.agentPos[agentId];
        int[] agentRC = Util.unflattenedIdx(agentPos);
        int row = agentRC[0];
        int col = agentRC[1];
        int constraintCount = 0;
        
        // Check adjacent cells for walls or edges
        if (row == 0 || isWall(row - 1, col)) constraintCount++;
        if (row == Main.numRows - 1 || isWall(row + 1, col)) constraintCount++;
        if (col == 0 || isWall(row, col - 1)) constraintCount++;
        if (col == Main.numCols - 1 || isWall(row, col + 1)) constraintCount++;
        
        return constraintCount;
    }
    
    /**
     * Check if a position is a wall
     */
    private boolean isWall(int row, int col) {
        if (row < 0 || row >= Main.numRows || col < 0 || col >= Main.numCols) {
            return true; // Out of bounds is treated as a wall
        }
        
        int idx = Util.flattenedIdx(row, col);
        return initialState.cells[idx].wall;
    }
    
    /**
     * Extract existing paths for conflict checking
     */
    private Map<Integer, List<PathEntry>> extractExistingPaths(Map<Integer, List<PathEntry>> paths) {
        return new HashMap<>(paths); // Simple copy of existing paths
    }
    
    /**
     * Improved conflict detection with both vertex and edge conflict support
     */
    private List<Conflict> detectConflicts(Map<Integer, List<PathEntry>> agentPaths) {
        List<Conflict> conflicts = new ArrayList<>();
        
        // Find the maximum path length
        int maxLength = 0;
        for (List<PathEntry> path : agentPaths.values()) {
            maxLength = Math.max(maxLength, path.size());
        }
        
        // Check for vertex conflicts (agents at same position at same time)
        for (int t = 0; t < maxLength; t++) {
            Map<Integer, Integer> positionToAgent = new HashMap<>();
            
            for (int agentId : agentPaths.keySet()) {
                List<PathEntry> path = agentPaths.get(agentId);
                
                if (t < path.size()) {
                    int position = path.get(t).location;
                    
                    if (positionToAgent.containsKey(position)) {
                        conflicts.add(new Conflict(
                            agentId,
                            positionToAgent.get(position),
                            t,
                            position,
                            Conflict.Type.VERTEX
                        ));
                    } else {
                        positionToAgent.put(position, agentId);
                    }
                }
            }
        }
        
        // Check for edge conflicts (agents swapping positions)
        for (int t = 0; t < maxLength - 1; t++) {
            for (int agent1 : agentPaths.keySet()) {
                List<PathEntry> path1 = agentPaths.get(agent1);
                
                if (t + 1 >= path1.size()) continue;
                
                int from1 = path1.get(t).location;
                int to1 = path1.get(t + 1).location;
                
                for (int agent2 : agentPaths.keySet()) {
                    if (agent1 == agent2) continue;
                    
                    List<PathEntry> path2 = agentPaths.get(agent2);
                    
                    if (t + 1 >= path2.size()) continue;
                    
                    int from2 = path2.get(t).location;
                    int to2 = path2.get(t + 1).location;
                    
                    // Edge conflict: agents swapping positions
                    if (from1 == to2 && from2 == to1) {
                        conflicts.add(new Conflict(
                            agent1,
                            agent2,
                            t,
                            from1,
                            Conflict.Type.EDGE,
                            to1
                        ));
                    }
                }
            }
        }
        
        return conflicts;
    }
    
    /**
     * Improved conflict resolution through communication
     */
    private boolean resolveConflictThroughCommunication(Conflict conflict, Map<Integer, List<PathEntry>> agentPaths) {
        int agent1 = conflict.agent1;
        int agent2 = conflict.agent2;
        
        // Determine which agent should have priority
        int priority1 = calculateAgentPriority(agent1);
        int priority2 = calculateAgentPriority(agent2);
        
        // Higher priority agent keeps its path, lower priority agent replans
        int agentToReplan = (priority1 <= priority2) ? agent2 : agent1;
        
        // Create constraints from the other agent's path
        List<PathConstraint> constraints = new ArrayList<>();
        
        if (conflict.type == Conflict.Type.VERTEX) {
            // Add vertex constraint
            constraints.add(new PathConstraint(conflict.time, conflict.location));
        } else {
            // Add edge constraint
            constraints.add(new PathConstraint(
                conflict.time,
                conflict.type == Conflict.Type.EDGE ? conflict.location : 0,
                conflict.type == Conflict.Type.EDGE ? conflict.location2 : 0
            ));
        }
        
        // Create a map of other agent paths
        Map<Integer, List<PathEntry>> otherPaths = new HashMap<>();
        for (int agentId : agentPaths.keySet()) {
            if (agentId != agentToReplan) {
                otherPaths.put(agentId, agentPaths.get(agentId));
            }
        }
        
        // Find a new path for the agent that respects the constraints
        AgentPlanner planner = agentPlanners.get(agentToReplan);
        List<PathEntry> newPath = planner.findPathWithConstraints(constraints, otherPaths);
        
        if (newPath != null) {
            // Update the path
            agentPaths.put(agentToReplan, newPath);
            return true;
        }
        
        return false;
    }
    
    /**
     * Resolve conflicts by delaying agents - last resort approach
     */
    private void resolveRemainingConflictsByDelay(List<Conflict> conflicts, 
                                                 Map<Integer, List<PathEntry>> agentPaths) {
        for (Conflict conflict : conflicts) {
            int agent1 = conflict.agent1;
            int agent2 = conflict.agent2;
            
            // Determine which agent has lower priority
            int priority1 = calculateAgentPriority(agent1);
            int priority2 = calculateAgentPriority(agent2);
            
            int agentToDelay = (priority1 <= priority2) ? agent2 : agent1;
            
            // Get the original path
            List<PathEntry> path = agentPaths.get(agentToDelay);
            
            if (path == null || path.isEmpty()) continue;
            
            // Create a new path with a wait action at the conflict time
            List<PathEntry> newPath = new ArrayList<>();
            
            for (int i = 0; i < path.size(); i++) {
                PathEntry entry = path.get(i);
                
                if (i <= conflict.time) {
                    // Keep the original path until conflict
                    newPath.add(entry);
                } else {
                    // Shift all subsequent entries by 1 time step
                    newPath.add(new PathEntry(entry.location, entry.time + 1));
                }
            }
            
            // Add a wait action at the conflict time
            if (conflict.time < path.size() - 1) {
                // Insert wait action (stay at same position)
                newPath.add(conflict.time + 1, 
                           new PathEntry(path.get(conflict.time).location, conflict.time + 1));
            }
            
            // Update the path
            agentPaths.put(agentToDelay, newPath);
        }
    }
    
    /**
     * Calculate an agent's priority based on multiple factors
     * Lower value = higher priority
     */
    private int calculateAgentPriority(int agentId) {
        int distToGoal = calculateDistanceToGoal(agentId);
        int potentialConflicts = estimatePotentialConflicts(agentId);
        int constraintScore = estimateConstraints(agentId);
        
        return (distToGoal * 2) + (potentialConflicts * 3) - constraintScore;
    }
    
    /**
     * Convert agent paths to action arrays
     */
    private Action[][] convertPathsToActions(Map<Integer, List<PathEntry>> agentPaths) {
        // Find the maximum path length
        int maxLength = 0;
        for (List<PathEntry> path : agentPaths.values()) {
            maxLength = Math.max(maxLength, path.size());
        }
        
        // Create the action array
        Action[][] actions = new Action[initialState.agentPos.length][maxLength];
        
        // Fill with NoOp by default
        for (int i = 0; i < actions.length; i++) {
            for (int j = 0; j < actions[i].length; j++) {
                actions[i][j] = Action.NoOp;
            }
        }
        
        // Fill in the actual actions
        for (int agentId : agentPaths.keySet()) {
            List<PathEntry> path = agentPaths.get(agentId);
            
            if (path.size() <= 1) continue; // Skip if path is empty or just one position
            
            int currentPos = path.get(0).location;
            
            for (int t = 1; t < path.size(); t++) {
                int nextPos = path.get(t).location;
                actions[agentId][t - 1] = getAction(currentPos, nextPos);
                currentPos = nextPos;
            }
        }
        
        return actions;
    }
    
    /**
     * Determine which action moves from one position to another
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
     * Check if the time limit has been exceeded
     */
    private boolean timeExceeded() {
        return System.currentTimeMillis() - startTime > timeLimit;
    }
    
    /**
     * Calculate remaining time in milliseconds
     */
    private long remainingTime() {
        long elapsed = System.currentTimeMillis() - startTime;
        return Math.max(0, timeLimit - elapsed);
    }
    
    /**
     * Handles planning for a single agent
     */
    private class AgentPlanner {
        private State state;
        private int agentId;
        private int goalPosition;
        
        public AgentPlanner(State state, int agentId) {
            this.state = state;
            this.agentId = agentId;
            this.goalPosition = findGoalPosition();
        }
        
        /**
         * Find an initial path for this agent without considering other agents
         */
        public List<PathEntry> findInitialPath() {
            int startPos = state.agentPos[agentId];
            List<PathConstraint> emptyConstraints = new ArrayList<>();
            
            return findShortestPath(startPos, goalPosition, emptyConstraints, new HashMap<>());
        }
        
        /**
         * Find a path while respecting specific constraints
         */
        public List<PathEntry> findPathWithConstraints(List<PathConstraint> constraints, 
                                                     Map<Integer, List<PathEntry>> otherPaths) {
            int startPos = state.agentPos[agentId];
            return findShortestPath(startPos, goalPosition, constraints, otherPaths);
        }
        
        /**
         * Find a path for this agent considering other agent paths
         */
        public List<PathEntry> findPath(State currentState, Map<Integer, List<PathEntry>> otherPaths) {
            int startPos = currentState.agentPos[agentId];
            return findShortestPath(startPos, goalPosition, new ArrayList<>(), otherPaths);
        }
        
        /**
         * Find the shortest path from start to goal respecting constraints
         */
        private List<PathEntry> findShortestPath(int startPos, int goalPos, 
                                              List<PathConstraint> constraints,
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
            
            // Parameters to prevent infinite search
            int maxIterations = 5000;
            int iterations = 0;
            
            // A* search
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
                
                // Get neighbors including staying in place (waiting)
                List<Integer> neighbors = getNeighbors(current.position);
                neighbors.add(current.position); // Add wait action
                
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
                    
                    // Calculate g and f scores
                    int tentativeGScore = current.gScore + 1;
                    
                    String neighborKey = neighborNode.getKey();
                    if (closedSet.contains(neighborKey)) {
                        continue;
                    }
                    
                    PathNode existingNode = allNodes.get(neighborKey);
                    if (existingNode == null || tentativeGScore < existingNode.gScore) {
                        // This is a better path to the neighbor
                        neighborNode.gScore = tentativeGScore;
                        
                        // Set f-score with adaptive weighting based on conflicts
                        int heuristic = manhattanDistance(neighbor, goalPos);
                        
                        // Add penalty for positions that are likely to cause conflicts
                        int conflictRisk = estimateConflictRisk(neighbor, current.time + 1, otherPaths);
                        
                        neighborNode.fScore = tentativeGScore + heuristic + conflictRisk;
                        
                        // Add or update in open list
                        if (existingNode != null) {
                            openList.remove(existingNode);
                        }
                        
                        openList.add(neighborNode);
                        allNodes.put(neighborKey, neighborNode);
                    }
                }
            }
            
            // If we reach here, no path found
            return null;
        }
        
        /**
         * Estimate the risk of conflict for a position at a given time
         */
        private int estimateConflictRisk(int position, int time, Map<Integer, List<PathEntry>> otherPaths) {
            int risk = 0;
            
            // Check how many other agents are nearby at that time
            for (List<PathEntry> path : otherPaths.values()) {
                if (time < path.size()) {
                    PathEntry entry = path.get(time);
                    int distance = manhattanDistance(position, entry.location);
                    
                    // Add risk based on proximity
                    if (distance == 0) {
                        risk += 10; // Extremely high risk for same position
                    } else if (distance == 1) {
                        risk += 5;  // High risk for adjacent position
                    } else if (distance == 2) {
                        risk += 2;  // Moderate risk for nearby position
                    }
                }
            }
            
            return risk;
        }
        
        /**
         * Check if the move violates any constraint
         */
        private boolean violatesConstraint(int from, int to, int time, List<PathConstraint> constraints) {
            for (PathConstraint constraint : constraints) {
                if (constraint.time == time) {
                    if (constraint.type == PathConstraint.Type.VERTEX && constraint.location == to) {
                        return true;
                    } else if (constraint.type == PathConstraint.Type.EDGE && 
                              constraint.fromLocation == from && 
                              constraint.toLocation == to) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        /**
         * Check if the position conflicts with other agents' paths
         */
        private boolean conflictsWithOtherPaths(int location, int time, Map<Integer, List<PathEntry>> otherPaths) {
            for (List<PathEntry> path : otherPaths.values()) {
                if (time < path.size()) {
                    PathEntry entry = path.get(time);
                    if (entry.location == location) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        /**
         * Get valid neighbors for a position
         */
        private List<Integer> getNeighbors(int position) {
            List<Integer> neighbors = new ArrayList<>();
            int[] rc = Util.unflattenedIdx(position);
            int r = rc[0];
            int c = rc[1];
            
            // Check north
            if (r > 0 && !isWall(r - 1, c)) {
                neighbors.add(Util.flattenedIdx(r - 1, c));
            }
            
            // Check south
            if (r < Main.numRows - 1 && !isWall(r + 1, c)) {
                neighbors.add(Util.flattenedIdx(r + 1, c));
            }
            
            // Check west
            if (c > 0 && !isWall(r, c - 1)) {
                neighbors.add(Util.flattenedIdx(r, c - 1));
            }
            
            // Check east
            if (c < Main.numCols - 1 && !isWall(r, c + 1)) {
                neighbors.add(Util.flattenedIdx(r, c + 1));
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
         * Find the goal position for this agent
         */
        private int findGoalPosition() {
            for (Goal goal : State.agentGoals) {
                if (goal.name == State.agents[agentId].numChar) {
                    return goal.flattenedIdx;
                }
            }
            
            // If no specific goal, just return current position
            return state.agentPos[agentId];
        }
        
        /**
         * Reconstruct the path from a goal node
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
     * Represents a node in the A* search
     */
    private class PathNode {
        int position;
        int time;
        int gScore;
        int fScore;
        PathNode parent;
        
        public PathNode(int position, int time) {
            this.position = position;
            this.time = time;
            this.gScore = 0;
            this.fScore = 0;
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
     * Represents a position and time in a path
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
     * Represents a constraint on a path
     */
    private static class PathConstraint {
        enum Type { VERTEX, EDGE }
        
        int time;
        int location;
        Type type;
        int fromLocation; // For edge constraints
        int toLocation;   // For edge constraints
        
        /**
         * Create a vertex constraint
         */
        public PathConstraint(int time, int location) {
            this.time = time;
            this.location = location;
            this.type = Type.VERTEX;
        }
        
        /**
         * Create an edge constraint
         */
        public PathConstraint(int time, int fromLocation, int toLocation) {
            this.time = time;
            this.fromLocation = fromLocation;
            this.toLocation = toLocation;
            this.type = Type.EDGE;
        }
    }
    
    /**
     * Represents a conflict between two agents
     */
    private static class Conflict {
        enum Type { VERTEX, EDGE }
        
        int agent1;
        int agent2;
        int time;
        int location;
        Type type;
        int location2; // For edge conflicts
        
        /**
         * Create a vertex conflict
         */
        public Conflict(int agent1, int agent2, int time, int location, Type type) {
            this.agent1 = agent1;
            this.agent2 = agent2;
            this.time = time;
            this.location = location;
            this.type = type;
        }
        
        /**
         * Create an edge conflict
         */
        public Conflict(int agent1, int agent2, int time, int location, Type type, int location2) {
            this.agent1 = agent1;
            this.agent2 = agent2;
            this.time = time;
            this.location = location;
            this.type = type;
            this.location2 = location2;
        }
    }
    
    /**
     * Static method for high suboptimality search
     */
    public static Action[][] searchWithHighSuboptimality(State state) {
        System.err.println("CommunicativeSearch: Using high suboptimality search");
        CommunicativeSearch search = new CommunicativeSearch(state);
        search.maxIterations = 200000; // Increased iterations
        search.timeLimit = 60000; // 60 seconds
        return search.search();
    }
}