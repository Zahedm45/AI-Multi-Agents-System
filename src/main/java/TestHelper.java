/*
import java.util.ArrayList;
import java.util.HashSet;
import java.util.TreeSet;

public class TestHelper {
    StateToReplace s;

    public TestHelper(StateToReplace s) {
        this.s = s;
    }

    static CellToReplace[][] createCells(int rowSize, int colSize, ArrayList<Coordinate> walls) {
        CellToReplace[][] cellToReplaces = new CellToReplace[rowSize][colSize];
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                cellToReplaces[row][col] = new CellToReplace(new Coordinate(row, col));
            }
        }

        // Add top and bottom borders
        for (int col = 0; col < colSize; col++) {
            walls.add(cellToReplaces[0][col].coords()); // Top row
            walls.add(cellToReplaces[rowSize - 1][ col].coords()); // Bottom row
        }

        // Add left and right borders (excluding corners already added)
        for (int row = 1; row < rowSize - 1; row++) {
            walls.add(cellToReplaces[row][0].coords()); // Left column
            walls.add(cellToReplaces[row][colSize - 1].coords()); // Right column
        }

        return cellToReplaces;
    }

    private StateToReplace createSimpleState() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = createCells(4, 6, walls);

        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cellToReplaces[2][3].coords(), 0, Color.Red));
        agents.add(new Agent(cellToReplaces[1][4].coords(), 1, Color.Red));


        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cellToReplaces[1][1].coords(), 'A', GoalType.box));

        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(new Box(cellToReplaces[2][2].coords(), 'A', Color.Red));
        boxes.add(new Box(cellToReplaces[2][4].coords(), 'B', Color.Red));

        return new StateToReplace(cellToReplaces, agents, boxes, walls, goals);
    }

    void stateHashMethodTest() {
        StateToReplace s1 = createSimpleState();
        ZobristHash.initialised = false;
        ZobristHash.init(s1);

        int hash1 = s1.hashCode();
        Agent agent = s1.agent(0);
        CellToReplace agentOldCellToReplace = s1.cellToReplaces()[agent.row()][agent.col()];
        Assert.equals(s1.cellToReplaces()[2][3].getAgent(), agent);
        s1.updateAgentCell(s1.agent(0), s1.cellToReplaces()[1][3]);
        Assert.equals(hash1 != s1.hashCode(), true);

        // Move agent back
        s1.updateAgentCell(agent, agentOldCellToReplace);
        Assert.equals(hash1 == s1.hashCode(), true);

        hash1 = s1.hashCode();
        s1.updateAgentCell(s1.agent(0), s1.cellToReplaces()[1][3]);
        Box boxA = s1.getBoxes('A').get(0);
        s1.updateBoxCell(boxA, agentOldCellToReplace);
        Assert.equals(hash1 != s1.hashCode(), true);

        // Test HashSet behavior
        HashSet<StateToReplace> stateToReplaceSet = new HashSet<>();
        stateToReplaceSet.add(s1);
        Assert.equals(true, stateToReplaceSet.contains(s1));
        Box boxB = s1.getBoxes('B').get(0);
        s1.updateBoxCell(boxB, s1.cellToReplaces()[2][1]);
        Assert.equals(stateToReplaceSet.contains(s1), false);

    }


    */
/*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +    C      +
    +    2      +
    +++++++++++++

     *//*

    void getExtendedStateTest() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        Agent agent0 = new Agent(cellToReplaces[1][5].coords(), 0, Color.Red);
        Box box0 = new Box(cellToReplaces[2][5].coords(), 'A', Color.Red);
        agentsToAdd.add(agent0);
        boxes.add(box0);

        //agents.add(new Agent(new Coordinate(2, 10), 2, Color.Blue));
        Agent agent2 = new Agent(cellToReplaces[5][5].coords(), 2, Color.Brown);
        Box box2 = new Box(cellToReplaces[4][5].coords(), 'C', Color.Brown);
        agentsToAdd.add(agent2);
        boxes.add(box2);

        agentsToAdd.add(new Agent(cellToReplaces[2][6].coords(), 1, Color.Cyan));
        boxes.add(new Box(cellToReplaces[3][6].coords(), 'B', Color.Cyan));

        ArrayList<Goal> goals = new ArrayList<>();

        StateToReplace stateToReplace = new StateToReplace(cellToReplaces, agentsToAdd, boxes, walls, goals);

        int numAgents = stateToReplace.agents().length;
        @SuppressWarnings("unchecked")
        ArrayList<ApplicableAction>[] allAppActions = new ArrayList[numAgents];
        Agent[] agents = stateToReplace.agents();

        for (int i = 0; i < numAgents; i++) {
            ArrayList<ApplicableAction> agentAppActions = new ArrayList<>();
            Agent agent = agents[i];
            for (Action action : Action.values()) {
                ApplicableAction appAction = stateToReplace.isApplicable(agent, action);
                if (appAction != null) {
                    agentAppActions.add(appAction);
                }
            }
            allAppActions[i] = agentAppActions;
        }


        Assert.equals(allAppActions[0].size(), 7);
        agent0 = stateToReplace.agent(0);
        Coordinate agent0DestPullWN = cellToReplaces[agent0.row()][agent0.col() - 1].coords();

        ApplicableAction a = new ApplicableAction(Action.PullWN, agent0DestPullWN, box0.coords());
        Assert.equals(applicableActionContain(allAppActions, a), true);

        Assert.equals(allAppActions[1].size(), 8);
        Assert.equals(allAppActions[2].size(), 8);
        if (Main.DEBUG) stateToReplace.printState("getExtendedStateTest");
        ArrayList<StateToReplace> stateToReplaces = stateToReplace.getExpandedStates();
        Assert.equals(stateToReplaces.size(), 388);

        //String filePath = "../resources/Conflict_Free_Joint_Actions_388_.csv";
        String filePath = Util.filePath();
        ArrayList<Action[]> actionListFromFile = Util.readJointActionsFromCSV(filePath);
        Assert.equals(actionListFromFile.size(), stateToReplaces.size());

        // TODO uncommented
        Assert.equals(areSameJointActions(stateToReplaces, actionListFromFile), true);


    }

    private boolean areSameJointActions(ArrayList<StateToReplace> stateToReplaces, ArrayList<Action[]> actionListFromFile) {
        int counter = 0;
        for (Action[] jointAct1 : actionListFromFile) {
            for (StateToReplace currStateToReplace : stateToReplaces) {
                ApplicableAction[] jointAct2 = currStateToReplace.jointAction;
                if (jointAct1[0] == jointAct2[0].action &&
                        jointAct1[1] == jointAct2[1].action &&
                        jointAct1[2] == jointAct2[2].action) {
                    counter++;
                }

            }
        }
        return counter == stateToReplaces.size();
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


        */
/*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +           +
    +           +
    +++++++++++++

     *//*


    void getExtendedStateTestHelper2() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        agentsToAdd.add(new Agent(cellToReplaces[2][6].coords(), 1, Color.Cyan));
        boxes.add(new Box(cellToReplaces[3][6].coords(), 'B', Color.Cyan));

        agentsToAdd.add(new Agent(cellToReplaces[1][5].coords(), 0, Color.Red));
        boxes.add(new Box(cellToReplaces[2][5].coords(), 'A', Color.Red));

        ArrayList<Goal> goals = new ArrayList<>();

        StateToReplace stateToReplace = new StateToReplace(cellToReplaces, agentsToAdd, boxes, walls, goals);

    }


    */
/*
7x13 it is similar to level AAA.
+++++++++++++
+    0      +
+    A1     +
+     B     +
+    C      +
+    2      +
+++++++++++++
 *//*

    void stateConstructorTest() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = createCells(7, 13, walls);
        TreeSet<Agent> agentsToAdd = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>();

        Agent agent1 = new Agent(cellToReplaces[2][6].coords(), 1, Color.Cyan);
        Box box1 = new Box(cellToReplaces[3][6].coords(), 'B', Color.Cyan);
        agentsToAdd.add(agent1);
        boxes.add(box1);

        Agent agent2 = new Agent(cellToReplaces[5][5].coords(), 2, Color.Brown);
        Box box2 = new Box(cellToReplaces[4][5].coords(), 'C', Color.Brown);
        agentsToAdd.add(agent2);
        boxes.add(box2);

        Agent agent0 = new Agent(cellToReplaces[1][5].coords(), 0, Color.Red);
        Box box0 = new Box(cellToReplaces[2][5].coords(), 'A', Color.Red);
        agentsToAdd.add(agent0);
        boxes.add(box0);

        ArrayList<Goal> goals = new ArrayList<>();
        StateToReplace stateToReplace = new StateToReplace(cellToReplaces, agentsToAdd, boxes, walls, goals);
        PullEN_PushSE_PullES(stateToReplace);
        PullEN_PullEN_PullES(stateToReplace);
        PullEN_PushS_PushNW(stateToReplace);
        PullEN_NoOp_PullES(stateToReplace);

        //ArrayList<State> states = state.getExtendedStates();

    }

    void PullEN_PushSE_PullES(StateToReplace stateToReplace) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent agent0 = stateToReplace.agent(0);
        Agent agent1 = stateToReplace.agent(1);
        Agent agent2 = stateToReplace.agent(2);
        Box box0 = stateToReplace.getBoxes(Color.Red, 'A').get(0);
        Box box1 = stateToReplace.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = stateToReplace.getBoxes(Color.Brown, 'C').get(0);

        //agent 0: PullEN
        Coordinate destCoords = cellToReplaces[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, destCoords, box0.coords());

        // agent 1: PushSE
        destCoords = cellToReplaces[box1.row()][box1.col() + 1].coords();
        jointAction[1] = new ApplicableAction(Action.PushSE, destCoords, box1.coords());

        // agent 2: PullES
        destCoords = cellToReplaces[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, destCoords, box2.coords());

        //state.printState("");
        StateToReplace stateToReplace2 = new StateToReplace(stateToReplace, jointAction);
        //state2.printState("");
        //Cell[][] newCells = state_PullEN_PushSE_PullES.getCells();

        //agent 0: PullEN
        Agent newAgent0 = stateToReplace2.agent(0);
        Box newBox0 = stateToReplace2.getBoxes(box0.color(), box0.name()).get(0);
        Assert.equals(newAgent0.coords(), cellToReplaces[1][6].coords());
        Assert.equals(newBox0.coords(), cellToReplaces[1][5].coords());

        // agent 1: PushSE
        Agent newAgent1 = stateToReplace2.agent(1);
        Box newBox1 = stateToReplace2.getBoxes(box1.color(), box1.name()).get(0);
        Assert.equals(newAgent1.coords(), cellToReplaces[3][6].coords());
        Assert.equals(newBox1.coords(), cellToReplaces[3][7].coords());

        // agent 2: PullES
        Agent newAgent2 = stateToReplace2.agent(2);
        Box newBox2 = stateToReplace2.getBoxes(box2.color(), box2.name()).get(0);
        Assert.equals(newAgent2.coords(), cellToReplaces[5][6].coords());
        Assert.equals(newBox2.coords(), cellToReplaces[5][5].coords());

    }

    void PullEN_PullEN_PullES(StateToReplace stateToReplace) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent agent0 = stateToReplace.agent(0);
        Agent agent1 = stateToReplace.agent(1);
        Agent agent2 = stateToReplace.agent(2);
        Box box0 = stateToReplace.getBoxes(Color.Red, 'A').get(0);
        Box box1 = stateToReplace.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = stateToReplace.getBoxes(Color.Brown, 'C').get(0);


        // agent 0 : PullEN  (dest = agent’s target square)
        Coordinate dest0 = cellToReplaces[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());    // (1,6)

        // agent 1 : PullEN  (dest = agent’s target square)
        Coordinate dest1 = cellToReplaces[agent1.row()][agent1.col() + 1].coords();
        jointAction[1] = new ApplicableAction(Action.PullEN, dest1, box1.coords());   // (2,7)

        // agent 2 : PullES  (dest = agent’s target square)
        Coordinate dest2 = cellToReplaces[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, dest2, box2.coords());      // (5,6)

        StateToReplace sPullPullPull = new StateToReplace(stateToReplace, jointAction);

        // ── asserts ────────────────────────────────────────────────
        Assert.equals(sPullPullPull.agent(0).coords(), cellToReplaces[1][6].coords());
        Assert.equals(sPullPullPull.getBoxes(box0.color(), 'A').get(0).coords(), cellToReplaces[1][5].coords());

        Assert.equals(sPullPullPull.agent(1).coords(), cellToReplaces[2][7].coords());
        Assert.equals(sPullPullPull.getBoxes(box1.color(), 'B').get(0).coords(), cellToReplaces[2][6].coords());

        Assert.equals(sPullPullPull.agent(2).coords(), cellToReplaces[5][6].coords());
        Assert.equals(sPullPullPull.getBoxes(box2.color(), 'C').get(0).coords(), cellToReplaces[5][5].coords());
    }


    void PullEN_PushS_PushNW(StateToReplace stateToReplace) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent agent0 = stateToReplace.agent(0);
        Box box0 = stateToReplace.getBoxes(Color.Red, 'A').get(0);
        Box box1 = stateToReplace.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = stateToReplace.getBoxes(Color.Brown, 'C').get(0);

        // agent0 : PullEN
        Coordinate dest0 = cellToReplaces[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());  // (1,6)

        // agent1 : PushS   (dest = *box* target square)
        Coordinate dest1 = cellToReplaces[box1.row() + 1][box1.col()].coords();
        jointAction[1] = new ApplicableAction(Action.PushS, dest1, box1.coords());   // (4,6)

        // agent2 : PushNW  (dest = *box* target square)
        Coordinate dest2 = cellToReplaces[box2.row()][box2.col() - 1].coords();
        jointAction[2] = new ApplicableAction(Action.PushNW, dest2, box2.coords());         // (4,4)

        StateToReplace sPullPushPush = new StateToReplace(stateToReplace, jointAction);

        Assert.equals(sPullPushPush.agent(0).coords(), cellToReplaces[1][6].coords());
        Assert.equals(sPullPushPush.getBoxes(box0.color(), 'A').get(0).coords(), cellToReplaces[1][5].coords());

        Assert.equals(sPullPushPush.agent(1).coords(), cellToReplaces[3][6].coords());
        Assert.equals(sPullPushPush.getBoxes(box1.color(), 'B').get(0).coords(), cellToReplaces[4][6].coords());

        Assert.equals(sPullPushPush.agent(2).coords(), cellToReplaces[4][5].coords());
        Assert.equals(sPullPushPush.getBoxes(box2.color(), 'C').get(0).coords(), cellToReplaces[4][4].coords());

    }


    void PullEN_NoOp_PullES(StateToReplace stateToReplace) {
        ApplicableAction[] jointAction = new ApplicableAction[3];
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent agent0 = stateToReplace.agent(0);
        Agent agent1 = stateToReplace.agent(1);
        Agent agent2 = stateToReplace.agent(2);
        Box box0 = stateToReplace.getBoxes(Color.Red, 'A').get(0);
        Box box1 = stateToReplace.getBoxes(Color.Cyan, 'B').get(0);
        Box box2 = stateToReplace.getBoxes(Color.Brown, 'C').get(0);

        jointAction = new ApplicableAction[3];

        // agent 0 : PullEN
        Coordinate dest0 = cellToReplaces[agent0.row()][agent0.col() + 1].coords();
        jointAction[0] = new ApplicableAction(Action.PullEN, dest0, box0.coords());  // (1,6)

        // agent 1 : NoOp    (dest usually ignored, but pass current square)
        jointAction[1] = new ApplicableAction(Action.NoOp, agent1.coords(), agent1.coords());

        // agent 2 : PullES
        Coordinate dest2 = cellToReplaces[agent2.row()][agent2.col() + 1].coords();
        jointAction[2] = new ApplicableAction(Action.PullES, dest2, box2.coords());      // (5,6)

        StateToReplace sPullNoOpPull = new StateToReplace(stateToReplace, jointAction);

        Assert.equals(sPullNoOpPull.agent(0).coords(), cellToReplaces[1][6].coords());
        Assert.equals(sPullNoOpPull.getBoxes(box0.color(),'A').get(0).coords(),        cellToReplaces[1][5].coords());

        Assert.equals(sPullNoOpPull.agent(1).coords(), cellToReplaces[2][6].coords()); // unchanged
        Assert.equals(sPullNoOpPull.getBoxes(box1.color(),'B').get(0).coords(),        cellToReplaces[3][6].coords()); // unchanged

        Assert.equals(sPullNoOpPull.agent(2).coords(), cellToReplaces[5][6].coords());
        Assert.equals(sPullNoOpPull.getBoxes(box2.color(), 'C').get(0).coords(),        cellToReplaces[5][5].coords());
    }


    void simpleHeuristicValueTest() {
        // TODO uncomment it
*/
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
        Assert.equal(hAstar.f(expanded1.get(1)), 19);*//*


    }
}
*/
