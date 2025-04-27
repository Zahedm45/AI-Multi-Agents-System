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
        Cell[][] cells = TestHelper.createCells(6, 6, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cells[2][1].coords(), 0, Color.Red));
        agents.add(new Agent(cells[1][2].coords(), 1, Color.Blue));

        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cells[1][1].coords(), '0', GoalType.agent));
        goals.add(new Goal(cells[2][2].coords(), '1', GoalType.agent));

        ArrayList<Box> boxes = new ArrayList<>();
        State initState = new State(cells, agents, boxes, walls, goals);
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        int initHash = initState.hashCode();
        State initStateCopy = Util.StateDeepCopy(initState);
        Assert.failIfFalse(initStateCopy == initState, false);
        Assert.failIfFalse(initStateCopy.equals(initState), true);
        Assert.failIfFalse(initHash, initStateCopy.hashCode());


        SerialOrdering so = new SerialOrdering(initState);
        so.initColorWisedGoal();

        State.solvedSubGoalStates = new ArrayList<>(so.colorWisedGoals.size());
        State.solvedSubGoalStates.add(initState);

        Assert.failIfFalse(so.colorWisedGoals.size(), 2);

        ColorWisedGoal subGoal1 = so.getSubGoal(Color.Red);
        Assert.failIfFalse(subGoal1.agents.size(), 1);
        Assert.failIfFalse(subGoal1.goals.size(), 1);
        Assert.failIfFalse(subGoal1.boxes.size(), 0);
        Assert.failIfFalse(subGoal1.agents.getFirst().number(), 0);
        Assert.failIfFalse(subGoal1.agents.getFirst() == initState.getAgent(0), false);
        // TODO also test with boxes if they are deep copied
        Assert.failIfFalse(subGoal1.agents.getFirst().equals(initState.getAgent(0)), true);

        ColorWisedGoal subGoal2 = so.getSubGoal(Color.Blue);
        Assert.failIfFalse(subGoal2.agents.size(), 1);
        Assert.failIfFalse(subGoal2.goals.size(), 1);
        Assert.failIfFalse(subGoal2.boxes.size(), 0);
        Assert.failIfFalse(subGoal2.agents.getFirst().number(), 1);
        Assert.failIfFalse(subGoal2.agents.getFirst() == initState.getAgent(1), false);
        Assert.failIfFalse(subGoal2.agents.getFirst().equals(initState.getAgent(1)), true);


        State.solvedSubGoalStates = new ArrayList<>();
        State.solvedSubGoalStates.add(initState);
        State subGoalState1 = so.creatSubGoalState(subGoal1);
        Assert.failIfFalse(initState == subGoalState1, false);
        Assert.failIfFalse(initHash == subGoalState1.hashCode(), false);
        Assert.failIfFalse(State.goals().length, 2);
        Assert.failIfFalse(initState.getCells()[1][1] == subGoalState1.getCells()[1][1], false);
        Assert.failIfFalse(initState.getCells()[2][1] == subGoalState1.getCells()[2][1], false);

        Assert.failIfFalse(initStateCopy.equals(initState), true);
        cellsContentsCheck(subGoal1, subGoalState1, initState, State.goalsByCoords());




        initState.printState("Initial state");
        subGoalState1.printState("Before -> Sub-Goal 1. Color: " + subGoal1.color);
        ArrayList<State> sub1States1 = subGoalState1.getExpandedStates();
        State.addGoals(subGoalState1, subGoal1.goals);
        Frontier frontier1 = new FrontierBestFirst(new HeuristicAStar(subGoalState1));
        ApplicableAction[][] subGoal1Plan = GraphSearch.search(subGoalState1, frontier1);
        Assert.failIfFalse(subGoal1Plan != null);
        so.applyPlan(subGoalState1, subGoal1Plan);
        subGoalState1.printState("After -> Sub-Goal 1. Color: " + subGoal1.color);




    }

    void cellsContentsCheck(ColorWisedGoal colorWisedGoal, State subGoalState, State initState, HashMap<Coordinate, Goal> initGoals) {
        Cell[][] cells1 = initState.getCells();
        Cell[][] cells2 = subGoalState.getCells();
        Assert.failIfFalse(cells1.length == cells2.length, true);

        for (int row = 0; row < cells1.length; row++) {
            for (int col = 0; col < cells1[row].length; col++) {
                Cell cell1 = cells1[row][col];
                Cell cell2 = cells2[row][col];
                Assert.failIfFalse(cell1 == cell2, false);
                if ((cell1.isFree() || cell1.isWall()) && !cell1.isGoalCell() ) {
                    Assert.failIfFalse(cell1.equals(cell2), true);
                }

                if (cell1.isGoalCell()) {
                    Goal goal = initGoals.get(cell1.coords());
                    if (colorWisedGoal.containsGoal(goal)) {
                        Assert.failIfFalse(cell1.equals(cell2), true);
                    } else {
                        Assert.failIfFalse(cell1.equals(cell2), false);
                    }
                }


                Agent agent1 = cell1.getAgent();
                if (agent1 == null) Assert.failIfFalse(cell2.getAgent() == null, true);
                else {
                    Agent agent2 = cell2.getAgent();
                    if (colorWisedGoal.containsAgent(agent2)) {
                        Assert.failIfFalse(cell1.equals(cell2), true);
                        Assert.failIfFalse(cell1.equals(cell2), true);
                    }
                    else Assert.failIfFalse(cell1.equals(cell2), false);
                }

                Box box1 = cell1.getBox();
                if (box1 == null) Assert.failIfFalse(cell2.getBox(), null);
                else {
                    if (colorWisedGoal.containsBox(box1)) {
                        Assert.failIfFalse(cell1.equals(cell2), true);
                        Assert.failIfFalse(box1.equals(cell2.getBox()), true);
                    }
                    else Assert.failIfFalse(cell1.equals(cell2), false);
                }
            }
        }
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

            Assert.failIfFalse(cell.getBox(), null);
            Assert.failIfFalse(cell.isFree(), false);
            Assert.failIfFalse(cell.isWall(), false);
            Assert.failIfFalse(cell.occupierType(), OccupierType.agent);
            agentSet.add(agent1);
        }

        for (ArrayList<Box> boxes: state.getAllBoxesByColor().values()) {
            for (Box box1: boxes) {
                Cell cell = cells[box1.row()][box1.col()];
                Box box2 = cell.getBox();
                if (box1 != box2) {
                    Assert.fail("Both boxes must have to be the same.");
                }
                Assert.failIfFalse(cell.getAgent(), null);
                Assert.failIfFalse(cell.isFree(), false);
                Assert.failIfFalse(cell.isWall(), false);
                Assert.failIfFalse(cell.occupierType(), OccupierType.box);
                boxSet.add(box1);

            }
        }


        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                Agent agent = cell.getAgent();
                if (agent != null) {
                    Assert.failIfFalse(agentSet.contains(agent), true);
                }
                Box box = cell.getBox();
                if (box != null) {
                    Assert.failIfFalse(boxSet.contains(box), true);
                }
            }
        }
    }



    static void addGoalsMethodTest(State state) {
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
            Assert.failIfFalse(found, true);
            Assert.failIfFalse(contain(goals, g1), true);
            if (g1.type() == GoalType.agent) {
                Assert.failIfFalse(contain(agentGoals, g1), true);

            } else if (g1.type() == GoalType.box) {
                Assert.failIfFalse(contain(boxGoals, g1), true);

            } else {
                Assert.fail("Unknown goal type!");
            }
        }


        Assert.failIfFalse(goals.length == agentGoals.length + boxGoals.length);
        Assert.failIfFalse(goals.length == goalsByName.size());
        Assert.failIfFalse(goals.length == goalsByCoordinate.size());


        int numOfGoalsInCells = 0;
        Cell[][] cells = state.getCells();
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                if (cell.isGoalCell()) {
                    numOfGoalsInCells++;
                    Goal goal1 = goalsByCoordinate.get(cell.coords());
                    //Assert.equal(goal != null, true);
                    Assert.failIfFalse(goal1 != null);
                }
            }
        }

        Assert.failIfFalse(numOfGoalsInCells, goals.length);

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
