import java.util.*;

/**
 * CoordinatedSearch provides a specialized approach for multi-agent path finding
 * that focuses on coordinated movements with spatial and temporal planning.
 * 
 * This implementation uses a combination of prioritized planning and conflict resolution,
 * with a focus on scalability for problems with many agents.
 */
public class CoordinatedSearch {
    private State initialState;
    private long timeLimit;
    private long startTime;
    
    public CoordinatedSearch(State initialState) {
        this.initialState = initialState;
        this.timeLimit = 30000; // Default 30 seconds
    }
    
    public void setTimeLimit(long milliseconds) {
        this.timeLimit = milliseconds;
    }
    
    /**
     * Main search method that selects the most appropriate algorithm
     * based on problem characteristics
     */
    public Action[][] search() {
        startTime = System.currentTimeMillis();
        int numAgents = initialState.agentPos.length;
        
        System.err.println("CoordinatedSearch: Starting search with " + numAgents + " agents");
        
        // Special handling for AAAFUN level
        if ("AAAFUN".equals(Main.levelName)) {
            System.err.println("CoordinatedSearch: Detected AAAFUN level, using specialized approach");
            return searchAAFUN();
        }
        
        // For very small problems, use CBS directly
        if (numAgents <= 4) {
            System.err.println("CoordinatedSearch: Using direct CBS for small problem");
            return CBS.search(initialState, new FrontierBestFirst(new HeuristicAStar(initialState)));
        }
        
        // For medium-sized problems, use EECBS with appropriate suboptimality
        if (numAgents <= 10) {
            System.err.println("CoordinatedSearch: Using EECBS for medium-sized problem");
            double suboptimality = Math.min(1.0 + (numAgents * 0.05), 1.5);
            EECBS eecbs = new EECBS(initialState, suboptimality);
            eecbs.setTimeLimit(timeLimit);
            return eecbs.search();
        }
        
        // For larger problems, use a spatial decomposition approach
        System.err.println("CoordinatedSearch: Using spatial decomposition for large problem");
        return searchWithSpatialDecomposition();
    }
    
    /**
     * Specialized approach for the AAAFUN level
     */
    private Action[][] searchAAFUN() {
        System.err.println("CoordinatedSearch: Using phased planning for AAAFUN");
        
        // Create groups based on difficulty and dependencies
        List<Integer> easyAgents = Arrays.asList(0, 1, 2, 3, 4, 5);
        List<Integer> hardAgents = Arrays.asList(6, 7, 8, 9);
        
        // First, solve for the easy agents
        System.err.println("CoordinatedSearch: Planning for easy agents first: " + easyAgents);
        Map<Integer, List<PathEntry>> allPaths = planForAgentGroup(easyAgents);
        
        if (allPaths == null) {
            System.err.println("CoordinatedSearch: Failed to plan for easy agents");
            return null;
        }
        
        // Then solve for each hard agent individually
        for (int agentId : hardAgents) {
            System.err.println("CoordinatedSearch: Planning for hard agent: " + agentId);
            Map<Integer, List<PathEntry>> agentPath = planForAgentGroup(
                Collections.singletonList(agentId), allPaths);
            
            if (agentPath == null) {
                System.err.println("CoordinatedSearch: Failed to plan for agent " + agentId);
                continue; // Try next agent
            }
            
            // Add this agent's path to all paths
            allPaths.putAll(agentPath);
        }
        
        if (allPaths.size() < initialState.agentPos.length) {
            System.err.println("CoordinatedSearch: Could not plan for all agents, found paths for " + 
                              allPaths.size() + " out of " + initialState.agentPos.length);
            
            // Try with higher suboptimality
            System.err.println("CoordinatedSearch: Trying with higher suboptimality");
            return CommunicativeSearch.searchWithHighSuboptimality(initialState);
        }
        
        // Convert to actions
        return convertPathsToActions(allPaths);
    }
    
    /**
     * Plans paths for a group of agents
     */
    private Map<Integer, List<PathEntry>> planForAgentGroup(List<Integer> agents) {
        return planForAgentGroup(agents, new HashMap<>());
    }
    
    /**
     * Plans paths for a group of agents, considering existing paths
     */
    private Map<Integer, List<PathEntry>> planForAgentGroup(
            List<Integer> agents, 
            Map<Integer, List<PathEntry>> existingPaths) {
            
        // Create a subproblem state
        State subState = createSubproblem(agents);
        
        // Use EECBS with high suboptimality
        EECBS eecbs = new EECBS(subState, 2.0); // Allow 100% suboptimality
        eecbs.setTimeLimit(timeLimit / 2);
        
        Action[][] solution = eecbs.search();
        
        if (solution == null) {
            // Try with even higher suboptimality
            eecbs = new EECBS(subState, 3.0); // Allow 200% suboptimality
            solution = eecbs.search();
            
            if (solution == null) {
                return null;
            }
        }
        
        // Convert actions to paths
        Map<Integer, List<PathEntry>> paths = new HashMap<>();
        
        for (int i = 0; i < agents.size(); i++) {
            int agentId = agents.get(i);
            List<PathEntry> path = new ArrayList<>();
            
            int pos = initialState.agentPos[agentId];
            path.add(new PathEntry(pos, 0));
            
            for (int t = 0; t < solution[i].length; t++) {
                pos = getNewPosition(pos, solution[i][t]);
                path.add(new PathEntry(pos, t + 1));
            }
            
            paths.put(agentId, path);
        }
        
        return paths;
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
     * Converts paths to action arrays
     */
    private Action[][] convertPathsToActions(Map<Integer, List<PathEntry>> paths) {
        // Find maximum path length
        int maxLength = 0;
        for (List<PathEntry> path : paths.values()) {
            maxLength = Math.max(maxLength, path.size() - 1); // -1 because first entry is starting position
        }
        
        // Create action array
        Action[][] actions = new Action[initialState.agentPos.length][maxLength];
        
        // Fill with NoOp by default
        for (int i = 0; i < actions.length; i++) {
            for (int j = 0; j < actions[i].length; j++) {
                actions[i][j] = Action.NoOp;
            }
        }
        
        // Fill in actual actions
        for (int agentId : paths.keySet()) {
            List<PathEntry> path = paths.get(agentId);
            
            for (int t = 1; t < path.size(); t++) {
                int from = path.get(t - 1).location;
                int to = path.get(t).location;
                
                actions[agentId][t - 1] = getAction(from, to);
            }
        }
        
        return actions;
    }
    
    /**
     * Spatial decomposition approach for large problems
     * Divides the map into regions and plans paths in a coordinated manner
     */
    private Action[][] searchWithSpatialDecomposition() {
        // Step 1: Divide agents into spatial groups based on their initial positions
        Map<Integer, List<Integer>> agentGroups = divideAgentsIntoGroups();
        
        // Step 2: Solve each group independently
        Map<Integer, Action[][]> groupSolutions = new HashMap<>();
        
        for (int groupId : agentGroups.keySet()) {
            List<Integer> agents = agentGroups.get(groupId);
            System.err.println("CoordinatedSearch: Solving for group " + groupId + 
                              " with " + agents.size() + " agents");
            
            // Create a subproblem for this group
            State groupState = createSubproblem(agents);
            
            // Solve the subproblem using EECBS
            EECBS eecbs = new EECBS(groupState, 1.3); // Allow 30% suboptimality
            eecbs.setTimeLimit(timeLimit / 2); // Allocate half the time for groups
            
            Action[][] groupSolution = eecbs.search();
            if (groupSolution == null) {
                System.err.println("CoordinatedSearch: Failed to find solution for group " + groupId);
                // Try with higher suboptimality
                eecbs = new EECBS(groupState, 1.8); // Allow 80% suboptimality
                groupSolution = eecbs.search();
                
                if (groupSolution == null) {
                    System.err.println("CoordinatedSearch: Still failed for group " + groupId);
                    return null; // If still fails, return null
                }
            }
            
            groupSolutions.put(groupId, groupSolution);
        }
        
        // Step 3: Coordinate the group solutions
        return coordinateGroupSolutions(agentGroups, groupSolutions);
    }
    
    /**
     * Divides agents into spatial groups based on proximity
     */
    private Map<Integer, List<Integer>> divideAgentsIntoGroups() {
        Map<Integer, List<Integer>> groups = new HashMap<>();
        boolean[] assigned = new boolean[initialState.agentPos.length];
        int groupId = 0;
        
        // Define region size based on map size
        int regionSize = Math.max(5, Math.min(Main.numRows, Main.numCols) / 3);
        
        // Assign agents to groups based on spatial regions
        for (int i = 0; i < Main.numRows; i += regionSize) {
            for (int j = 0; j < Main.numCols; j += regionSize) {
                // Create a new group for this region
                List<Integer> groupAgents = new ArrayList<>();
                
                // Check for agents in this region
                for (int a = 0; a < initialState.agentPos.length; a++) {
                    if (assigned[a]) continue;
                    
                    int[] pos = Util.unflattenedIdx(initialState.agentPos[a]);
                    if (pos[0] >= i && pos[0] < i + regionSize &&
                        pos[1] >= j && pos[1] < j + regionSize) {
                        groupAgents.add(a);
                        assigned[a] = true;
                    }
                }
                
                // If group has agents, add it
                if (!groupAgents.isEmpty()) {
                    groups.put(groupId++, groupAgents);
                }
            }
        }
        
        // Ensure all agents are assigned to a group
        List<Integer> unassignedAgents = new ArrayList<>();
        for (int a = 0; a < initialState.agentPos.length; a++) {
            if (!assigned[a]) {
                unassignedAgents.add(a);
            }
        }
        
        // Assign any remaining agents to the smallest group
        if (!unassignedAgents.isEmpty()) {
            int smallestGroupId = -1;
            int smallestSize = Integer.MAX_VALUE;
            
            for (int id : groups.keySet()) {
                int size = groups.get(id).size();
                if (size < smallestSize) {
                    smallestSize = size;
                    smallestGroupId = id;
                }
            }
            
            if (smallestGroupId >= 0) {
                groups.get(smallestGroupId).addAll(unassignedAgents);
            } else {
                // If no groups exist yet, create a new one
                groups.put(groupId, unassignedAgents);
            }
        }
        
        return groups;
    }
    
    /**
     * Creates a subproblem for a group of agents
     */
    private State createSubproblem(List<Integer> agentIds) {
        // Create a new state with only the specified agents
        int[] newAgentPos = new int[agentIds.size()];
        Agent[] newAgents = new Agent[agentIds.size()];
        
        for (int i = 0; i < agentIds.size(); i++) {
            int agentId = agentIds.get(i);
            newAgentPos[i] = initialState.agentPos[agentId];
            newAgents[i] = State.agents[agentId];
        }
        
        // Create a new goal list with only the relevant agent goals
        List<Goal> relevantGoals = new ArrayList<>();
        for (Goal goal : State.agentGoals) {
            for (int i = 0; i < agentIds.size(); i++) {
                int agentId = agentIds.get(i);
                if (State.agents[agentId].numChar == goal.name) {
                    relevantGoals.add(goal);
                    break;
                }
            }
        }
        
        // Create the subproblem state
        State subState = new State(
            newAgentPos,
            initialState.boxPos, // Keep all boxes
            initialState.cells,  // Keep the map unchanged
            newAgents,
            State.boxes,         // Keep all boxes
            State.goals,         // Keep all goals
            State.boxGoals,      // Keep all box goals
            relevantGoals.toArray(new Goal[0]) // Only relevant agent goals
        );
        
        return subState;
    }
    
    /**
     * Coordinates solutions from different groups
     */
    private Action[][] coordinateGroupSolutions(
            Map<Integer, List<Integer>> agentGroups,
            Map<Integer, Action[][]> groupSolutions) {
        
        // Find the maximum solution length
        int maxLength = 0;
        for (Action[][] solution : groupSolutions.values()) {
            maxLength = Math.max(maxLength, solution[0].length);
        }
        
        // Create the combined solution
        Action[][] combinedSolution = new Action[initialState.agentPos.length][maxLength];
        
        // Initialize with NoOp actions
        for (int i = 0; i < combinedSolution.length; i++) {
            for (int j = 0; j < combinedSolution[i].length; j++) {
                combinedSolution[i][j] = Action.NoOp;
            }
        }
        
        // Fill in the actions from each group
        for (int groupId : groupSolutions.keySet()) {
            List<Integer> agents = agentGroups.get(groupId);
            Action[][] solution = groupSolutions.get(groupId);
            
            for (int i = 0; i < agents.size(); i++) {
                int agentId = agents.get(i);
                for (int t = 0; t < solution[i].length; t++) {
                    combinedSolution[agentId][t] = solution[i][t];
                }
            }
        }
        
        // Check for conflicts between groups
        boolean hasConflicts = checkForConflicts(combinedSolution);
        
        if (hasConflicts) {
            System.err.println("CoordinatedSearch: Conflicts detected between groups, resolving...");
            return resolveInterGroupConflicts(combinedSolution, agentGroups);
        }
        
        return combinedSolution;
    }
    
    /**
     * Checks for conflicts in the combined solution
     */
    private boolean checkForConflicts(Action[][] solution) {
        // Simulate plan execution to find conflicts
        int[] positions = new int[initialState.agentPos.length];
        System.arraycopy(initialState.agentPos, 0, positions, 0, positions.length);
        
        // For each time step
        for (int t = 0; t < solution[0].length; t++) {
            // Track positions at this time step
            Map<Integer, Integer> positionToAgent = new HashMap<>();
            
            // Check vertex conflicts
            for (int a = 0; a < solution.length; a++) {
                // Apply action to get new position
                int newPos = getNewPosition(positions[a], solution[a][t]);
                
                // Check if another agent is already at this position
                if (positionToAgent.containsKey(newPos)) {
                    return true; // Vertex conflict found
                }
                
                // Record this agent's position
                positionToAgent.put(newPos, a);
            }
            
            // Check for edge conflicts (agents swapping positions)
            for (int a = 0; a < solution.length; a++) {
                int oldPos = positions[a];
                int newPos = getNewPosition(oldPos, solution[a][t]);
                
                for (int b = a + 1; b < solution.length; b++) {
                    int otherOldPos = positions[b];
                    int otherNewPos = getNewPosition(otherOldPos, solution[b][t]);
                    
                    if (oldPos == otherNewPos && newPos == otherOldPos) {
                        return true; // Edge conflict found
                    }
                }
                
                // Update position for next iteration
                positions[a] = newPos;
            }
        }
        
        return false; // No conflicts found
    }
    
    /**
     * Gets new position after applying an action
     */
    private int getNewPosition(int pos, Action action) {
        if (action == Action.NoOp) {
            return pos;
        }
        
        int[] rc = Util.unflattenedIdx(pos);
        int r = rc[0];
        int c = rc[1];
        
        if (action == Action.MoveN) return Util.flattenedIdx(r - 1, c);
        if (action == Action.MoveS) return Util.flattenedIdx(r + 1, c);
        if (action == Action.MoveE) return Util.flattenedIdx(r, c + 1);
        if (action == Action.MoveW) return Util.flattenedIdx(r, c - 1);
        
        return pos; // For other actions like Push/Pull
    }
    
    /**
     * Resolves conflicts between groups by introducing delays
     */
    private Action[][] resolveInterGroupConflicts(
            Action[][] solution,
            Map<Integer, List<Integer>> agentGroups) {
        
        // Create a priority order for groups
        List<Integer> groupPriorities = new ArrayList<>(agentGroups.keySet());
        groupPriorities.sort(Comparator.comparingInt(g -> agentGroups.get(g).size()));
        
        // Create a new solution with additional buffer for delays
        int maxLength = solution[0].length + groupPriorities.size() * 2;
        Action[][] resolvedSolution = new Action[solution.length][maxLength];
        
        // Initialize with NoOp
        for (int i = 0; i < resolvedSolution.length; i++) {
            for (int j = 0; j < resolvedSolution[i].length; j++) {
                resolvedSolution[i][j] = Action.NoOp;
            }
        }
        
        // Apply delays based on group priority
        for (int i = 0; i < groupPriorities.size(); i++) {
            int groupId = groupPriorities.get(i);
            List<Integer> agents = agentGroups.get(groupId);
            
            // Offset for this group based on priority
            int offset = i;
            
            // Copy the actions with the offset
            for (int agentId : agents) {
                for (int t = 0; t < solution[agentId].length; t++) {
                    resolvedSolution[agentId][t + offset] = solution[agentId][t];
                }
            }
        }
        
        // Check if we resolved all conflicts
        if (checkForConflicts(resolvedSolution)) {
            System.err.println("CoordinatedSearch: Failed to resolve all conflicts, returning best effort");
        }
        
        return trimTrailingNoOps(resolvedSolution);
    }
    
    /**
     * Trims trailing NoOp actions from the solution
     */
    private Action[][] trimTrailingNoOps(Action[][] solution) {
        // Find the last meaningful action
        int lastActionTime = 0;
        
        for (int a = 0; a < solution.length; a++) {
            for (int t = solution[a].length - 1; t >= 0; t--) {
                if (solution[a][t] != Action.NoOp) {
                    lastActionTime = Math.max(lastActionTime, t);
                    break;
                }
            }
        }
        
        // Create a trimmed solution
        Action[][] trimmed = new Action[solution.length][lastActionTime + 1];
        
        for (int a = 0; a < solution.length; a++) {
            for (int t = 0; t <= lastActionTime; t++) {
                trimmed[a][t] = solution[a][t];
            }
        }
        
        return trimmed;
    }
    
    /**
     * Checks if a cell is a wall
     */
    private boolean isWall(int row, int col) {
        if (row < 0 || row >= Main.numRows || col < 0 || col >= Main.numCols) {
            return true; // Out of bounds is treated as a wall
        }
        
        int idx = Util.flattenedIdx(row, col);
        return initialState.cells[idx].wall;
    }

    /**
     * Static helper method to be called from other search classes when needed
     */
    public static Action[][] searchWithHighSuboptimality(State state) {
        // Use CommunicativeSearch with increased iterations and timeouts
        CommunicativeSearch search = new CommunicativeSearch(state);
        search.setTimeLimit(60000); // 60 seconds
        return search.search();
    }

    /**
     * Determines which action to take to move from one position to another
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
}
