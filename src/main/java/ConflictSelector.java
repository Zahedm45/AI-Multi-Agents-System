import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

public class ConflictSelector {

    public static Map<String, Object> selectConflict(List<Map<String, Object>> conflicts, List<List<Tuple>> agentPaths, int[][] gridMap) {
        /**
         * Selects the conflict with the highest estimated cost.
         */
        Map<String, Object> bestConflict = null;
        double bestCost = -1;
        for (Map<String, Object> conflict : conflicts) {
            double cost = estimateConflictCost(conflict, agentPaths, gridMap);
            if (cost > bestCost) {
                bestCost = cost;
                bestConflict = conflict;
            }
        }
        return bestConflict;
    }

    public static double estimateConflictCost(Map<String, Object> conflict, List<List<Tuple>> agentPaths, int[][] gridMap) {
        /**
         * Estimates the cost of resolving a conflict.  A simple heuristic is to
         * consider the distance of the involved agents to their goals.
         */
        int agent1 = (int) conflict.get("agent1");
        int agent2 = (int) conflict.get("agent2");
        // Manhattan distance heuristic
        Tuple goal1 = agentPaths.get(agent1).get(agentPaths.get(agent1).size() - 1);
        Tuple goal2 = agentPaths.get(agent2).get(agentPaths.get(agent2).size() - 1);
        Tuple conflictLocation = (Tuple) conflict.get("location");

        double cost1 = Math.abs(goal1.x - conflictLocation.x) + Math.abs(goal1.y - conflictLocation.y);
        double cost2 = Math.abs(goal2.x - conflictLocation.x) + Math.abs(goal2.y - conflictLocation.y);
        return cost1 + cost2;
    }

    public static void main(String[] args) {
        // Example Usage:
        // Create some dummy data for testing
        List<List<Tuple>> agentPaths = new ArrayList<>();
        agentPaths.add(List.of(new Tuple(0, 0), new Tuple(1, 1), new Tuple(2, 2))); // Agent 0's path
        agentPaths.add(List.of(new Tuple(0, 2), new Tuple(1, 1), new Tuple(2, 0))); // Agent 1's path

        List<Map<String, Object>> conflicts = new ArrayList<>();
        Map<String, Object> conflict1 = new HashMap<>();
        conflict1.put("agent1", 0);
        conflict1.put("agent2", 1);
        conflict1.put("location", new Tuple(1, 1));
        conflicts.add(conflict1);

        int[][] gridMap = {{0, 0, 0}, {0, 0, 0}, {0, 0, 0}};

        Map<String, Object> selectedConflict = selectConflict(conflicts, agentPaths, gridMap);

        if (selectedConflict != null) {
            System.out.println("Selected Conflict: " + selectedConflict);
            double cost = estimateConflictCost(selectedConflict, agentPaths, gridMap);
            System.out.println("Estimated Cost: " + cost);
        } else {
            System.out.println("No conflicts to select.");
        }
    }
}