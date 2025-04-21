import java.util.*;

public abstract class Heuristic implements Comparator<State> {

    public Heuristic(State initialState) {
        // Here's a chance to pre-process the static parts of the level.
    }

    public int h(State s) {
        HashSet<Box> set = new HashSet<>(Main.numOfBoxes, 1.0f);
        int h = 0;

        for (Goal goal: State.goalsByCoordinate.values()) {
            //Cell goalCell = cells[goal.coords().row()][goal.coords().col()];
            ArrayList<Box> boxes = s.getBoxes(goal.name());

            int dist = Main.numberOfCells;
            Box box = null;
            for (Box currBox : boxes) {
                if (set.contains(currBox)) continue;
                int val = Main.distances.get(goal.coords()).get(currBox.coords());
                if (val < dist) {
                    dist = val;
                    box = currBox;
                }
            }
            if (box == null) {
                Assert.fail("box should never be null");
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
