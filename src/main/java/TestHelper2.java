/*
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.TreeSet;

public class TestHelper2 {

    StateToReplace s;

    public TestHelper2(StateToReplace s) {
        this.s = s;
    }

    void dd() {

        ArrayList<StateToReplace> s1 = s.getExpandedStates();

        for (StateToReplace st : s1) {
            Action act0 = st.jointAction[0].action;
            Action act1 = st.jointAction[1].action;
            Action act2 = st.jointAction[2].action;
            if (act0 == Action.PushE && act1 == Action.MoveN && act2 == Action.PushSE) {
                ArrayList<StateToReplace> s2 = st.getExpandedStates();
            }
        }


        // Actions Push(E,E), Move(N), Push(S,E)
*/
/*        ApplicableAction[] jointAction = new ApplicableAction[3];
        jointAction[0] = new ApplicableAction(Action.PushE, destCoords);
        jointAction[0] = new *//*

    }


    void serialOrderingTestOnLevelACG() {
        // TODO
        if (!Main.levelName.equals("ACG")) return;
        StateToReplace initStateToReplace2 = Util.stateDeepCopy(s);
        StateToReplace initStateToReplace = s;
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        int initHash = initStateToReplace.hashCode();

        SerialOrdering so = new SerialOrdering(initStateToReplace);
        so.initColorWisedGoal();

        ArrayList<ColorWisedGoal> colorWisedGoals = so.colorWisedGoals;
        Assert.equals(colorWisedGoals.size() == 2);
        ColorWisedGoal goalBlue = so.getSubGoal(Color.Blue);
        Assert.equals(goalBlue.boxes.size() == 0);
        Assert.equals(goalBlue.goals.size() == 2);
        Assert.equals(goalBlue.agents.size() == 2);
        for (int i = 0; i < initStateToReplace.agents().length; i++) {
            for (Agent a:goalBlue.agents) {
                Assert.equals(initStateToReplace.agents()[i] != a);
            }
        }

        Assert.equals(goalBlue.containsAgent(initStateToReplace.agent(0)));
        Assert.equals(goalBlue.containsAgent(initStateToReplace.agent(2)));

        // Goal Red
        ColorWisedGoal goalRed = so.getSubGoal(Color.Red);
        Assert.equals(goalRed.boxes.size() == 0);
        Assert.equals(goalRed.goals.size() == 2);
        Assert.equals(goalRed.agents.size() == 2);

        for (int i = 0; i < initStateToReplace.agents().length; i++) {
            for (Agent a:goalRed.agents) {
                Assert.equals(initStateToReplace.agents()[i] != a);
            }
        }

        Assert.equals(goalRed.containsAgent(initStateToReplace.agent(3)));
        Assert.equals(goalRed.containsAgent(initStateToReplace.agent(1)));


        StateToReplace.currentWorld = Util.stateDeepCopy(initStateToReplace);

        // State Blue
        StateToReplace stateToReplaceBlue = so.creatSubGoalState(goalBlue);
        Assert.equals(stateToReplaceBlue != initStateToReplace);
        Assert.equals(!stateToReplaceBlue.equals(initStateToReplace));
        Assert.equals(stateToReplaceBlue.agents().length == 2);
        Assert.equals(stateToReplaceBlue.agents()[0].number() == 0);
        Assert.equals(stateToReplaceBlue.agents()[1].number() == 2);
        StateToReplace.addGoals(stateToReplaceBlue, goalBlue.goals);
        StateToReplace.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(stateToReplaceBlue.agents(), stateToReplaceBlue.boxes());
        ArrayList<StateToReplace> statesBlue = stateToReplaceBlue.getExpandedStates();
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveN, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveN, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveS, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveS, Action.MoveW}));
        Assert.equals(Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveE}));
        Assert.equals(Util.isStatesContainMove(statesBlue, new Action[]{Action.MoveW, Action.MoveS}));
        StateToReplace.currentWorld.addAgentsAndBoxesInCurrentWorldState(stateToReplaceBlue.agents(), stateToReplaceBlue.boxes());



        // State Red
        StateToReplace stateToReplaceRed = so.creatSubGoalState(goalRed);
        Assert.equals(stateToReplaceRed.agents()[0].number() == 1);
        Assert.equals(stateToReplaceRed.agents()[1].number() == 3);
        StateToReplace.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(stateToReplaceRed.agents(), stateToReplaceRed.boxes());
        ArrayList<StateToReplace> statesRed = stateToReplaceRed.getExpandedStates();
        Assert.equals(Util.isStatesContainMove(statesRed, new Action[]{Action.MoveN, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveN, Action.MoveW}));
        Assert.equals(Util.isStatesContainMove(statesRed, new Action[]{Action.MoveS, Action.MoveS}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveS, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveW}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveE}));
        Assert.equals(!Util.isStatesContainMove(statesRed, new Action[]{Action.MoveW, Action.MoveS}));
        StateToReplace.currentWorld.addAgentsAndBoxesInCurrentWorldState(stateToReplaceRed.agents(), stateToReplaceRed.boxes());



    }


    void serialOrderingTest() {
        // TODO
        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = TestHelper.createCells(6, 6, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cellToReplaces[2][1].coords(), 0, Color.Red));
        agents.add(new Agent(cellToReplaces[2][2].coords(), 1, Color.Blue));
        agents.add(new Agent(cellToReplaces[1][2].coords(), 2, Color.Cyan));

        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cellToReplaces[1][1].coords(), '0', GoalType.agent));
        goals.add(new Goal(cellToReplaces[3][2].coords(), '1', GoalType.agent));

        ArrayList<Box> boxes = new ArrayList<>();
        StateToReplace initStateToReplace = new StateToReplace(cellToReplaces, agents, boxes, walls, goals);
        StaticValKeeper staticValKeeper = new StaticValKeeper();
        ZobristHash.initialised = false;
        ZobristHash.init(initStateToReplace);
        int initHash = initStateToReplace.hashCode();
        StateToReplace initStateToReplaceCopy = Util.stateDeepCopy(initStateToReplace);
        Assert.equals(initStateToReplaceCopy == initStateToReplace, false);
        Assert.equals(initStateToReplaceCopy.equals(initStateToReplace), true);
        Assert.equals(initHash, initStateToReplaceCopy.hashCode());


        SerialOrdering so = new SerialOrdering(initStateToReplace);
        so.initColorWisedGoal();

        //State.updateCurrentWorld(Util.stateDeepCopy(initState));

        Assert.equals(so.colorWisedGoals.size(), 3);

        ColorWisedGoal subGoal1 = so.getSubGoal(Color.Red);
        Assert.equals(subGoal1.agents.size(), 1);
        Assert.equals(subGoal1.goals.size(), 1);
        Assert.equals(subGoal1.boxes.size(), 0);
        Assert.equals(subGoal1.agents.getFirst().number(), 0);
        Assert.equals(subGoal1.agents.getFirst() == initStateToReplace.agent(0), false);
        // TODO also test with boxes if they are deep copied
        Assert.equals(subGoal1.agents.getFirst().equals(initStateToReplace.agent(0)), true);

        ColorWisedGoal subGoal2 = so.getSubGoal(Color.Blue);
        Assert.equals(subGoal2.agents.size(), 1);
        Assert.equals(subGoal2.goals.size(), 1);
        Assert.equals(subGoal2.boxes.size(), 0);
        Assert.equals(subGoal2.agents.getFirst().number(), 1);
        Assert.equals(subGoal2.agents.getFirst() == initStateToReplace.agent(1), false);
        Assert.equals(subGoal2.agents.getFirst().equals(initStateToReplace.agent(1)), true);


        // Goal color red
        StateToReplace.currentWorld = Util.stateDeepCopy(initStateToReplace);;
        StateToReplace subGoalStateToReplace1 = so.creatSubGoalState(subGoal1);
        StateToReplace.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(subGoalStateToReplace1.agents(), subGoalStateToReplace1.boxes());
        subGoalStateToReplace1.printState("TestHelper 2");
        ArrayList<StateToReplace> subStates1 = subGoalStateToReplace1.getExpandedStates();
        Assert.equals(subStates1.size(), 3);
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.NoOp}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveN}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveS}));
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveE}), false);
        Assert.equals(Util.isStatesContainMove(subStates1, new Action[]{Action.MoveW}), false);
        StateToReplace solvedStateToReplace1 = runAlgoTest(initStateToReplace, subGoalStateToReplace1, subGoal1, so, initHash, initStateToReplaceCopy);
        StateToReplace.currentWorld.addAgentsAndBoxesInCurrentWorldState(solvedStateToReplace1.agents(), solvedStateToReplace1.boxes());
        StateToReplace.addStaticValues(staticValKeeper, initStateToReplace);
        initStateToReplace.printState("Init State");

        // Goal color blue
        StateToReplace subGoalStateToReplace2 = so.creatSubGoalState(subGoal2);
        StateToReplace.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(subGoalStateToReplace2.agents(), subGoalStateToReplace2.boxes());
        ArrayList<StateToReplace> subStates2 = subGoalStateToReplace2.getExpandedStates();
        Assert.equals(subStates2.size(), 4);
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.NoOp}));
        Assert.equals(!Util.isStatesContainMove(subStates2, new Action[]{Action.MoveN}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveS}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveE}));
        Assert.equals(Util.isStatesContainMove(subStates2, new Action[]{Action.MoveW}));
        StateToReplace solvedStateToReplace2 = runAlgoTest(initStateToReplace, subGoalStateToReplace2, subGoal2, so, initHash, initStateToReplaceCopy);

        ApplicableAction[][] plan = so.extractPlan(staticValKeeper);
        so.initStateToReplace.printState("Solved Initial State");




    }

    StateToReplace runAlgoTest(StateToReplace initStateToReplace, StateToReplace subGoalStateToReplace, ColorWisedGoal subGoal, SerialOrdering so, int initHash, StateToReplace initStateToReplaceCopy) {
        ZobristHash.init(subGoalStateToReplace);
        Assert.equals(initStateToReplace == subGoalStateToReplace, false);
        Assert.equals(initHash == subGoalStateToReplace.hashCode(), false);
        Assert.equals(StateToReplace.goals().length, 2);
        Assert.equals(initStateToReplace.cellToReplaces()[1][1] == subGoalStateToReplace.cellToReplaces()[1][1], false);
        Assert.equals(initStateToReplace.cellToReplaces()[2][1] == subGoalStateToReplace.cellToReplaces()[2][1], false);

        Assert.equals(initStateToReplaceCopy.equals(initStateToReplace), true);
        cellsContentsCheck(subGoal, subGoalStateToReplace, initStateToReplace, StateToReplace.goalsByCoords());

        initStateToReplace.printState("Initial state");
        StateToReplace.addGoals(subGoalStateToReplace, subGoal.goals);
        subGoalStateToReplace.printState("Before -> Sub-Goal of Color: " + subGoal.color);
        Frontier frontier1 = new FrontierBestFirst(new HeuristicAStar(subGoalStateToReplace));
        ApplicableAction[][] subGoal1Plan = GraphSearch.search(subGoalStateToReplace, frontier1);
        Assert.equals(subGoal1Plan != null);
        StateToReplace solvedStateToReplace = so.applyPlan(subGoalStateToReplace, subGoal1Plan);
        solvedStateToReplace.printState("After -> Sub-Goal of Color: " + subGoal.color);
        Assert.equals(solvedStateToReplace.isGoalState());
        return solvedStateToReplace;
    }

    void cellsContentsCheck(ColorWisedGoal colorWisedGoal, StateToReplace subGoalStateToReplace, StateToReplace initStateToReplace, HashMap<Coordinate, Goal> initGoals) {
        CellToReplace[][] cells1 = initStateToReplace.cellToReplaces();
        CellToReplace[][] cells2 = subGoalStateToReplace.cellToReplaces();
        Assert.equals(cells1.length == cells2.length, true);

        for (int row = 0; row < cells1.length; row++) {
            for (int col = 0; col < cells1[row].length; col++) {
                CellToReplace cellToReplace1 = cells1[row][col];
                CellToReplace cellToReplace2 = cells2[row][col];
                Assert.equals(cellToReplace1 == cellToReplace2, false);
                if ((cellToReplace1.isFree() || cellToReplace1.isWall()) && !cellToReplace1.isGoalCell() ) {
                    Assert.equals(cellToReplace1.equals(cellToReplace2), true);
                }

                if (cellToReplace1.isGoalCell()) {
                    Goal goal = initGoals.get(cellToReplace1.coords());
                    if (colorWisedGoal.containsGoal(goal)) {
                        Assert.equals(cellToReplace1.equals(cellToReplace2), true);
                    } else {
                        Assert.equals(cellToReplace1.equals(cellToReplace2), false);
                    }
                }


                Agent agent1 = cellToReplace1.getAgent();
                if (agent1 == null) Assert.equals(cellToReplace2.getAgent() == null, true);
                else {
                    Agent agent2 = cellToReplace2.getAgent();
                    if (colorWisedGoal.containsAgent(agent2)) {
                        Assert.equals(cellToReplace1.equals(cellToReplace2), true, cellToReplace1.coords() + "");
                        Assert.equals(cellToReplace1.equals(cellToReplace2), true);
                    }
                    else Assert.equals(cellToReplace1.equals(cellToReplace2), false);
                }

                Box box1 = cellToReplace1.getBox();
                if (box1 == null) Assert.equals(cellToReplace2.getBox(), null);
                else {
                    if (colorWisedGoal.containsBox(box1)) {
                        Assert.equals(cellToReplace1.equals(cellToReplace2), true);
                        Assert.equals(box1.equals(cellToReplace2.getBox()), true);
                    }
                    else Assert.equals(cellToReplace1.equals(cellToReplace2), false);
                }
            }
        }
    }



    static void checkDataSync(StateToReplace stateToReplace) {
        HashSet<Agent> agentSet = new HashSet<>();
        HashSet<Box> boxSet = new HashSet<>();


        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent[] agents = stateToReplace.agents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent1 = agents[i];
            if (agent1 == null) {
                Assert.fail("Agent is null");
                stateToReplace.printState("Data sync check.");
            }
            CellToReplace cellToReplace = cellToReplaces[agent1.row()][agent1.col()];
            Agent agent2 = cellToReplace.getAgent();
            if (agent1 != agent2) {
                Assert.fail("Both agents must be the same.");
            }

            Assert.equals(cellToReplace.getBox(), null);
            Assert.equals(cellToReplace.isFree(), false);
            Assert.equals(cellToReplace.isWall(), false);
            Assert.equals(cellToReplace.occupierType(), OccupierType.agent);
            agentSet.add(agent1);
        }

        for (Box box1: stateToReplace.boxes()) {
            CellToReplace cellToReplace = cellToReplaces[box1.row()][box1.col()];
            Box box2 = cellToReplace.getBox();
            if (box1 != box2) {
                Assert.fail("Both boxes must have to be the same.");
            }
            Assert.equals(cellToReplace.getAgent(), null);
            Assert.equals(cellToReplace.isFree(), false);
            Assert.equals(cellToReplace.isWall(), false);
            Assert.equals(cellToReplace.occupierType(), OccupierType.box);
            boxSet.add(box1);

        }


        for (int row = 0; row < cellToReplaces.length; row++) {
            for (int col = 0; col < cellToReplaces[row].length; col++) {
                CellToReplace cellToReplace = cellToReplaces[row][col];
                Agent agent = cellToReplace.getAgent();
                if (agent != null) {
                    Assert.equals(agentSet.contains(agent), true);
                }
                Box box = cellToReplace.getBox();
                if (box != null) {
                    Assert.equals(boxSet.contains(box), true);
                }
            }
        }
    }



    static void addGoalsMethodTest(StateToReplace stateToReplace) {
        Goal[] goals = StateToReplace.goals();
        Goal[] agentGoals = StateToReplace.agentGoals();
        Goal[] boxGoals = StateToReplace.boxGoals();
        HashMap<Coordinate, Goal> goalsByCoordinate = StateToReplace.goalsByCoords();
        HashMap<Character, ArrayList<Goal>> goalsByName = StateToReplace.goalsByName();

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
        //Assert.equals(goals.length == goalsByName.size());
        Assert.equals(goals.length == goalsByCoordinate.size());


        int numOfGoalsInCells = 0;
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        for (int row = 0; row < cellToReplaces.length; row++) {
            for (int col = 0; col < cellToReplaces[row].length; col++) {
                CellToReplace cellToReplace = cellToReplaces[row][col];
                if (cellToReplace.isGoalCell()) {
                    numOfGoalsInCells++;
                    Goal goal1 = goalsByCoordinate.get(cellToReplace.coords());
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
*/
