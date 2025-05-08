/*
public class CBS {

    public static ApplicableAction[][] search(StateToReplace initialStateToReplace, Frontier frontier) {
        throw new NotImplementedException();
    }
}
*/

import java.util.*;

/**
 * Conflict-Based Search (CBS) implementation for multi-agent pathfinding.
 * This is the standard CBS algorithm that performs high-level search over conflicts
 * and low-level search for individual agent paths.
 */
public class CBS {
    private static final int MAX_ITERATIONS = 1000000;
    private static final int TIME_CHECK_INTERVAL = 10000;
    public static long DEFAULT_TIME_LIMIT = 30000; // 30 seconds
    
    /**
     * Performs Conflict-Based Search to find paths for all agents.
     * 
     * @param initialState The initial state
     * @param frontier Frontier to use for low-level search (typically A*)
     * @return An array of actions for each agent, or null if no solution found
     */
    public static Action[][] search(State initialState, Frontier frontier) {
        long startTime = System.currentTimeMillis();
        long timeLimit = DEFAULT_TIME_LIMIT;
        
        System.err.println("Starting CBS search with " + initialState.agentPos.length + " agents");
        
        // Initialize the root CBS node
        CBSNode root = new CBSNode();
        root.constraints = new ArrayList<>();
        root.state = initialState;
        root.solution = new HashMap<>();
        
        // Find initial paths for each agent
        boolean allPathsFound = true;
        for (int i = 0; i < initialState.agentPos.length; i++) {
            Action[] path = findPath(initialState, i, root.constraints, frontier);
            if (path == null) {
                System.err.println("CBS: Failed to find initial path for agent " + i);
                allPathsFound = false;
                break;
            }
            root.solution.put(i, path);
        }
        
        if (!allPathsFound) {
            return null;
        }
        
        // Compute conflicts for the root node
        root.computeConflicts();
        
        // Initialize the open list with the root node
        PriorityQueue<CBSNode> openList = new PriorityQueue<>(
            Comparator.comparingInt(CBSNode::getCost)
        );
        openList.add(root);
        
        int iterations = 0;
        
        // Main CBS loop
        while (!openList.isEmpty()) {
            iterations++;
            
            // Check timeout every N iterations
            if (iterations % TIME_CHECK_INTERVAL == 0) {
                long elapsed = System.currentTimeMillis() - startTime;
                if (elapsed > timeLimit) {
                    System.err.println("CBS: Time limit exceeded after " + iterations + " iterations");
                    // Return best solution found so far
                    CBSNode best = openList.peek();
                    return convertToActionArray(best.solution, initialState.agentPos.length);
                }
            }
            
            // Hard iteration limit to prevent infinite loops
            if (iterations > MAX_ITERATIONS) {
                System.err.println("CBS: Maximum iterations exceeded");
                CBSNode best = openList.peek();
                return convertToActionArray(best.solution, initialState.agentPos.length);
            }
            
            // Get the node with the lowest cost
            CBSNode current = openList.poll();
            
            if (iterations % 1000 == 0) {
                System.err.println("CBS: Iteration " + iterations + 
                                  ", Open list: " + openList.size() + 
                                  ", Conflicts: " + current.conflicts.size() +
                                  ", Cost: " + current.getCost());
            }
            
            // If there are no conflicts, we found a solution
            if (current.conflicts.isEmpty()) {
                System.err.println("CBS: Solution found in " + iterations + " iterations");
                return convertToActionArray(current.solution, initialState.agentPos.length);
            }
            
            // Choose the first conflict to resolve
            Conflict conflict = current.conflicts.get(0);
            
            // Create two child nodes, each with a different constraint
            for (int a = 0; a < 2; a++) {
                int agentId = (a == 0) ? conflict.agent1 : conflict.agent2;
                
                // Create a constraint for the agent
                Constraint constraint = new Constraint(agentId, conflict.time, conflict.position);
                
                // Create a new child node
                CBSNode child = new CBSNode();
                child.state = current.state;
                
                // Copy the constraints and add the new one
                child.constraints = new ArrayList<>(current.constraints);
                child.constraints.add(constraint);
                
                // Copy the solution from the parent
                child.solution = new HashMap<>(current.solution);
                
                // Replan for the constrained agent
                Action[] newPath = findPath(initialState, agentId, child.constraints, frontier);
                
                // If no path found with this constraint, skip this child
                if (newPath == null) {
                    continue;
                }
                
                // Update the solution with the new path
                child.solution.put(agentId, newPath);
                
                // Compute conflicts for the child node
                child.computeConflicts();
                
                // Add the child to the open list
                openList.add(child);
            }
        }
        
        System.err.println("CBS: No solution found after " + iterations + " iterations");
        return null;
    }
    
    /**
     * Finds a path for a single agent while respecting the given constraints.
     */
    private static Action[] findPath(State initialState, int agentId, List<Constraint> constraints, Frontier frontier) {
        // Create a PathFinder for this agent
        SingleAgentPathfinder pathfinder = new SingleAgentPathfinder(initialState, agentId, constraints);
        return pathfinder.findPath(frontier);
    }
    
    /**
     * Converts the map of agent paths to an array of action arrays.
     */
    private static Action[][] convertToActionArray(Map<Integer, Action[]> solution, int numAgents) {
        // Find the maximum path length
        int maxLength = 0;
        for (Action[] path : solution.values()) {
            maxLength = Math.max(maxLength, path.length);
        }
        
        // Create the result array
        Action[][] result = new Action[numAgents][maxLength];
        
        // Fill in the actions
        for (int i = 0; i < numAgents; i++) {
            Action[] path = solution.get(i);
            for (int t = 0; t < maxLength; t++) {
                if (t < path.length) {
                    result[i][t] = path[t];
                } else {
                    result[i][t] = Action.NoOp;
                }
            }
        }
        
        return result;
    }
    
    /**
     * Represents a node in the CBS search tree.
     */
    private static class CBSNode {
        List<Constraint> constraints;
        State state;
        Map<Integer, Action[]> solution;
        List<Conflict> conflicts = new ArrayList<>();
        
        /**
         * Computes the conflicts between agent paths in the current solution.
         */
        void computeConflicts() {
            conflicts.clear();
            
            // Find the maximum path length
            int maxLength = 0;
            for (Action[] path : solution.values()) {
                maxLength = Math.max(maxLength, path.length);
            }
            
            // Map to track positions over time
            Map<Integer, Map<Integer, Integer>> positionsAtTime = new HashMap<>();
            
            // Fill the positions map
            for (int agentId : solution.keySet()) {
                Action[] path = solution.get(agentId);
                int currentPos = state.agentPos[agentId];
                
                for (int t = 0; t < maxLength; t++) {
                    // Add the current position to the map
                    if (!positionsAtTime.containsKey(t)) {
                        positionsAtTime.put(t, new HashMap<>());
                    }
                    
                    Map<Integer, Integer> posMap = positionsAtTime.get(t);
                    if (posMap.containsKey(currentPos)) {
                        // Vertex conflict found
                        conflicts.add(new Conflict(agentId, posMap.get(currentPos), t, currentPos));
                    } else {
                        posMap.put(currentPos, agentId);
                    }
                    
                    // Move the agent according to its action
                    if (t < path.length) {
                        int nextPos = getNextPosition(currentPos, path[t]);
                        
                        // Check for edge conflicts (agents swapping positions)
                        if (t < maxLength - 1 && positionsAtTime.containsKey(t + 1)) {
                            Map<Integer, Integer> nextPosMap = positionsAtTime.get(t + 1);
                            if (nextPosMap.containsKey(currentPos) && 
                                nextPosMap.get(currentPos) != agentId &&
                                posMap.containsKey(nextPos) && 
                                posMap.get(nextPos) == nextPosMap.get(currentPos)) {
                                
                                // Edge conflict (agents swapping positions)
                                conflicts.add(new Conflict(agentId, nextPosMap.get(currentPos), t, 
                                                         currentPos, nextPos));
                            }
                        }
                        
                        currentPos = nextPos;
                    }
                }
            }
        }
        
        /**
         * Returns the sum of individual path costs.
         */
        int getCost() {
            int sum = 0;
            for (Action[] path : solution.values()) {
                sum += path.length;
            }
            return sum;
        }
    }
    
    /**
     * Finds a path for a single agent with constraints.
     */
    private static class SingleAgentPathfinder {
        private State initialState;
        private int agentId;
        private List<Constraint> constraints;
        
        public SingleAgentPathfinder(State initialState, int agentId, List<Constraint> constraints) {
            this.initialState = initialState;
            this.agentId = agentId;
            this.constraints = constraints;
        }
        
        /**
         * Finds a path for the agent using A* search.
         */
        public Action[] findPath(Frontier frontier) {
            // Create a single-agent state
            SingleAgentState start = new SingleAgentState(initialState, agentId);
            
            // Use BFS or A* to find a path
            PriorityQueue<SingleAgentState> openList = new PriorityQueue<>(
                Comparator.comparingInt(this::f)
            );
            
            Map<String, SingleAgentState> stateMap = new HashMap<>();
            Set<String> closedSet = new HashSet<>();
            
            openList.add(start);
            stateMap.put(start.getKey(), start);
            
            while (!openList.isEmpty()) {
                SingleAgentState current = openList.poll();
                
                // Check if we've reached the goal
                if (current.isGoalState()) {
                    return reconstructPath(current);
                }
                
                String key = current.getKey();
                if (closedSet.contains(key)) {
                    continue;
                }
                
                closedSet.add(key);
                
                // Generate successor states
                for (Action action : Action.values()) {
                    if (!canMove(current, action)) {
                        continue;
                    }
                    
                    // Apply the action
                    SingleAgentState next = current.apply(action);
                    
                    // Check if this violates any constraints
                    if (violatesConstraints(next, current, current.time + 1)) {
                        continue;
                    }
                    
                    String nextKey = next.getKey();
                    if (closedSet.contains(nextKey)) {
                        continue;
                    }
                    
                    if (!stateMap.containsKey(nextKey) || next.gScore < stateMap.get(nextKey).gScore) {
                        stateMap.put(nextKey, next);
                        openList.add(next);
                    }
                }
            }
            
            return null; // No path found
        }
        
        /**
         * Checks if an action can be applied in the current state.
         */
        private boolean canMove(SingleAgentState state, Action action) {
            if (action == Action.NoOp) {
                return true;
            }
            
            int agentPos = state.position;
            int[] rc = Util.unflattenedIdx(agentPos);
            int r = rc[0];
            int c = rc[1];
            
            if (action == Action.MoveN) return r > 0 && !isWall(r - 1, c);
            if (action == Action.MoveS) return r < Main.numRows - 1 && !isWall(r + 1, c);
            if (action == Action.MoveE) return c < Main.numCols - 1 && !isWall(r, c + 1);
            if (action == Action.MoveW) return c > 0 && !isWall(r, c - 1);
            
            return false;
        }
        
        /**
         * Checks if a wall is present at the given position.
         */
        private boolean isWall(int r, int c) {
            int idx = Util.flattenedIdx(r, c);
            return initialState.cells[idx].wall;
        }
        
        /**
         * Checks if a state transition violates any constraints.
         */
        private boolean violatesConstraints(SingleAgentState next, SingleAgentState prev, int time) {
            // Check vertex constraints
            for (Constraint constraint : constraints) {
                if (constraint.agentId == agentId && constraint.time == time) {
                    if (constraint.position == next.position) {
                        return true;
                    }
                    
                    // Check edge constraints
                    if (constraint.isEdgeConstraint && 
                        constraint.fromPosition == prev.position && 
                        constraint.toPosition == next.position) {
                        return true;
                    }
                }
            }
            
            return false;
        }
        
        /**
         * Estimates the cost of a state.
         */
        private int f(SingleAgentState state) {
            return state.gScore + h(state);
        }
        
        /**
         * Heuristic estimate to the goal.
         */
        private int h(SingleAgentState state) {
            // Find the agent's goal
            for (Goal goal : State.agentGoals) {
                if (goal.name == State.agents[agentId].numChar) {
                    int goalPos = goal.flattenedIdx;
                    int[] agentRC = Util.unflattenedIdx(state.position);
                    int[] goalRC = Util.unflattenedIdx(goalPos);
                    return Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
                }
            }
            
            return 0; // No goal found
        }
        
        /**
         * Reconstructs the path from the goal state.
         */
        private Action[] reconstructPath(SingleAgentState goalState) {
            List<Action> actions = new ArrayList<>();
            
            SingleAgentState current = goalState;
            while (current.parent != null) {
                actions.add(0, current.action);
                current = current.parent;
            }
            
            return actions.toArray(new Action[0]);
        }
    }
    
    /**
     * Represents a state for a single agent in the low-level search.
     */
    private static class SingleAgentState {
        int position;
        int time;
        int gScore;
        SingleAgentState parent;
        Action action;
        
        /**
         * Creates a start state from the global state.
         */
        public SingleAgentState(State state, int agentId) {
            this.position = state.agentPos[agentId];
            this.time = 0;
            this.gScore = 0;
            this.parent = null;
            this.action = null;
        }
        
        /**
         * Creates a new state by applying an action.
         */
        public SingleAgentState(SingleAgentState parent, int position, Action action) {
            this.parent = parent;
            this.position = position;
            this.time = parent.time + 1;
            this.gScore = parent.gScore + 1;
            this.action = action;
        }
        
        /**
         * Applies an action to this state.
         */
        public SingleAgentState apply(Action action) {
            if (action == Action.NoOp) {
                return new SingleAgentState(this, position, action);
            }
            
            int[] rc = Util.unflattenedIdx(position);
            int r = rc[0];
            int c = rc[1];
            
            int newR = r, newC = c;
            
            if (action == Action.MoveN) newR--;
            else if (action == Action.MoveS) newR++;
            else if (action == Action.MoveE) newC++;
            else if (action == Action.MoveW) newC--;
            
            int newPos = Util.flattenedIdx(newR, newC);
            return new SingleAgentState(this, newPos, action);
        }
        
        /**
         * Checks if this state is a goal state.
         */
        public boolean isGoalState() {
            // Special case to handle null parent
            if (parent == null) {
                // Since there's no parent, we don't know which agent this is
                return false;
            }
            
            // Find which agent this position belongs to
            for (int i = 0; i < State.agents.length; i++) {
                for (Goal goal : State.agentGoals) {
                    if (goal.name == State.agents[i].numChar && 
                        goal.flattenedIdx == position) {
                        return true;
                    }
                }
            }
            
            return false;
        }
        
        /**
         * Returns a unique key for this state.
         */
        public String getKey() {
            return position + ":" + time;
        }
    }
    
    /**
     * Gets the next position after applying an action.
     */
    private static int getNextPosition(int position, Action action) {
        if (action == Action.NoOp) {
            return position;
        }
        
        int[] rc = Util.unflattenedIdx(position);
        int r = rc[0];
        int c = rc[1];
        
        if (action == Action.MoveN) return Util.flattenedIdx(r - 1, c);
        if (action == Action.MoveS) return Util.flattenedIdx(r + 1, c);
        if (action == Action.MoveE) return Util.flattenedIdx(r, c + 1);
        if (action == Action.MoveW) return Util.flattenedIdx(r, c - 1);
        
        return position;
    }
    
    /**
     * Represents a constraint in CBS.
     */
    private static class Constraint {
        int agentId;
        int time;
        int position;
        boolean isEdgeConstraint = false;
        int fromPosition;
        int toPosition;
        
        /**
         * Creates a vertex constraint.
         */
        public Constraint(int agentId, int time, int position) {
            this.agentId = agentId;
            this.time = time;
            this.position = position;
        }
        
        /**
         * Creates an edge constraint.
         */
        public Constraint(int agentId, int time, int fromPosition, int toPosition) {
            this.agentId = agentId;
            this.time = time;
            this.fromPosition = fromPosition;
            this.toPosition = toPosition;
            this.isEdgeConstraint = true;
        }
    }
    
    /**
     * Represents a conflict between two agents.
     */
    private static class Conflict {
        int agent1;
        int agent2;
        int time;
        int position;
        boolean isEdgeConflict = false;
        int position2;
        
        /**
         * Creates a vertex conflict.
         */
        public Conflict(int agent1, int agent2, int time, int position) {
            this.agent1 = agent1;
            this.agent2 = agent2;
            this.time = time;
            this.position = position;
        }
        
        /**
         * Creates an edge conflict.
         */
        public Conflict(int agent1, int agent2, int time, int position1, int position2) {
            this.agent1 = agent1;
            this.agent2 = agent2;
            this.time = time;
            this.position = position1;
            this.position2 = position2;
            this.isEdgeConflict = true;
        }
    }
}
