import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeSet;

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




    void SerialOrderingTest() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = TestHelper.createCells(4, 4, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cells[2][3].coords(), 0, Color.Red));
        agents.add(new Agent(cells[1][2].coords(), 1, Color.Blue));

        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cells[1][1].coords(), '0', GoalType.agent));
        goals.add(new Goal(cells[1][1].coords(), '1', GoalType.agent));

        ArrayList<Box> boxes = new ArrayList<>();
        State initState = new State(cells, agents, boxes, walls, goals);
        State initStateCopy = Util.StateDeepCopy(initState);
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        Assert.equal(initStateCopy == initState, false);
        Assert.equal(initStateCopy.equals(initState), true);

        SerialOrdering so = new SerialOrdering(initState);
        so.initColorWisedGoal();

        State.solvedSubGoalStates = new ArrayList<>(so.colorWisedGoals.size());
        State.solvedSubGoalStates.add(initState);

        Assert.equal(so.colorWisedGoals.size(), 2);

        ColorWisedGoal subGoal1 = so.getSubGoal(Color.Red);
        Assert.equal(subGoal1.agents.size(), 1);
        Assert.equal(subGoal1.goals.size(), 1);
        Assert.equal(subGoal1.boxes.size(), 0);
        Assert.equal(subGoal1.agents.getFirst().number(), 0);
        Assert.equal(subGoal1.agents.getFirst() == initState.getAgent(0), false);
        // TODO also test with boxes if they are deep copied
        Assert.equal(subGoal1.agents.getFirst().equals(initState.getAgent(0)), true);

        ColorWisedGoal subGoal2 = so.getSubGoal(Color.Blue);
        Assert.equal(subGoal2.agents.size(), 1);
        Assert.equal(subGoal2.goals.size(), 1);
        Assert.equal(subGoal2.boxes.size(), 0);
        Assert.equal(subGoal2.agents.getFirst().number(), 1);
        Assert.equal(subGoal2.agents.getFirst() == initState.getAgent(1), false);
        Assert.equal(subGoal2.agents.getFirst().equals(initState.getAgent(1)), true);



        State.solvedSubGoalStates = new ArrayList<>();
        State.solvedSubGoalStates.add(initState);
        so.creatSubGoalState(subGoal1);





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
            Assert.equal(cell.occupierType(), OccupierType.agent);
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
                Assert.equal(cell.occupierType(), OccupierType.box);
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
        HashMap<Coordinate, Goal> goalsByCoordinate = State.goalsByCoords();
        HashMap<Character, ArrayList<Goal>> goalsByName = State.goalsByName();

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
