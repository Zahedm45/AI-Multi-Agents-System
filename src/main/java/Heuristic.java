import java.util.*;

public abstract class Heuristic implements Comparator<State> {

    public Heuristic(State initialState) {
        // Here's a chance to pre-process the static parts of the level.
    }

    public int h(State s) {
        HashSet<Box> set = new HashSet<>(Main.numOfBoxes, 1.0f);
        int h = 0;
        for (Goal goal: State.goalsByCoordinate.values()) {
            if (goal.type() == GoalType.agent) {
                continue;
            }


            //Cell goalCell = cells[goal.coords().row()][goal.coords().col()];
            ArrayList<Box> boxes = s.getBoxes(goal.name());
            if (boxes == null) {
                Assert.fail("It implies there is a goal cell without the corresponding object(agent/box) in the level.");
            }

            int dist = Main.numberOfCells;
            Box box = null;

            for (Box currBox : boxes) {

                // TODO If goal object already on the goal cell?
/*                if (goal.coords() == box.coords()) {

                }*/

                if (set.contains(currBox)) continue;
                int boxToGoalDist = Main.distances.get(goal.coords()).get(currBox.coords());
                ArrayList<Agent> agents = s.getAgents(currBox.color());
                int agentToBoxDist = Dist.minDistAmongAgents(agents, currBox.coords());
                int totalDist = boxToGoalDist + agentToBoxDist;

                if (totalDist < dist) {
                    dist = totalDist;
                    box = currBox;
                }
            }
            if (box == null) {
                Assert.fail("It should never be null");
            }
            set.add(box);
            h += dist;
        }

        return h;
    }

    public abstract int f(State s);

    @Override
    public int compare(State s1, State s2) {
        return this.f(s1) - this.f(s2);
    }




}

class HeuristicAStar extends Heuristic {

    public HeuristicAStar(State initialState) {
        super(initialState);
    }

    @Override
    public int f(State s) {
        return s.g() + this.h(s);
    }

    @Override
    public String toString() {
        return "A* evaluation";
    }
}



class HeuristicWeightedAStar extends Heuristic {
    private int w;

    public HeuristicWeightedAStar(State initialState, int w) {
        super(initialState);
        this.w = w;
    }

    @Override
    public int f(State s) {
        return s.g() + this.w * this.h(s);
    }

    @Override
    public String toString() {
        return String.format("WA*(%d) evaluation", this.w);
    }
}



class HeuristicGreedy
        extends Heuristic {
    public HeuristicGreedy(State initialState) {
        super(initialState);
    }

    @Override
    public int f(State s) {
        return this.h(s);
    }

    @Override
    public String toString() {
        return "greedy evaluation";
    }
}
