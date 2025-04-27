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


    void serialOrderingTestOnLevelACG() {
/*
        if (!Main.levelName.equals("ACG")) return;
        State initState2 = Util.stateDeepCopy(s);
        State initState = s;
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        int initHash = initState.hashCode();

        SerialOrdering so = new SerialOrdering(initState);
        so.initColorWisedGoal();

        ArrayList<ColorWisedGoal> colorWisedGoals = so.colorWisedGoals;
        Assert.equals(colorWisedGoals.size() == 2);
        ColorWisedGoal goalBlue = so.getSubGoal(Color.Blue);
        Assert.equals(goalBlue.boxes.size() == 0);
        Assert.equals(goalBlue.goals.size() == 2);
        Assert.equals(goalBlue.agents.size() == 2);
        for (int i = 0; i < initState.getAgents().length; i++) {
            for (Agent a:goalBlue.agents) {
                Assert.equals(initState.getAgents()[i] != a);
            }
        }

        Assert.equals(goalBlue.containsAgent(initState.getAgent(0)));
        Assert.equals(goalBlue.containsAgent(initState.getAgent(2)));

        // Goal Red
        ColorWisedGoal goalRed = so.getSubGoal(Color.Red);
        Assert.equals(goalRed.boxes.size() == 0);
        Assert.equals(goalRed.goals.size() == 2);
        Assert.equals(goalRed.agents.size() == 2);

        for (int i = 0; i < initState.getAgents().length; i++) {
            for (Agent a:goalRed.agents) {
                Assert.equals(initState.getAgents()[i] != a);
            }
        }

        Assert.equals(goalRed.containsAgent(initState.getAgent(3)));
        Assert.equals(goalRed.containsAgent(initState.getAgent(1)));


        State.solvedSubGoalStates = new ArrayList<>(so.colorWisedGoals.size());
        State.solvedSubGoalStates.add(initState);

        // State Blue
        State stateBlue = so.creatSubGoalState(goalBlue);
        Assert.equals(stateBlue != initState);
        Assert.equals(!stateBlue.equals(initState));
        Assert.equals(stateBlue.getAgents().length == 2);
        Assert.equals(stateBlue.getAgents()[0].number() == 0);
        Assert.equals(stateBlue.getAgents()[1].number() == 2);
        State.addGoals(stateBlue, goalBlue.goals);
        ArrayList<State> statesBlue = stateBlue.getExpandedStates();
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveN, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveN, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveS, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveS, Action.MoveW}));
        Assert.equals(Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveE}));
        Assert.equals(Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveS}));



        // State Red
        State stateRed = so.creatSubGoalState(goalRed);
        Assert.equals(stateRed.getAgents()[0].number() == 1);
        Assert.equals(stateRed.getAgents()[1].number() == 3);

        ArrayList<State> statesRed = stateRed.getExpandedStates();
        Assert.equals(Util.isStatesContainMove(statesRed, new Action[]{Action.MoveN, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveN, Action.MoveW}));
        Assert.equals(Util.isStatesContainMove(statesRed, new Action[]{Action.MoveS, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveS, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveE}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveS}));


        State.addGoals(initState, staticValKeeper.goals);
        initState.printState("Initial state");
        State.addGoals(stateBlue, goalBlue.goals);
        stateBlue.printState("Before -> Sub-Goal of Color: " + goalBlue.color);
        Frontier frontier1 = new FrontierBestFirst(new HeuristicAStar(stateBlue));
        ApplicableAction[][] subGoal1Plan = GraphSearch.search(stateBlue, frontier1);
        Assert.equals(subGoal1Plan != null);
        State solvedState = so.applyPlan(stateBlue, subGoal1Plan);
        solvedState.printState("After -> Sub-Goal of Color: " + goalBlue.color);
        State.solvedSubGoalStates.add(solvedState);

        statesRed = stateRed.getExpandedStates();
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveE, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveE, Action.MoveE}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveE, Action.MoveW}));

*/



    }


    void serialOrderingTest() {
    /*    ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = TestHelper.createCells(6, 6, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cells[2][1].coords(), 0, Color.Red));
        agents.add(new Agent(cells[2][2].coords(), 1, Color.Blue));

        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cells[1][1].coords(), '0', GoalType.agent));
        goals.add(new Goal(cells[3][2].coords(), '1', GoalType.agent));

        ArrayList<Box> boxes = new ArrayList<>();
        State initState = new State(cells, agents, boxes, walls, goals);
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        int initHash = initState.hashCode();
        State initStateCopy = Util.stateDeepCopy(initState);
        Assert.equals(initStateCopy == initState, false);
        Assert.equals(initStateCopy.equals(initState), true);
        Assert.equals(initHash, initStateCopy.hashCode());


        SerialOrdering so = new SerialOrdering(initState);
        so.initColorWisedGoal();

        State.solvedSubGoalStates = new ArrayList<>(so.colorWisedGoals.size());
        State.solvedSubGoalStates.add(initState);

        Assert.equals(so.colorWisedGoals.size(), 2);

        ColorWisedGoal subGoal1 = so.getSubGoal(Color.Red);
        Assert.equals(subGoal1.agents.size(), 1);
        Assert.equals(subGoal1.goals.size(), 1);
        Assert.equals(subGoal1.boxes.size(), 0);
        Assert.equals(subGoal1.agents.getFirst().number(), 0);
        Assert.equals(subGoal1.agents.getFirst() == initState.getAgent(0), false);
        // TODO also test with boxes if they are deep copied
        Assert.equals(subGoal1.agents.getFirst().equals(initState.getAgent(0)), true);

        ColorWisedGoal subGoal2 = so.getSubGoal(Color.Blue);
        Assert.equals(subGoal2.agents.size(), 1);
        Assert.equals(subGoal2.goals.size(), 1);
        Assert.equals(subGoal2.boxes.size(), 0);
        Assert.equals(subGoal2.agents.getFirst().number(), 1);
        Assert.equals(subGoal2.agents.getFirst() == initState.getAgent(1), false);
        Assert.equals(subGoal2.agents.getFirst().equals(initState.getAgent(1)), true);


        State.solvedSubGoalStates = new ArrayList<>();
        // Goal color red
        State.solvedSubGoalStates.add(initState);
        State subGoalState1 = so.creatSubGoalState(subGoal1);
        ArrayList<State> subStates1 = subGoalState1.getExpandedStates();
        Assert.equals(subStates1.size(), 3);
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.NoOp}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveN}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveS}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveE}), false);
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveW}), false);
        State solvedState1 = runAlgoTest(initState, subGoalState1, subGoal1, so, initHash, initStateCopy);
        State.solvedSubGoalStates.add(solvedState1);
        State.addStaticValues(staticValKeeper, initState);
        initState.printState("Init State");

        // Goal color blue
        State subGoalState2 = so.creatSubGoalState(subGoal2);
        ArrayList<State> subStates2 = subGoalState2.getExpandedStates();
        Assert.equals(subStates2.size(), 4);
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.NoOp}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveN}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveS}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveE}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveW}), false);
        State solvedState2 = runAlgoTest(initState, subGoalState2, subGoal2, so, initHash, initStateCopy);

        ApplicableAction[][] plan = so.extractPlan(staticValKeeper);
        so.initState.printState("Solved Initial State");*/





    }

    State runAlgoTest(State initState, State subGoalState, ColorWisedGoal subGoal, SerialOrdering so, int initHash, State initStateCopy) {
        ZobristHash.init(subGoalState);
        Assert.equals(initState == subGoalState, false);
        Assert.equals(initHash == subGoalState.hashCode(), false);
        Assert.equals(State.goals().length, 2);
        Assert.equals(initState.getCells()[1][1] == subGoalState.getCells()[1][1], false);
        Assert.equals(initState.getCells()[2][1] == subGoalState.getCells()[2][1], false);

        Assert.equals(initStateCopy.equals(initState), true);
        cellsContentsCheck(subGoal, subGoalState, initState, State.goalsByCoords());

        initState.printState("Initial state");
        State.addGoals(subGoalState, subGoal.goals);
        subGoalState.printState("Before -> Sub-Goal of Color: " + subGoal.color);
        Frontier frontier1 = new FrontierBestFirst(new HeuristicAStar(subGoalState));
        ApplicableAction[][] subGoal1Plan = GraphSearch.search(subGoalState, frontier1);
        Assert.equals(subGoal1Plan != null);
        State solvedState = so.applyPlan(subGoalState, subGoal1Plan);
        solvedState.printState("After -> Sub-Goal of Color: " + subGoal.color);
        Assert.equals(solvedState.isGoalState());
        return solvedState;
    }

    void cellsContentsCheck(ColorWisedGoal colorWisedGoal, State subGoalState, State initState, HashMap<Coordinate, Goal> initGoals) {
        Cell[][] cells1 = initState.getCells();
        Cell[][] cells2 = subGoalState.getCells();
        Assert.equals(cells1.length == cells2.length, true);

        for (int row = 0; row < cells1.length; row++) {
            for (int col = 0; col < cells1[row].length; col++) {
                Cell cell1 = cells1[row][col];
                Cell cell2 = cells2[row][col];
                Assert.equals(cell1 == cell2, false);
                if ((cell1.isFree() || cell1.isWall()) && !cell1.isGoalCell() ) {
                    Assert.equals(cell1.equals(cell2), true);
                }

                if (cell1.isGoalCell()) {
                    Goal goal = initGoals.get(cell1.coords());
                    if (colorWisedGoal.containsGoal(goal)) {
                        Assert.equals(cell1.equals(cell2), true);
                    } else {
                        Assert.equals(cell1.equals(cell2), false);
                    }
                }


                Agent agent1 = cell1.getAgent();
                if (agent1 == null) Assert.equals(cell2.getAgent() == null, true);
                else {
                    Agent agent2 = cell2.getAgent();
                    if (colorWisedGoal.containsAgent(agent2)) {
                        Assert.equals(cell1.equals(cell2), true, cell1.coords() + "");
                        Assert.equals(cell1.equals(cell2), true);
                    }
                    else Assert.equals(cell1.equals(cell2), false);
                }

                Box box1 = cell1.getBox();
                if (box1 == null) Assert.equals(cell2.getBox(), null);
                else {
                    if (colorWisedGoal.containsBox(box1)) {
                        Assert.equals(cell1.equals(cell2), true);
                        Assert.equals(box1.equals(cell2.getBox()), true);
                    }
                    else Assert.equals(cell1.equals(cell2), false);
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

            Assert.equals(cell.getBox(), null);
            Assert.equals(cell.isFree(), false);
            Assert.equals(cell.isWall(), false);
            Assert.equals(cell.occupierType(), OccupierType.agent);
            agentSet.add(agent1);
        }

        for (ArrayList<Box> boxes: state.getAllBoxesByColor().values()) {
            for (Box box1: boxes) {
                Cell cell = cells[box1.row()][box1.col()];
                Box box2 = cell.getBox();
                if (box1 != box2) {
                    Assert.fail("Both boxes must have to be the same.");
                }
                Assert.equals(cell.getAgent(), null);
                Assert.equals(cell.isFree(), false);
                Assert.equals(cell.isWall(), false);
                Assert.equals(cell.occupierType(), OccupierType.box);
                boxSet.add(box1);

            }
        }


        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                Agent agent = cell.getAgent();
                if (agent != null) {
                    Assert.equals(agentSet.contains(agent), true);
                }
                Box box = cell.getBox();
                if (box != null) {
                    Assert.equals(boxSet.contains(box), true);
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
            Assert.equals(found, true);
            Assert.equals(contain(goals, g1), true);
            if (g1.type() == GoalType.agent) {
                Assert.equals(contain(agentGoals, g1), true);

            } else if (g1.type() == GoalType.box) {
                Assert.equals(contain(boxGoals, g1), true);

            } else {
                Assert.fail("Unknown goal type!");
            }
        }


        Assert.equals(goals.length == agentGoals.length + boxGoals.length);
        Assert.equals(goals.length == goalsByName.size());
        Assert.equals(goals.length == goalsByCoordinate.size());


        int numOfGoalsInCells = 0;
        Cell[][] cells = state.getCells();
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                if (cell.isGoalCell()) {
                    numOfGoalsInCells++;
                    Goal goal1 = goalsByCoordinate.get(cell.coords());
                    //Assert.equal(goal != null, true);
                    Assert.equals(goal1 != null);
                }
            }
        }

        Assert.equals(numOfGoalsInCells, goals.length);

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
