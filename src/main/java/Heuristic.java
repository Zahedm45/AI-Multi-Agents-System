import java.util.*;

public abstract class Heuristic implements Comparator<State> {

    public Heuristic(State initialState) {

    }

    public int h(State s) {
        /* Each of these boxes is considered to moved to it's goal cell.
        This is useful if there are multiple boxes for one goal cell. */

        Cell[][] cells = s.getCells();
        int agentLen = s.getAgents().length;
        HashSet<Box> set = new HashSet<>(Main.numOfBoxes, 1.0f);
        HashSet<Agent> agentsToMoveBox = new HashSet<>(agentLen, 1.0f);
        if (Main.DEBUG) {
            TestHelper2.checkDataSync(s);
        }


        int h = 0;
        Collection<Goal> goals = State.getGoalsByCoords().values();


        for (Goal goal: goals) {
            Coordinate goalCoords = goal.coords();
            //Cell goalCell = cells[goalCoords.row()][goalCoords.col()];

            ArrayList<Box> boxes = s.getBoxes(goal.name());
            if (boxes == null) {
                Assert.fail("It implies there is a goal cell without the corresponding object(agent/box) in the level.");
            }
            int dist = Main.numberOfCells;
            Box box = null;

            for (Box currBox : boxes) {

                // If goal object already on the goal cell?
                if (goal.coords() == currBox.coords()) {
                    box = currBox;
                    dist = 0;
                    break;
                }

                if (set.contains(currBox)) continue;
                int boxToGoalDist = Main.distances.get(goal.coords()).get(currBox.coords());
                ArrayList<Agent> agents = s.getAgents(currBox.color());
                Agent[] agentWrapper = new Agent[1];
                int agentToBoxDist = Dist.minDistAmongAgents(agents, currBox.coords(), agentWrapper);
                int totalDist = boxToGoalDist + agentToBoxDist;

                if (totalDist < dist) {
                    dist = totalDist;
                    box = currBox;
                    agentsToMoveBox.add(agentWrapper[0]);

                }
            }
            if (box == null) {
                Assert.fail("It should never be null");
            }
            set.add(box);
            h += dist;


/*            if (goalCell.isObjOnGoal(goal)) {
                h = h - 1;
                continue;
            };*/


            if (goal.type() == GoalType.agent) {
                int agentNum = Util.charToInt(goal.name());
                Agent agent = s.getAgent(agentNum);
                dist = Main.distances.get(agent.coords()).get(goal.coords());
                h = h + dist;
                agentsToMoveBox.add(agent);
                continue;
            }

        }


/*        Agent[] agents = s.getAgents();
        for (int i = 0; i < agentLen ; i++) {
            Agent agent = agents[i];
            if (!agentsToMoveBox.contains(agent)){
                if (s.jointAction[i].action.type == ActionType.NoOp) {
                    h = h - 1;
                }
            }
        }*/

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
