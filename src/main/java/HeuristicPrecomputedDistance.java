import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

/**
 * A heuristic that uses pre-calculated distances for more accurate pathfinding
 * in maze-like environments where Manhattan distance can be misleading.
 */
public class HeuristicPrecomputedDistance extends Heuristic {
    
    private final Int2ObjectMap<Int2IntMap> distances;
    
    public HeuristicPrecomputedDistance(State initialState) {
        super(initialState);
        this.distances = Main.distances;
        
        if (this.distances == null || this.distances.isEmpty()) {
            System.err.println("WARNING: Distance map is empty! Falling back to Manhattan distance.");
        }
    }
    
    @Override
    public int f(State state) {
        return state.g() + h(state);
    }
    
    private int h(State state) {
        int sum = 0;
        
        // For each agent, calculate the true distance to its goal
        for (int i = 0; i < state.agentPos.length; i++) {
            int agentPos = state.agentPos[i];
            
            // Find this agent's goal
            for (Goal goal : State.agentGoals) {
                if (goal.name == State.agents[i].numChar) {
                    int goalPos = goal.flattenedIdx;
                    
                    // Use pre-calculated distances if available
                    if (distances != null && !distances.isEmpty()) {
                        Integer distance = DistFlat.shortestPath(agentPos, goalPos, distances);
                        if (distance != null) {
                            sum += distance;
                        } else {
                            // Fallback to Manhattan if no path found
                            int[] agentRC = Util.unflattenedIdx(agentPos);
                            int[] goalRC = Util.unflattenedIdx(goalPos);
                            sum += Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
                        }
                    } else {
                        // Fallback to Manhattan if no distance map
                        int[] agentRC = Util.unflattenedIdx(agentPos);
                        int[] goalRC = Util.unflattenedIdx(goalPos);
                        sum += Math.abs(agentRC[0] - goalRC[0]) + Math.abs(agentRC[1] - goalRC[1]);
                    }
                    
                    break;
                }
            }
        }
        
        // Add a small penalty for agent proximity to avoid conflicts
        sum += calculateAgentProximityPenalty(state);
        
        return sum;
    }
    
    /**
     * Calculate penalty for agents being too close to each other
     * which could lead to conflicts. This is especially important
     * in narrow corridors.
     */
    private int calculateAgentProximityPenalty(State state) {
        int penalty = 0;
        
        for (int i = 0; i < state.agentPos.length; i++) {
            for (int j = i + 1; j < state.agentPos.length; j++) {
                int pos1 = state.agentPos[i];
                int pos2 = state.agentPos[j];
                
                // Use pre-calculated distances if available
                if (distances != null && !distances.isEmpty()) {
                    Integer distance = DistFlat.shortestPath(pos1, pos2, distances);
                    if (distance != null) {
                        // Add higher penalty for closer agents
                        if (distance == 0) {
                            penalty += 10; // Severe penalty for same position
                        } else if (distance == 1) {
                            penalty += 5;  // High penalty for adjacent positions
                        } else if (distance == 2) {
                            penalty += 2;  // Moderate penalty for nearby positions
                        }
                    }
                } else {
                    // Fallback to Manhattan distance
                    int[] rc1 = Util.unflattenedIdx(pos1);
                    int[] rc2 = Util.unflattenedIdx(pos2);
                    int manhattanDist = Math.abs(rc1[0] - rc2[0]) + Math.abs(rc1[1] - rc2[1]);
                    
                    if (manhattanDist == 0) {
                        penalty += 10;
                    } else if (manhattanDist == 1) {
                        penalty += 5;
                    } else if (manhattanDist == 2) {
                        penalty += 2;
                    }
                }
            }
        }
        
        return penalty;
    }
} 