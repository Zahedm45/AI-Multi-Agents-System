import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConflictDecomposer {

    public static List<Map<String, Object>> decomposeConflict(Map<String, Object> conflict) {
        /**
         * Decomposes a conflict into two constraints.
         */
        int agent1 = (int) conflict.get("agent1");
        int agent2 = (int) conflict.get("agent2");
        Object location = conflict.get("location");
        int time = (int) conflict.get("time");

        Map<String, Object> constraint1 = new HashMap<>();
        constraint1.put("agent", agent1);
        constraint1.put("location", location);
        constraint1.put("time", time);

        Map<String, Object> constraint2 = new HashMap<>();
        constraint2.put("agent", agent2);
        constraint2.put("location", location);
        constraint2.put("time", time);

        List<Map<String, Object>> constraints = new ArrayList<>();
        constraints.add(constraint1);
        constraints.add(constraint2);
        return constraints;
    }

    public static void main(String[] args) {
        // Example Usage
        Map<String, Object> conflict = new HashMap<>();
        conflict.put("agent1", 0);
        conflict.put("agent2", 1);
        conflict.put("location", new Tuple(1, 1)); // Assuming Tuple class from previous example
        conflict.put("time", 2);

        List<Map<String, Object>> constraints = decomposeConflict(conflict);

        System.out.println("Constraint 1: " + constraints.get(0));
        System.out.println("Constraint 2: " + constraints.get(1));
    }
}