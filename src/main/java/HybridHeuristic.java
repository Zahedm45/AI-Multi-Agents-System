import it.unimi.dsi.fastutil.ints.Int2IntMap;
import java.util.*;

/**
 * HybridHeuristic is a specialized heuristic for A* search that optimizes for multi-agent pathfinding.
 * It combines:
 * 1. Manhattan distance-based goal distance
 * 2. Conflict avoidance between agents
 * 3. Path coordination strategies
 */
public class HybridHeuristic extends Heuristic {
    private final State initialState;
    private final int agentCount;
    private final Map<Integer, Integer> agentGoals = new HashMap<>();
    
    /**
     * Constructor for HybridHeuristic
     */
    public HybridHeuristic(State initialState) {
        super(initialState);
        this.initialState = initialState;
        this.agentCount = initialState != null ? initialState.agentPos.length : 0;
        initializeAgentGoals();
    }
    
    /**
     * Initialize mapping from agent to its goal position
     */
    private void initializeAgentGoals() {
        if (initialState == null || State.agentGoals == null || State.agents == null) {
            return;
        }
        
        for (int i = 0; i < agentCount && i < State.agents.length; i++) {
            if (State.agents[i] == null) continue;
            
            for (Goal goal : State.agentGoals) {
                if (goal != null && goal.name == State.agents[i].numChar) {
                    agentGoals.put(i, goal.flattenedIdx);
                    break;
                }
            }
        }
    }
    
    /**
     * Calculate the heuristic value of a state
     */
    @Override
    public int f(State state) {
        return calculateHeuristic(state);
    }
    
    /**
     * Compare two states based on their heuristic values
     */
    @Override
    public int compare(State s1, State s2) {
        return f(s1) - f(s2);
    }
    
    /**
     * Calculate the heuristic value of a state
     */
    public int calculateHeuristic(State state) {
        if (state == null || state.agentPos == null || state.agentPos.length == 0) {
            return 0;
        }
        
        int sum = 0;
        
        // 1. Sum Manhattan distances of each agent to its goal
        for (int i = 0; i < state.agentPos.length; i++) {
            int agentPos = state.agentPos[i];
            Integer goalPos = agentGoals.get(i);
            
            if (goalPos != null) {
                // If we have precomputed distance maps, use them
                if (Main.distances != null) {
                    Int2IntMap distMap = Main.distances.get(agentPos);
                    if (distMap != null && distMap.containsKey(goalPos.intValue())) {
                        sum += distMap.get(goalPos.intValue());
                        continue;
                    }
                }
                
                // Otherwise, use Manhattan distance
                try {
                    int[] agentRC = Util.unflattenedIdx(agentPos);
                    int[] goalRC = Util.unflattenedIdx(goalPos);
                    sum += Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
                } catch (Exception e) {
                    // In case of index error, add a default value
                    sum += 10;
                }
            }
        }
        
        // 2. Add penalties for agent proximity to encourage spreading out
        sum += calculateAgentInterferenceRisk(state);
        
        // 3. Add penalties for potential deadlock situations
        sum += calculateDeadlockRisk(state);
        
        // 4. Add bonuses for coordination
        sum -= calculateCoordinationBonus(state);
        
        return sum;
    }
    
    /**
     * Calculate risk of agents interfering with each other's paths
     */
    private int calculateAgentInterferenceRisk(State state) {
        int interferenceRisk = 0;
        
        if (state == null || state.agentPos == null) {
            return interferenceRisk;
        }
        
        // Check agents that are very close to each other
        for (int i = 0; i < state.agentPos.length; i++) {
            for (int j = i + 1; j < state.agentPos.length; j++) {
                try {
                    int pos1 = state.agentPos[i];
                    int pos2 = state.agentPos[j];
                    
                    // Calculate Manhattan distance between agents
                    int[] rc1 = Util.unflattenedIdx(pos1);
                    int[] rc2 = Util.unflattenedIdx(pos2);
                    int distance = Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
                    
                    // Agents that are close might interfere with each other
                    if (distance < 3) {
                        // Higher penalty for agents too close
                        interferenceRisk += 3 - distance;
                        
                        // Add extra penalty if agents are on the same row or column
                        if (rc1[0] == rc2[0] || rc1[1] == rc2[1]) {
                            interferenceRisk += 1;
                        }
                    }
                } catch (Exception e) {
                    // Skip this pair if there's an error
                    continue;
                }
            }
        }
        
        return interferenceRisk;
    }
    
    /**
     * Calculate risk of deadlock situations where agents block each other
     */
    private int calculateDeadlockRisk(State state) {
        int deadlockRisk = 0;
        
        if (state == null || state.agentPos == null || State.cells == null) {
            return deadlockRisk;
        }
        
        // Define what constitutes a potential deadlock (e.g., narrow corridors)
        for (int i = 0; i < state.agentPos.length; i++) {
            try {
                int agentPos = state.agentPos[i];
                int[] agentRC = Util.unflattenedIdx(agentPos);
                
                // Check if agent is in a narrow space
                int freeNeighbors = countFreeNeighbors(agentPos);
                
                // Agents in spaces with few exits might be in deadlock situations
                if (freeNeighbors <= 2) {
                    deadlockRisk += (3 - freeNeighbors);
                    
                    // Check if another agent is nearby in the narrow space
                    for (int j = 0; j < state.agentPos.length; j++) {
                        if (i == j) continue;
                        
                        int otherPos = state.agentPos[j];
                        int[] otherRC = Util.unflattenedIdx(otherPos);
                        int distance = Math.abs(agentRC[0] - otherRC[0]) + Math.abs(agentRC[1] - otherRC[1]);
                        
                        if (distance <= 2 && countFreeNeighbors(otherPos) <= 2) {
                            // Two agents in narrow spaces near each other
                            deadlockRisk += 3;
                        }
                    }
                }
            } catch (Exception e) {
                // Skip this agent if there's an error
                continue;
            }
        }
        
        return deadlockRisk;
    }
    
    /**
     * Calculate bonus for coordination between agents
     */
    private int calculateCoordinationBonus(State state) {
        int coordinationBonus = 0;
        
        if (state == null || state.agentPos == null || initialState == null) {
            return coordinationBonus;
        }
        
        // Reward states where agents are making progress towards their goals
        for (int i = 0; i < state.agentPos.length && i < initialState.agentPos.length; i++) {
            try {
                int agentPos = state.agentPos[i];
                Integer goalPos = agentGoals.get(i);
                
                if (goalPos != null) {
                    int initialDist = calculateDistance(initialState.agentPos[i], goalPos);
                    int currentDist = calculateDistance(agentPos, goalPos);
                    
                    // Reward progress toward goal
                    coordinationBonus += Math.max(0, initialDist - currentDist);
                    
                    // Extra bonus if agent is at goal
                    if (agentPos == goalPos) {
                        coordinationBonus += 5;
                    }
                }
            } catch (Exception e) {
                // Skip this agent if there's an error
                continue;
            }
        }
        
        return coordinationBonus;
    }
    
    /**
     * Count number of free neighboring cells
     */
    private int countFreeNeighbors(int position) {
        int count = 0;
        
        try {
            int[] rc = Util.unflattenedIdx(position);
            int r = rc[0];
            int c = rc[1];
            
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] dir : directions) {
                int nr = r + dir[0];
                int nc = c + dir[1];
                
                // Check bounds
                if (nr >= 0 && nr < Main.numRows && nc >= 0 && nc < Main.numCols) {
                    int neighborPos = Util.flattenedIdx(nr, nc);
                    if (neighborPos >= 0 && neighborPos < State.cells.length && !State.cells[neighborPos].wall) {
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            // Return default value if there's an error
            return 2;
        }
        
        return count;
    }
    
    /**
     * Calculate distance between two positions
     */
    private int calculateDistance(int pos1, int pos2) {
        // If we have precomputed distance maps, use them
        if (Main.distances != null) {
            Int2IntMap distMap = Main.distances.get(pos1);
            if (distMap != null && distMap.containsKey(pos2)) {
                return distMap.get(pos2);
            }
        }
        
        // Otherwise, use Manhattan distance
        try {
            int[] rc1 = Util.unflattenedIdx(pos1);
            int[] rc2 = Util.unflattenedIdx(pos2);
            return Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
        } catch (Exception e) {
            // Return a default large value in case of error
            return 100;
        }
    }
    
    @Override
    public String toString() {
        return "hybrid heuristic";
    }
}