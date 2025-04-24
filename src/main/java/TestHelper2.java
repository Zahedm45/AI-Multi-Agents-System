import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public class TestHelper2 {

    State s;

    public TestHelper2(State s) {
        this.s = s;
    }

    void dd() {

        ArrayList<State> s1 = s.getExpandedStates();

        for (State st : s1) {
            Action act0 = st.jointAction[0].action;
            Action act1 = st.jointAction[1].action;
            Action act2 = st.jointAction[2].action;
            if (act0 == Action.PushE && act1 == Action.MoveN && act2 == Action.PushSE) {
                ArrayList<State> s2 = st.getExpandedStates();
            }
        }


        // Actions Push(E,E), Move(N), Push(S,E)
/*        ApplicableAction[] jointAction = new ApplicableAction[3];
        jointAction[0] = new ApplicableAction(Action.PushE, destCoords);
        jointAction[0] = new */
    }


    static void checkDataSync(State state) {
        HashSet<Agent> agentSet = new HashSet<>();
        HashSet<Box> boxSet = new HashSet<>();


        Cell[][] cells = state.getCells();
        Agent[] agents = state.getAgents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent1 = agents[i];
            if (agent1 == null) {
                Assert.fail("Agent is null");
                state.printState("Data sync check.");
            }
            Cell cell = cells[agent1.row()][agent1.col()];
            Agent agent2 = cell.getAgent();
            if (agent1 != agent2) {
                Assert.fail("Both agents must be the same.");
            }

            Assert.equal(cell.getBox(), null);
            Assert.equal(cell.isFree(), false);
            Assert.equal(cell.isWall(), false);
            Assert.equal(cell.getOccupierType(), OccupierType.agent);
            agentSet.add(agent1);
        }

        for (ArrayList<Box> boxes: state.getAllBoxesByColor().values()) {
            for (Box box1: boxes) {
                Cell cell = cells[box1.row()][box1.col()];
                Box box2 = cell.getBox();
                if (box1 != box2) {
                    Assert.fail("Both boxes must have to be the same.");
                }
                Assert.equal(cell.getAgent(), null);
                Assert.equal(cell.isFree(), false);
                Assert.equal(cell.isWall(), false);
                Assert.equal(cell.getOccupierType(), OccupierType.box);
                boxSet.add(box1);

            }
        }


        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                Agent agent = cell.getAgent();
                if (agent != null) {
                    Assert.equal(agentSet.contains(agent), true);
                }
                Box box = cell.getBox();
                if (box != null) {
                    Assert.equal(boxSet.contains(box), true);
                }
            }
        }
    }

    static void addGoalsMethodTest() {
        Goal[] goals = State.goals();
        Goal[] agentGoals = State.agentGoals();
        Goal[] boxGoals = State.boxGoals();
        HashMap<Coordinate, Goal> goalsByCoordinate = State.getGoalsByCoords();
        HashMap<Character, ArrayList<Goal>> goalsByName = State.getGoalByName();

        for (Goal g1: goalsByCoordinate.values()) {
            boolean found = false;
            for (Goal g2: goalsByName.get(g1.name())) {
                if (g1 == g2) {
                    found = true;
                    break;
                }
            }
            Assert.equal(found, true);
            Assert.equal(contain(goals, g1), true);
            if (g1.type() == GoalType.agent) {
                Assert.equal(contain(agentGoals, g1), true);

            } else if (g1.type() == GoalType.box) {
                Assert.equal(contain(boxGoals, g1), true);

            } else {
                Assert.fail("Unknown goal type!");
            }



        }

    }

    static boolean contain(Goal[] goals, Goal goal) {
        for (Goal g :goals) {
            if (g == goal) {
                return true;
            }
        }
        return false;
    }
}
