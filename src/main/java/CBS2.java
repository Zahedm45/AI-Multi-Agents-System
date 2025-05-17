import java.util.*;

public class CBS2 {

    public Map<Integer, State> runCBS(List<Integer> agentIds) {
        PriorityQueue<CBSNode> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.cost));

        CBSNode root = new CBSNode();

        // Initial planning
        for (int agentId : agentIds) {
            List<Constraint> agentConstraints = new ArrayList<>();
            root.constraints.put(agentId, agentConstraints);

            State path = solveLowLevel(agentId, agentConstraints);
            if (path == null) return null;
            root.solutions.put(agentId, path);
        }

        root.cost = computeTotalCost(root.solutions);
        open.add(root);

        while (!open.isEmpty()) {
            CBSNode node = open.poll();

            Conflict conflict = findFirstConflict(node.solutions);
            if (conflict == null) {
                return node.solutions; // success
            }

            for (int agentId : List.of(conflict.agent1, conflict.agent2)) {
                CBSNode child = node.deepCopy();

                child.constraints.get(agentId).add(new Constraint(agentId, conflict.position, conflict.time));
                State newPath = solveLowLevel(agentId, child.constraints.get(agentId));
                if (newPath == null) continue; // dead end

                child.solutions.put(agentId, newPath);
                child.cost = computeTotalCost(child.solutions);
                open.add(child);
            }
        }

        return null; // no solution found
    }




    State solveLowLevel(int agentId, List<Constraint> constraints) {
        // Run A* or similar planner that avoids violating constraints
        // You already have this logic in `task.solve()` with `staticVal.constraints`
        return null;
    }

}


class Constraint {
    int agentId;
    int position; // or (x, y) or other encoding
    int time;

    public Constraint(int agentId, int position, int time) {
        this.agentId = agentId;
        this.position = position;
        this.time = time;
    }
}



class CBSNode {
    Map<Integer, State> solutions = new HashMap<>(); // AgentID → final state
    Map<Integer, List<Constraint>> constraints = new HashMap<>(); // AgentID → constraints
    int cost;

    public CBSNode deepCopy() {
        CBSNode copy = new CBSNode();
        for (Map.Entry<Integer, State> entry : solutions.entrySet()) {
            copy.solutions.put(entry.getKey(), entry.getValue()); // assuming deep enough
        }
        for (Map.Entry<Integer, List<Constraint>> entry : constraints.entrySet()) {
            copy.constraints.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
        copy.cost = this.cost;
        return copy;
    }
}



class Conflict {
    int agent1, agent2;
    int position;
    int time;

    public Conflict(int a1, int a2, int pos, int time) {
        agent1 = a1;
        agent2 = a2;
        position = pos;
        this.time = time;
    }
}
