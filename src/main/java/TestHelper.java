import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeSet;

public class TestHelper {
    State s;

    public TestHelper(State s) {
        this.s = s;
    }

    static Cell[][] createCells(int rowSize, int colSize, ArrayList<Coordinate> walls) {
        Cell[][] cells = new Cell[rowSize][colSize];
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                cells[row][col] = new Cell(new Coordinate(row, col));
            }
        }

        // Add top and bottom borders
        for (int col = 0; col < colSize; col++) {
            walls.add(cells[0][col].coords()); // Top row
            walls.add(cells[rowSize - 1][ col].coords()); // Bottom row
        }

        // Add left and right borders (excluding corners already added)
        for (int row = 1; row < rowSize - 1; row++) {
            walls.add(cells[row][0].coords()); // Left column
            walls.add(cells[row][colSize - 1].coords()); // Right column
        }

        return cells;
    }

    private State createSimpleState() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(4, 6, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cells[2][3].coords(), 0, Color.Red));
        agents.add(new Agent(cells[1][4].coords(), 1, Color.Red));


        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cells[1][1].coords(), 'A', GoalType.box));

        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(new Box(cells[2][2].coords(), 'A', Color.Red));
        boxes.add(new Box(cells[2][4].coords(), 'B', Color.Red));

        return new State(cells, agents, boxes, walls, goals);
    }

    void stateHashMethodTest() {
        State s1 = createSimpleState();
        ZobristHash.init(s1);

        int hash1 = s1.hashCode();
        Agent agent = s1.getAgent(0);
        Cell agentOldCell = s1.getCells()[agent.row()][agent.col()];
        Assert.failIfFalse(s1.getCells()[2][3].getAgent(), agent);
        s1.updateAgentCell(s1.getAgent(0), s1.getCells()[1][3]);
        Assert.failIfFalse(hash1 != s1.hashCode(), true);

        // Move agent back
        s1.updateAgentCell(agent, agentOldCell);
        Assert.failIfFalse(hash1 == s1.hashCode(), true);

        hash1 = s1.hashCode();
        s1.updateAgentCell(s1.getAgent(0), s1.getCells()[1][3]);
        Box boxA = s1.getBoxes('A').get(0);
        s1.updateBoxCell(boxA, agentOldCell);
        Assert.failIfFalse(hash1 != s1.hashCode(), true);

        // Test HashSet behavior
        HashSet<State> stateSet = new HashSet<>();
        stateSet.add(s1);
        Assert.failIfFalse(true, stateSet.contains(s1));
        Box boxB = s1.getBoxes('B').get(0);
        s1.updateBoxCell(boxB, s1.getCells()[2][1]);
        Assert.failIfFalse(stateSet.contains(s1), false);

    }


    /*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +    C      +
    +    2      +
    +++++++++++++

     */
    void getExtendedStateTest() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        Agent agent0 = new Agent(cells[1][5].coords(), 0, Color.Red);
        Box box0 = new Box(cells[2][5].coords(), 'A', Color.Red);
        agentsToAdd.add(agent0);
        boxes.add(box0);

        //agents.add(new Agent(new Coordinate(2, 10), 2, Color.Blue));
        Agent agent2 = new Agent(cells[5][5].coords(), 2, Color.Brown);
        Box box2 = new Box(cells[4][5].coords(), 'C', Color.Brown);
        agentsToAdd.add(agent2);
        boxes.add(box2);

        agentsToAdd.add(new Agent(cells[2][6].coords(), 1, Color.Cyan));
        boxes.add(new Box(cells[3][6].coords(), 'B', Color.Cyan));

        ArrayList<Goal> goals = new ArrayList<>();

        State state = new State(cells, agentsToAdd, boxes, walls, goals);

        int numAgents = state.getAgents().length;
        @SuppressWarnings("unchecked")
        ArrayList<ApplicableAction>[] allAppActions = new ArrayList[numAgents];
        Agent[] agents = state.getAgents();

        for (int i = 0; i < numAgents; i++) {
            ArrayList<ApplicableAction> agentAppActions = new ArrayList<>();
            Agent agent = agents[i];
            for (Action action : Action.values()) {
                ApplicableAction appAction = state.isApplicable(agent, action);
                if (appAction != null) {
                    agentAppActions.add(appAction);
                }
            }
            allAppActions[i] = agentAppActions;
        }


        Assert.failIfFalse(allAppActions[0].size(), 7);
        agent0 = state.getAgent(0);
        Coordinate agent0DestPullWN = cells[agent0.row()][agent0.col() - 1].coords();

        ApplicableAction a = new ApplicableAction(Action.PullWN, agent0DestPullWN, box0.coords());
        Assert.failIfFalse(applicableActionContain(allAppActions, a), true);

        Assert.failIfFalse(allAppActions[1].size(), 8);
        Assert.failIfFalse(allAppActions[2].size(), 8);
        if (Main.DEBUG) state.printState("getExtendedStateTest");
        ArrayList<State> states = state.getExpandedStates();
        Assert.failIfFalse(states.size(), 388);

        //String filePath = "../resources/Conflict_Free_Joint_Actions_388_.csv";
        String filePath = Util.filePath();
        ArrayList<Action[]> actionListFromFile = Util.readJointActionsFromCSV(filePath);
        Assert.failIfFalse(actionListFromFile.size(), states.size());

        // TODO uncommented
        Assert.failIfFalse(areSameJointActions(states, actionListFromFile), true);


    }

    private boolean areSameJointActions(ArrayList<State> states, ArrayList<Action[]> actionListFromFile) {
        int counter = 0;
        for (Action[] jointAct1 : actionListFromFile) {
            for (State currState : states) {
                ApplicableAction[] jointAct2 = currState.jointAction;
                if (jointAct1[0] == jointAct2[0].action &&
                        jointAct1[1] == jointAct2[1].action &&
                        jointAct1[2] == jointAct2[2].action) {
                    counter++;
                }

            }
        }
        return counter == states.size();
    }


    private boolean applicableActionContain(
            ArrayList<ApplicableAction>[] allAppActions,
            ApplicableAction a) {
        for (int i = 0; i < allAppActions.length; i++) {
            for (ApplicableAction applicableAction : allAppActions[i]) {
                if (sameApplicableActions(applicableAction, a)) return true;
            }
        }
        return false;
    }


    private boolean sameApplicableActions(ApplicableAction appA1, ApplicableAction appA2) {
        if (appA1.destCoords != appA2.destCoords) {
            return false;
        }
        return appA1.action.type == appA2.action.type;
    }


        /*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +           +
    +           +
    +++++++++++++

     */

    void getExtendedStateTestHelper2() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        agentsToAdd.add(new Agent(cells[2][6].coords(), 1, Color.Cyan));
        boxes.add(new Box(cells[3][6].coords(), 'B', Color.Cyan));

        agentsToAdd.add(new Agent(cells[1][5].coords(), 0, Color.Red));
        boxes.add(new Box(cells[2][5].coords(), 'A', Color.Red));

        ArrayList<Goal> goals = new ArrayList<>();

        State state = new State(cells, agentsToAdd, boxes, walls, goals);

    }


    /*
7x13 it is similar to level AAA.
+++++++++++++
+    0      +
+    A1     +
+     B     +
+    C      +
+    2      +
+++++++++++++
 */
    void stateConstructorTest() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        Agent agent1 = new Agent(cells[2][6].coords(), 1, Color.Cyan);
        Box box1 = new Box(cells[3][6].coords(), 'B', Color.Cyan);
        agentsToAdd.add(agent1);
        boxes.add(box1);

        Agent agent2 = new Agent(cells[5][5].coords(), 2, Color.Brown);
        Box box2 = new Box(cells[4][5].coords(), 'C', Color.Brown);
        agentsToAdd.add(agent2);
        boxes.add(box2);

        Agent agent0 = new Agent(cells[1][5].coords(), 0, Color.Red);
        Box box0 = new Box(cells[2][5].coords(), 'A', Color.Red);
        agentsToAdd.add(agent0);
        boxes.add(box0);

        ArrayList<Goal> goals = new ArrayList<>();
        State state = new State(cells, agentsToAdd, boxes, walls, goals);
        PullEN_PushSE_PullES(state);
        PullEN_PullEN_PullES(state);
        PullEN_PushS_PushNW(state);
        PullEN_NoOp_PullES(state);

        //ArrayList<State> states = state.getExtendedStates();

    }

    void PullEN_PushSE_PullES(State state) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        Cell[][] cells = state.getCells();
        Agent agent0 = state.getAgent(0);
        Agent agent1 = state.getAgent(1);
        Agent agent2 = state.getAgent(2);
        Box box0 = state.getBoxes(Color.Red, 'A').get(0);
        Box box1 = state.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = state.getBoxes(Color.Brown, 'C').get(0);

        //agent 0: PullEN
        Coordinate destCoords = cells[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, destCoords, box0.coords());

        // agent 1: PushSE
        destCoords = cells[box1.row()][box1.col() + 1].coords();
        jointAction[1] = new ApplicableAction(Action.PushSE, destCoords, box1.coords());

        // agent 2: PullES
        destCoords = cells[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, destCoords, box2.coords());

        //state.printState("");
        State state2 = new State(state, jointAction);
        //state2.printState("");
        //Cell[][] newCells = state_PullEN_PushSE_PullES.getCells();

        //agent 0: PullEN
        Agent newAgent0 = state2.getAgent(0);
        Box newBox0 = state2.getBoxes(box0.color(), box0.name()).get(0);
        Assert.failIfFalse(newAgent0.coords(), cells[1][6].coords());
        Assert.failIfFalse(newBox0.coords(), cells[1][5].coords());

        // agent 1: PushSE
        Agent newAgent1 = state2.getAgent(1);
        Box newBox1 = state2.getBoxes(box1.color(), box1.name()).get(0);
        Assert.failIfFalse(newAgent1.coords(), cells[3][6].coords());
        Assert.failIfFalse(newBox1.coords(), cells[3][7].coords());

        // agent 2: PullES
        Agent newAgent2 = state2.getAgent(2);
        Box newBox2 = state2.getBoxes(box2.color(), box2.name()).get(0);
        Assert.failIfFalse(newAgent2.coords(), cells[5][6].coords());
        Assert.failIfFalse(newBox2.coords(), cells[5][5].coords());

    }

    void PullEN_PullEN_PullES(State state) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        Cell[][] cells = state.getCells();
        Agent agent0 = state.getAgent(0);
        Agent agent1 = state.getAgent(1);
        Agent agent2 = state.getAgent(2);
        Box box0 = state.getBoxes(Color.Red, 'A').get(0);
        Box box1 = state.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = state.getBoxes(Color.Brown, 'C').get(0);


        // agent 0 : PullEN  (dest = agent’s target square)
        Coordinate dest0 = cells[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());    // (1,6)

        // agent 1 : PullEN  (dest = agent’s target square)
        Coordinate dest1 = cells[agent1.row()][agent1.col() + 1].coords();
        jointAction[1] = new ApplicableAction(Action.PullEN, dest1, box1.coords());   // (2,7)

        // agent 2 : PullES  (dest = agent’s target square)
        Coordinate dest2 = cells[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, dest2, box2.coords());      // (5,6)

        State sPullPullPull = new State(state, jointAction);

        // ── asserts ────────────────────────────────────────────────
        Assert.failIfFalse(sPullPullPull.getAgent(0).coords(), cells[1][6].coords());
        Assert.failIfFalse(sPullPullPull.getBoxes(box0.color(), 'A').get(0).coords(), cells[1][5].coords());

        Assert.failIfFalse(sPullPullPull.getAgent(1).coords(), cells[2][7].coords());
        Assert.failIfFalse(sPullPullPull.getBoxes(box1.color(), 'B').get(0).coords(), cells[2][6].coords());

        Assert.failIfFalse(sPullPullPull.getAgent(2).coords(), cells[5][6].coords());
        Assert.failIfFalse(sPullPullPull.getBoxes(box2.color(), 'C').get(0).coords(), cells[5][5].coords());
    }


    void PullEN_PushS_PushNW(State state) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        Cell[][] cells = state.getCells();
        Agent agent0 = state.getAgent(0);
        Box box0 = state.getBoxes(Color.Red, 'A').get(0);
        Box box1 = state.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = state.getBoxes(Color.Brown, 'C').get(0);

        // agent0 : PullEN
        Coordinate dest0 = cells[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());  // (1,6)

        // agent1 : PushS   (dest = *box* target square)
        Coordinate dest1 = cells[box1.row() + 1][box1.col()].coords();
        jointAction[1] = new ApplicableAction(Action.PushS, dest1, box1.coords());   // (4,6)

        // agent2 : PushNW  (dest = *box* target square)
        Coordinate dest2 = cells[box2.row()][box2.col() - 1].coords();
        jointAction[2] = new ApplicableAction(Action.PushNW, dest2, box2.coords());         // (4,4)

        State sPullPushPush = new State(state, jointAction);

        Assert.failIfFalse(sPullPushPush.getAgent(0).coords(), cells[1][6].coords());
        Assert.failIfFalse(sPullPushPush.getBoxes(box0.color(), 'A').get(0).coords(), cells[1][5].coords());

        Assert.failIfFalse(sPullPushPush.getAgent(1).coords(), cells[3][6].coords());
        Assert.failIfFalse(sPullPushPush.getBoxes(box1.color(), 'B').get(0).coords(), cells[4][6].coords());

        Assert.failIfFalse(sPullPushPush.getAgent(2).coords(), cells[4][5].coords());
        Assert.failIfFalse(sPullPushPush.getBoxes(box2.color(), 'C').get(0).coords(), cells[4][4].coords());

    }


    void PullEN_NoOp_PullES(State state) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        Cell[][] cells = state.getCells();
        Agent agent0 = state.getAgent(0);
        Agent agent1 = state.getAgent(1);
        Agent agent2 = state.getAgent(2);
        Box box0 = state.getBoxes(Color.Red, 'A').get(0);
        Box box1 = state.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = state.getBoxes(Color.Brown, 'C').get(0);

        jointAction = new ApplicableAction[3];

        // agent 0 : PullEN
        Coordinate dest0 = cells[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());  // (1,6)

        // agent 1 : NoOp    (dest usually ignored, but pass current square)
        jointAction[1] = new ApplicableAction(Action.NoOp, agent1.coords(), agent1.coords());

        // agent 2 : PullES
        Coordinate dest2 = cells[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, dest2, box2.coords());      // (5,6)

        State sPullNoOpPull = new State(state, jointAction);

        Assert.failIfFalse(sPullNoOpPull.getAgent(0).coords(), cells[1][6].coords());
        Assert.failIfFalse(sPullNoOpPull.getBoxes(box0.color(),'A').get(0).coords(),        cells[1][5].coords());

        Assert.failIfFalse(sPullNoOpPull.getAgent(1).coords(), cells[2][6].coords()); // unchanged
        Assert.failIfFalse(sPullNoOpPull.getBoxes(box1.color(),'B').get(0).coords(),        cells[3][6].coords()); // unchanged

        Assert.failIfFalse(sPullNoOpPull.getAgent(2).coords(), cells[5][6].coords());
        Assert.failIfFalse(sPullNoOpPull.getBoxes(box2.color(), 'C').get(0).coords(),        cells[5][5].coords());
    }


    void simpleHeuristicValueTest() {
        // TODO uncomment it
/*        HashMap<Coordinate, Goal> dd1 = State.getGoalsByCoords();
        State s1 = Util.StateDeepCopy(this.s);
        HashMap<Coordinate, Goal> dd = State.getGoalsByCoords();

        Heuristic hAstar = new HeuristicAStar(s1);
        Frontier frontier = new FrontierBestFirst(hAstar);
        frontier.add(s1);

        int h1 = hAstar.f(s1);
        s1.printState("simpleHeuristicValueTest");
        Assert.equal(h1, 19);

        ArrayList<State> expanded1 = s1.getExpandedStates();
        // It 19 because g=1 and h=18
        Assert.equal(hAstar.f(expanded1.get(0)), 19);
        Assert.equal(hAstar.f(expanded1.get(1)), 19);*/

    }
}
