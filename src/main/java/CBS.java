import java.util.*;

class CBSNode implements Comparable<CBSNode> {
    public List<List<Object>> constraints;
    public List<List<Tuple>> paths;
    public int cost;
    public int heuristic;
    public int f_value;

    public CBSNode(List<List<Object>> constraints, List<List<Tuple>> paths, int cost, int heuristic) {
        this.constraints = constraints;
        this.paths = paths;
        this.cost = cost;
        this.heuristic = heuristic;
        this.f_value = this.cost + this.heuristic;
    }

    @Override
    public int compareTo(CBSNode other) {
        return Integer.compare(this.f_value, other.f_value);
    }
}

class Tuple {
    public int x, y;

    public Tuple(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tuple tuple = (Tuple) obj;
        return x == tuple.x && y == tuple.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}

public class CBS {

    public static List<Object> isConflict(List<Tuple> path1, List<Tuple> path2) {
        int maxT = Math.max(path1.size(), path2.size());
        for (int t = 0; t < maxT; t++) {
            Tuple pos1 = path1.get(Math.min(t, path1.size() - 1));
            Tuple pos2 = path2.get(Math.min(t, path2.size() - 1));

            if (pos1.equals(pos2)) {
                return Arrays.asList("vertex", t, pos1); // Vertex conflict
            }

            if (t > 0) {
                Tuple prev_pos1 = path1.get(Math.min(t - 1, path1.size() - 1));
                Tuple prev_pos2 = path2.get(Math.min(t - 1, path2.size() - 1));
                if (pos1.equals(prev_pos2) && pos2.equals(prev_pos1)) {
                    return Arrays.asList("edge", t, Arrays.asList(prev_pos1, pos1)); // Edge conflict
                }
            }
        }
        return null;
    }

    public static int calculateCost(List<List<Tuple>> paths) {
        int cost = 0;
        for (List<Tuple> path : paths) {
            cost += path.size() - 1;
        }
        return cost;
    }

    public static List<Tuple> aStar(Tuple start, Tuple goal, List<List<Object>> constraints, int[][] grid) {
        PriorityQueue<AStarNode> openList = new PriorityQueue<>(Comparator.comparingInt(n -> n.f_value));
        Set<List<Tuple>> closedSet = new HashSet<>();

        openList.add(new AStarNode(0, Collections.singletonList(start)));

        while (!openList.isEmpty()) {
            AStarNode current = openList.poll();
            List<Tuple> path = current.path;
            Tuple node = path.get(path.size() - 1);

            if (node.equals(goal)) {
                return path;
            }

            if (closedSet.contains(path)) {
                continue;
            }
            closedSet.add(path);

            int t = path.size() - 1; // Current time step

            // Possible moves (up, down, left, right, stay)
            int[][] moves = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}, {0, 0}};

            for (int[] move : moves) {
                Tuple next_node = new Tuple(node.x + move[0], node.y + move[1]);

                if (0 <= next_node.x && next_node.x < grid.length &&
                        0 <= next_node.y && next_node.y < grid[0].length &&
                        grid[next_node.x][next_node.y] == 0) { // 0 means free cell

                    // Check vertex constraints
                    boolean vertex_constrained = false;
                    for (List<Object> constraint : constraints) {
                        if (constraint.get(0).equals("vertex") &&
                                ((int) constraint.get(1)) == t + 1 &&
                                ((Tuple) constraint.get(2)).equals(next_node)) {
                            vertex_constrained = true;
                            break;
                        }
                    }

                    // Check edge constraints
                    boolean edge_constrained = false;
                    if (t > 0) {
                        for (List<Object> constraint : constraints) {
                            if (constraint.get(0).equals("edge") &&
                                    ((int) constraint.get(1)) == t + 1 &&
                                    (((List<Tuple>) constraint.get(2)).get(0).equals(node) && ((List<Tuple>) constraint.get(2)).get(1).equals(next_node))) {
                                edge_constrained = true;
                                break;
                            }
                        }
                    }

                    if (!vertex_constrained && !edge_constrained) {
                        List<Tuple> new_path = new ArrayList<>(path);
                        new_path.add(next_node);
                        int new_f_value = new_path.size() - 1 + heuristic(next_node, goal);
                        openList.add(new AStarNode(new_f_value, new_path));
                    }
                }
            }
        }

        return null;
    }

    static class AStarNode {
        int f_value;
        List<Tuple> path;

        public AStarNode(int f_value, List<Tuple> path) {
            this.f_value = f_value;
            this.path = path;
        }
    }

    public static int heuristic(Tuple node, Tuple goal) {
        // Manhattan distance heuristic
        return Math.abs(node.x - goal.x) + Math.abs(node.y - goal.y);
    }

    public static List<List<Tuple>> conflictBasedSearch(List<Tuple> starts, List<Tuple> goals, int[][] grid) {
        // Initial paths (no constraints)
        List<List<Tuple>> initial_paths = new ArrayList<>();
        for (int i = 0; i < starts.size(); i++) {
            List<Tuple> path = aStar(starts.get(i), goals.get(i), new ArrayList<>(), grid);
            if (path == null) {
                return null; // No initial path found for an agent
            }
            initial_paths.add(path);
        }

        CBSNode root_node = new CBSNode(new ArrayList<>(), initial_paths, calculateCost(initial_paths), 0);
        PriorityQueue<CBSNode> open_list = new PriorityQueue<>();
        open_list.add(root_node);

        while (!open_list.isEmpty()) {
            CBSNode node = open_list.poll();

            // Check for conflicts
            List<Object> conflict = null;
            int agent1 = -1, agent2 = -1;
            for (int i = 0; i < node.paths.size(); i++) {
                for (int j = i + 1; j < node.paths.size(); j++) {
                    conflict = isConflict(node.paths.get(i), node.paths.get(j));
                    if (conflict != null) {
                        agent1 = i;
                        agent2 = j;
                        break;
                    }
                }
                if (conflict != null) {
                    break;
                }
            }

            if (conflict == null) {
                return node.paths; // No conflicts, solution found!
            }

            // Create new constraints and nodes
            String conflict_type = (String) conflict.get(0);
            int time = (int) conflict.get(1);
            Object location = conflict.get(2);

            // Create two new nodes with constraints for each agent involved in the conflict
            List<List<Object>> constraints1 = new ArrayList<>(node.constraints);
            List<Object> constraint1 = new ArrayList<>();
            constraint1.add(conflict_type.equals("vertex") ? "vertex" : "edge");
            constraint1.add(time);
            constraint1.add(location);
            constraints1.add(constraint1);

            List<List<Object>> constraints2 = new ArrayList<>(node.constraints);
            List<Object> constraint2 = new ArrayList<>();
            constraint2.add(conflict_type.equals("vertex") ? "vertex" : "edge");
            constraint2.add(time);
            constraint2.add(location);
            constraints2.add(constraint2);


            // Find new paths for each agent with the new constraints
            List<Tuple> path1 = aStar(starts.get(agent1), goals.get(agent1), constraints1, grid);
            List<Tuple> path2 = aStar(starts.get(agent2), goals.get(agent2), constraints2, grid);

            // Create new paths for all agents, keeping the other agents' paths the same
            List<List<Tuple>> new_paths1 = new ArrayList<>(node.paths);
            List<List<Tuple>> new_paths2 = new ArrayList<>(node.paths);

            // Need to create copies of the lists, otherwise all paths will be the same
            new_paths1.set(agent1, new ArrayList<>());
            new_paths2.set(agent2, new ArrayList<>());

            if (path1 != null) {
                new_paths1.set(agent1, path1);
                List<List<Tuple>> temp_paths1 = new ArrayList<>(node.paths);
                temp_paths1.set(agent1, path1);
                int cost1 = calculateCost(temp_paths1);
                CBSNode new_node1 = new CBSNode(constraints1, temp_paths1, cost1, 0);
                open_list.add(new_node1);
            }

            if (path2 != null) {
                new_paths2.set(agent2, path2);
                List<List<Tuple>> temp_paths2 = new ArrayList<>(node.paths);
                temp_paths2.set(agent2, path2);
                int cost2 = calculateCost(temp_paths2);
                CBSNode new_node2 = new CBSNode(constraints2, temp_paths2, cost2, 0);
                open_list.add(new_node2);
            }
        }

        return null; // No solution found
    }

    public static void main(String[] args) {
        // Example usage:
        List<Tuple> starts = Arrays.asList(new Tuple(0, 0), new Tuple(2, 0));
        List<Tuple> goals = Arrays.asList(new Tuple(2, 2), new Tuple(0, 2));
        int[][] grid = {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
        };

        List<List<Tuple>> result = conflictBasedSearch(starts, goals, grid);

        if (result != null) {
            System.out.println("Solution found:");
            for (int i = 0; i < result.size(); i++) {
                System.out.println("Agent " + i + ": " + result.get(i));
            }
        } else {
            System.out.println("No solution found.");
        }
    }
}