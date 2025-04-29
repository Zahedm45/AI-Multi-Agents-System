/*
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import java.util.ArrayList;
import java.util.TreeSet;

public class Test {
*/
/*
SAD1
7x19
blue: 0, A
+++++++++++++++++++
+0                +
+              ++++
+                 +
+              ++A+
+               +g+
+++++++++++++++++++
*//*


    int numTests = 0;
    int numPassedTests = 0;
    State s;
    TestHelper testHelper;
    TestHelper2 testHelper2;

    public Test(State s) {
        this.s = s;
        this.testHelper = new TestHelper(this.s);
        this.testHelper2 = new TestHelper2();

//        State.currentWorld = Util.createDummyState(s.cellToReplaces().length, s.cellToReplaces()[0].length);
    }

    public void run() {


        // Tests based on actual levels.
        initStateTest();  // SAD1
*/
/*
        initStateTest2();  // AAA
        testShortestPathCalculation(Main.distances2);    // SAD
        isApplicableMethodTest();                       // SAD1
        isApplicableMethodTest2();                      // AAA2
        simpleHeuristicValueTest();                     // SAD1
*//*

*/
/*
        testHelper2.serialOrderingTestOnLevelACG() ;
        TestHelper2.addGoalsMethodTest(s);
*//*
*/
/*



        // Tests based on created levels.
        testDeepCopyOfState();
        getExtendedStateTest();
        stateHashMethodTest();
        stateConstructorTest();
        testHelper2.serialOrderingTest();
*//*



    }

    // Test on level SAD1
    public void initStateTest() {

        if (!Main.levelName.equals("SAD1")) return;
        numTests++;
        State state = new State(this.s);


        Assert.equals(state.agentPos.length == );

        Cell[] cells = State.cells;






        CellToReplace[][] cellToReplaces = state.cellToReplaces();

        assert cellToReplaces.length == 7 : "Num of col should be 6";
        assert cellToReplaces[0].length == 19 : "Num of row should be 19";

        assert !cellToReplaces[0][0].isFree() : "There should be a wall";
        assert !cellToReplaces[0][3].isFree() : "There should be a wall";
        assert !cellToReplaces[0][18].isFree() : "There should be a wall";

        assert !cellToReplaces[1][1].isFree() : "There is an agent";
        assert cellToReplaces[1][1].getAgent().number() == 0;
        assert cellToReplaces[1][1].getAgent().color() == Color.Blue;

        assert cellToReplaces[2][4].isFree() : "It must be free";

        System.err.println("\033[32m Initialization of state test passed \033[0m");
        numPassedTests++;
    }

    public void initStateTest2() {

        if (!Main.levelName.equals("AAA")) return;
        numTests++;

        StateToReplace stateToReplace = Util.stateDeepCopy(this.s);
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent[] agents = stateToReplace.agents();
        // Agent 0
        Assert.equals(agents.length, 3);
        Assert.equals(agents[0].number(), 0);
        Assert.equals(agents[0].col(), 8);
        Assert.equals(agents[0].row(), 3);
        Assert.equals(agents[0].color(), Color.Blue);

        // Agent 1
        Assert.equals(agents[1].number(), 1);
        Assert.equals(agents[1].row(), 4);
        Assert.equals(agents[1].col(), 2);
        Assert.equals(agents[1].color(), Color.Red);

        Assert.equals(agents[2].number(), 2);

        Assert.equals(stateToReplace.boxes().length, 4);
        Assert.equals(stateToReplace.getBoxes(Color.Red).size(), 1);
        Assert.equals(stateToReplace.getBoxes(Color.Blue).size(), 1);
        Assert.equals(stateToReplace.getBoxes(Color.Orange).size(), 2);

        Box boxA = stateToReplace.getBoxes(Color.Blue).get(0);
        Assert.equals(boxA.color(), Color.Blue);
        Assert.equals(boxA.row(), 3);
        Assert.equals(boxA.col(), 7);
        Assert.equals(boxA.name() == 'A', true);


        Assert.equals(StateToReplace.goalsByCoords().size(), 6);
        Goal goalD = StateToReplace.getGoal(cellToReplaces[1][3].coords());
        Assert.equals(goalD.coords() == cellToReplaces[1][3].coords(), true);
        Assert.equals(goalD.name() == 'D', true);



        numPassedTests++;
        System.err.println("\033[32m Initialization of state test2 passed \033[0m");
    }

    // Test on level SAD
    public void testShortestPathCalculation(
            Int2ObjectMap<Int2IntMap> distances
    ) {
        if (!Util.haveSamePrefix(Main.levelName, "SAD", 3)) return;
        numTests++;

        StateToReplace stateToReplace = Util.stateDeepCopy(this.s);
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Coordinate sourcePos = cellToReplaces[0][0].coords();
        Int2IntMap innerHashMap = distances.get(sourcePos.hashCode());
        String wallMsg = "It has a wall, so it must be null";
        Assert.equals(innerHashMap, null, wallMsg);

        sourcePos = cellToReplaces[4][15].coords();
        innerHashMap = distances.get(sourcePos.hashCode());
        Assert.equals(innerHashMap, null, wallMsg);

        sourcePos = cellToReplaces[6][18].coords();
        innerHashMap = distances.get(sourcePos.hashCode());
        Assert.equals(innerHashMap, null, wallMsg);

        sourcePos = cellToReplaces[5][17].coords();
        Coordinate destPos = cellToReplaces[1][1].coords();
        Integer dis = Dist2.shortestPath(sourcePos, destPos, distances);
        Assert.equals(dis, 20, "Shortest path must be 20");

        Assert.equals(Main.distances2.get(sourcePos.hashCode()).get(destPos.hashCode()), 20);


        dis = Dist2.shortestPath(cellToReplaces[3][7].coords(), cellToReplaces[1][1].coords(), distances);
        Assert.equals(dis, 8, "Shortest path must be 8");

        dis = Dist2.shortestPath(cellToReplaces[3][7].coords(), cellToReplaces[5][17].coords(), distances);
        Assert.equals(dis, 12, "Shortest path must be 12");

        System.err.println("\033[32m Calculation of shortest path test passed \033[0m");
        numPassedTests++;
    }


    // Test on level SAD1
    public void isApplicableMethodTest() {
        if (!Main.levelName.equals("SAD1")) return;
        numTests++;

        StateToReplace stateToReplace = Util.stateDeepCopy(this.s);
        TestHelper2.checkDataSync(stateToReplace);


        Agent agent = stateToReplace.agent(0);
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();

        // Move test
        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveN), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveE) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveS) != null, true);

        stateToReplace.updateAgentCell(agent, cellToReplaces[3][17]);
        //state.printState();
        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveS), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.MoveN), null);

        // Push test
        //state.printState();
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushN), null);

        ApplicableAction apAction = stateToReplace.isApplicable(agent, Action.PushS);
        Assert.equals(apAction != null, true);
        Assert.equals(apAction.destCoords, cellToReplaces[5][17].coords());

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushEN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushES), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushWN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushWS), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushNE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushNW), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushSE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushSW), null);

        // Changes agent's position
        //Cell[][] cellToReplaces = state.getCells();
        stateToReplace.updateAgentCell(agent, cellToReplaces[3][8]);
        //state.printState();
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushS), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushNW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushSW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushEN), null);



        // Changes box's position
        ArrayList<Box> blueColorBoxes = stateToReplace.getBoxes(Color.Blue);
        Assert.equals(blueColorBoxes.size(), 1);
        Box boxA = blueColorBoxes.get(0);
        stateToReplace.updateBoxCell(boxA, cellToReplaces[3][9]);
        //state.printState();

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushW), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushE) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushS), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushEN) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushES) != null, true);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushWN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushWS), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushNE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushNW), null);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PushSE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PushSW), null);


        // Pull test
        //state.printState();
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullW) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullSW) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullNW) != null, true);

        Assert.equals(stateToReplace.isApplicable(agent, Action.PullE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullS), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullEN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullES), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullWN), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullWS), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullNE), null);
        Assert.equals(stateToReplace.isApplicable(agent, Action.PullSE), null);

        System.err.println("\033[32m IsApplicable method test passed \033[0m");
        numPassedTests++;
    }

    public void isApplicableMethodTest2() {
        if (!Main.levelName.equals("AAA2")) return;
        numTests++;

        StateToReplace stateToReplace = Util.stateDeepCopy(this.s);

        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();

        Agent agent0 = stateToReplace.agent(0);

        ApplicableAction apAction = stateToReplace.isApplicable(agent0, Action.PullW);
        Assert.equals(apAction != null, true);
        Assert.equals(apAction.destCoords == cellToReplaces[agent0.row()][agent0.col()-1].coords(), true);

        apAction = stateToReplace.isApplicable(agent0, Action.PullSW);
        Assert.equals(apAction != null, true);
        Assert.equals(apAction.destCoords == cellToReplaces[agent0.row() +1][agent0.col()].coords(), true);


        Assert.equals(stateToReplace.isApplicable(agent0, Action.PullNW) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent0, Action.PullWN), null);
        Assert.equals(stateToReplace.isApplicable(agent0, Action.PullS), null);
        Assert.equals(stateToReplace.isApplicable(agent0, Action.PullSE), null);

        Agent agent1 = stateToReplace.agent(1);
        Assert.equals(stateToReplace.isApplicable(agent1, Action.PullE) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent1, Action.PullNE) != null, true);
        Assert.equals(stateToReplace.isApplicable(agent1, Action.PullSE) != null, true);

        Assert.equals(stateToReplace.isApplicable(agent1, Action.PullWN), null);
        Assert.equals(stateToReplace.isApplicable(agent1, Action.PullN), null);


        System.err.println("\033[32m IsApplicable2 method test passed \033[0m");
        numPassedTests++;
    }



    public void cellTest() {
        StateToReplace stateToReplace = Util.stateDeepCopy(this.s);
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        Agent agent = stateToReplace.agent(0);
        Assert.equals(cellToReplaces[0][0].getAgent(), agent);
    }


    public void testDeepCopyOfState() {
        numTests++;

        // Setup original cellToReplaces
        CellToReplace[][] cellToReplaces = new CellToReplace[5][5];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                cellToReplaces[i][j] = new CellToReplace(new Coordinate(i, j));
            }
        }


        // Add agent
        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cellToReplaces[2][2].coords(), 0, Color.Blue));

        // Add box
        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(new Box(cellToReplaces[1][1].coords(), 'A', Color.Blue));

        // Add goal
        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cellToReplaces[4][4].coords(), 'A', GoalType.box));

        // Add wall
        ArrayList<Coordinate> walls = new ArrayList<>();
        walls.add(cellToReplaces[0][0].coords());

        StateToReplace original = new StateToReplace(cellToReplaces, agents, boxes, walls, goals);
        // Perform deep copy
        StateToReplace copy = Util.stateDeepCopy(original);

        // === VERIFY DEEP COPY ===

        // 1. Check that cellToReplaces array is a new instance
        Assert.equals(original.cellToReplaces() != copy.cellToReplaces(), true);
        Assert.equals(original.cellToReplaces()[1][1] != copy.cellToReplaces()[1][1], true);

        // 2. Check that agent is deep-copied
        Agent originalAgent = original.agent(0);
        Agent copiedAgent = copy.agent(0);
        Assert.equals(originalAgent != copiedAgent, true);
        Assert.equals(originalAgent.number(), copiedAgent.number());
        Assert.equals(originalAgent.color(), copiedAgent.color());
        Assert.equals(originalAgent.coords() == copiedAgent.coords(), true); // Coordinate shadow copy

        // 3. Check that box is deep-copied
        Box originalBox = original.cellToReplaces()[1][1].getBox();
        Box copiedBox = copy.cellToReplaces()[1][1].getBox();
        Assert.equals(originalBox != copiedBox, true);
        Assert.equals(originalBox.name(), copiedBox.name());
        Assert.equals(originalBox.color(), copiedBox.color());
        Assert.equals(originalBox.coords() == copiedBox.coords(), true); // Coordinate shadow copy

        // 4. Check wall (cell type) copied
        Assert.equals(copy.cellToReplaces()[0][0].isWall(), true);
        Assert.equals(original.cellToReplaces()[0][0].isWall(), true);


        System.err.println("\033[32m Creation of deep copy of State test passed \033[0m");
        numPassedTests++;
    }

    public void getExtendedStateTest() {
        numTests++;
        testHelper.getExtendedStateTest();
        System.err.println("\033[32m Method 'isConflicting' test passed \033[0m");
        numPassedTests++;
    }

    public void stateHashMethodTest() {
        numTests++;
        testHelper.stateHashMethodTest();
        System.err.println("\033[32m State hash method test passed \033[0m");
        numPassedTests++;
    }

    public void stateConstructorTest() {
        numTests++;
        testHelper.stateConstructorTest();
        System.err.println("\033[32m State constructor test passed \033[0m");
        numPassedTests++;
    }


    public void simpleHeuristicValueTest() {
        if (!Main.levelName.equals("SAD1")) return;
        numTests++;
        testHelper.simpleHeuristicValueTest();
        System.err.println("\033[32m Simple heuristic value test passed \033[0m");
        numPassedTests++;
    }


    public void dd() {
        testHelper2.dd();
    }

    public void printTestResults() {
        if (numTests == numPassedTests) {
            System.err.println("\033[32m " + numPassedTests + " tests out of " + numTests + " passed\033[0m");
        } else {
            System.err.println("\033[31m " + numPassedTests + " tests out of " + numTests + " passed\033[0m");
        }

    }
}
*/
