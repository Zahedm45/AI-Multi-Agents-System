import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

public class Test {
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
*/

    int numTests = 0;
    int numPassedTests = 0;
    State s;
    TestHelper testHelper;
    TestHelper2 testHelper2;

    public Test(State s) {
        this.s = s;
        this.testHelper = new TestHelper(this.s);
        this.testHelper2 = new TestHelper2(this.s);
    }

    public void run() {

        // Tests based on actual levels.
        initStateTest();  // SAD1
        initStateTest2();  // AAA
        testShortestPathCalculation(Main.distances);    // SAD
        isApplicableMethodTest();                       // SAD1
        isApplicableMethodTest2();                      // AAA2
        simpleHeuristicValueTest();                     // SAD1

        TestHelper2.addGoalsMethodTest();


        // Tests based on created levels.
        testDeepCopyOfState();
        getExtendedStateTest();
        stateHashMethodTest();
        stateConstructorTest();


    }

    // Test on level SAD1
    public void initStateTest() {

        if (!Main.levelName.equals("SAD1")) return;
        numTests++;
        State state = Util.StateDeepCopy(this.s);
        Cell[][] cells = state.getCells();

        assert cells.length == 7 : "Num of col should be 6";
        assert cells[0].length == 19 : "Num of row should be 19";

        assert !cells[0][0].isFree() : "There should be a wall";
        assert !cells[0][3].isFree() : "There should be a wall";
        assert !cells[0][18].isFree() : "There should be a wall";

        assert !cells[1][1].isFree() : "There is an agent";
        assert cells[1][1].getAgent().number() == 0;
        assert cells[1][1].getAgent().color() == Color.Blue;

        assert cells[2][4].isFree() : "It must be free";

        System.err.println("\033[32m Initialization of state test passed \033[0m");
        numPassedTests++;
    }

    public void initStateTest2() {

        if (!Main.levelName.equals("AAA")) return;
        numTests++;

        State state = Util.StateDeepCopy(this.s);
        Cell[][] cells = state.getCells();
        Agent[] agents = state.getAgents();
        // Agent 0
        Assert.equal(agents.length, 3);
        Assert.equal(agents[0].number(), 0);
        Assert.equal(agents[0].col(), 8);
        Assert.equal(agents[0].row(), 3);
        Assert.equal(agents[0].color(), Color.Blue);

        // Agent 1
        Assert.equal(agents[1].number(), 1);
        Assert.equal(agents[1].row(), 4);
        Assert.equal(agents[1].col(), 2);
        Assert.equal(agents[1].color(), Color.Red);

        Assert.equal(agents[2].number(), 2);

        Assert.equal(state.getAllBoxesByColor().size(), 3);
        Assert.equal(state.getBoxes(Color.Red).size(), 1);
        Assert.equal(state.getBoxes(Color.Blue).size(), 1);
        Assert.equal(state.getBoxes(Color.Orange).size(), 2);

        Box boxA = state.getBoxes(Color.Blue).get(0);
        Assert.equal(boxA.color(), Color.Blue);
        Assert.equal(boxA.row(), 3);
        Assert.equal(boxA.col(), 7);
        Assert.equal(boxA.name() == 'A', true);


        Assert.equal(State.getGoalsByCoords().size(), 6);
        Goal goalD = State.getGoal(cells[1][3].coords());
        Assert.equal(goalD.coords() == cells[1][3].coords(), true);
        Assert.equal(goalD.name() == 'D', true);



        numPassedTests++;
        System.err.println("\033[32m Initialization of state test2 passed \033[0m");
    }

    // Test on level SAD
    public void testShortestPathCalculation(
            HashMap<Coordinate, HashMap<Coordinate, Integer>> distances
    ) {
        if (!Util.haveSamePrefix(Main.levelName, "SAD", 3)) return;
        numTests++;

        State state = Util.StateDeepCopy(this.s);
        Cell[][] cells = state.getCells();
        Coordinate sourcePos = cells[0][0].coords();
        HashMap<Coordinate, Integer> innerHashMap = distances.get(sourcePos);
        String wallMsg = "It has a wall, so it must be null";
        Assert.equal(innerHashMap, null, wallMsg);

        sourcePos = cells[4][15].coords();
        innerHashMap = distances.get(sourcePos);
        Assert.equal(innerHashMap, null, wallMsg);

        sourcePos = cells[6][18].coords();
        innerHashMap = distances.get(sourcePos);
        Assert.equal(innerHashMap, null, wallMsg);

        sourcePos = cells[5][17].coords();
        Coordinate destPos = cells[1][1].coords();
        Integer dis = Dist.shortestPath(sourcePos, destPos, distances);
        Assert.equal(dis, 20, "Shortest path must be 20");

        Assert.equal(Main.distances2.get(sourcePos.hashCode()).get(destPos.hashCode()), 20);


        dis = Dist.shortestPath(cells[3][7], cells[1][1], distances);
        Assert.equal(dis, 8, "Shortest path must be 8");

        dis = Dist.shortestPath(cells[3][7], cells[5][17], distances);
        Assert.equal(dis, 12, "Shortest path must be 12");

        System.err.println("\033[32m Calculation of shortest path test passed \033[0m");
        numPassedTests++;
    }


    // Test on level SAD1
    public void isApplicableMethodTest() {
        if (!Main.levelName.equals("SAD1")) return;
        numTests++;

        State state = Util.StateDeepCopy(this.s);
        TestHelper2.checkDataSync(state);


        Agent agent = state.getAgent(0);
        Cell[][] cells = state.getCells();

        // Move test
        Assert.equal(state.isApplicable(agent, Action.MoveW), null);
        Assert.equal(state.isApplicable(agent, Action.MoveN), null);

        Assert.equal(state.isApplicable(agent, Action.MoveE) != null, true);
        Assert.equal(state.isApplicable(agent, Action.MoveS) != null, true);

        state.updateAgentCell(agent, cells[3][17]);
        //state.printState();
        Assert.equal(state.isApplicable(agent, Action.MoveS), null);
        Assert.equal(state.isApplicable(agent, Action.MoveN), null);

        // Push test
        //state.printState();
        Assert.equal(state.isApplicable(agent, Action.PushW), null);
        Assert.equal(state.isApplicable(agent, Action.PushE), null);
        Assert.equal(state.isApplicable(agent, Action.PushN), null);

        ApplicableAction apAction = state.isApplicable(agent, Action.PushS);
        Assert.equal(apAction != null, true);
        Assert.equal(apAction.destCoords, cells[5][17].coords());

        Assert.equal(state.isApplicable(agent, Action.PushEN), null);
        Assert.equal(state.isApplicable(agent, Action.PushES), null);

        Assert.equal(state.isApplicable(agent, Action.PushWN), null);
        Assert.equal(state.isApplicable(agent, Action.PushWS), null);

        Assert.equal(state.isApplicable(agent, Action.PushNE), null);
        Assert.equal(state.isApplicable(agent, Action.PushNW), null);

        Assert.equal(state.isApplicable(agent, Action.PushSE), null);
        Assert.equal(state.isApplicable(agent, Action.PushSW), null);

        // Changes agent's position
        //Cell[][] cells = state.getCells();
        state.updateAgentCell(agent, cells[3][8]);
        //state.printState();
        Assert.equal(state.isApplicable(agent, Action.PushW), null);
        Assert.equal(state.isApplicable(agent, Action.PushE), null);
        Assert.equal(state.isApplicable(agent, Action.PushN), null);
        Assert.equal(state.isApplicable(agent, Action.PushS), null);
        Assert.equal(state.isApplicable(agent, Action.PushNW), null);
        Assert.equal(state.isApplicable(agent, Action.PushSW), null);
        Assert.equal(state.isApplicable(agent, Action.PushEN), null);



        // Changes box's position
        ArrayList<Box> blueColorBoxes = state.getBoxes(Color.Blue);
        Assert.equal(blueColorBoxes.size(), 1);
        Box boxA = blueColorBoxes.get(0);
        state.updateBoxCell(boxA, cells[3][9]);
        //state.printState();

        Assert.equal(state.isApplicable(agent, Action.PushW), null);
        Assert.equal(state.isApplicable(agent, Action.PushE) != null, true);
        Assert.equal(state.isApplicable(agent, Action.PushN), null);
        Assert.equal(state.isApplicable(agent, Action.PushS), null);

        Assert.equal(state.isApplicable(agent, Action.PushEN) != null, true);
        Assert.equal(state.isApplicable(agent, Action.PushES) != null, true);

        Assert.equal(state.isApplicable(agent, Action.PushWN), null);
        Assert.equal(state.isApplicable(agent, Action.PushWS), null);

        Assert.equal(state.isApplicable(agent, Action.PushNE), null);
        Assert.equal(state.isApplicable(agent, Action.PushNW), null);

        Assert.equal(state.isApplicable(agent, Action.PushSE), null);
        Assert.equal(state.isApplicable(agent, Action.PushSW), null);


        // Pull test
        //state.printState();
        Assert.equal(state.isApplicable(agent, Action.PullW) != null, true);
        Assert.equal(state.isApplicable(agent, Action.PullSW) != null, true);
        Assert.equal(state.isApplicable(agent, Action.PullNW) != null, true);

        Assert.equal(state.isApplicable(agent, Action.PullE), null);
        Assert.equal(state.isApplicable(agent, Action.PullN), null);
        Assert.equal(state.isApplicable(agent, Action.PullS), null);
        Assert.equal(state.isApplicable(agent, Action.PullEN), null);
        Assert.equal(state.isApplicable(agent, Action.PullES), null);
        Assert.equal(state.isApplicable(agent, Action.PullWN), null);
        Assert.equal(state.isApplicable(agent, Action.PullWS), null);
        Assert.equal(state.isApplicable(agent, Action.PullNE), null);
        Assert.equal(state.isApplicable(agent, Action.PullSE), null);

        System.err.println("\033[32m IsApplicable method test passed \033[0m");
        numPassedTests++;
    }

    public void isApplicableMethodTest2() {
        if (!Main.levelName.equals("AAA2")) return;
        numTests++;

        State state = Util.StateDeepCopy(this.s);

        Cell[][] cells = state.getCells();

        Agent agent0 = state.getAgent(0);

        ApplicableAction apAction = state.isApplicable(agent0, Action.PullW);
        Assert.equal(apAction != null, true);
        Assert.equal(apAction.destCoords == cells[agent0.row()][agent0.col()-1].coords(), true);

        apAction = state.isApplicable(agent0, Action.PullSW);
        Assert.equal(apAction != null, true);
        Assert.equal(apAction.destCoords == cells[agent0.row() +1][agent0.col()].coords(), true);


        Assert.equal(state.isApplicable(agent0, Action.PullNW) != null, true);
        Assert.equal(state.isApplicable(agent0, Action.PullWN), null);
        Assert.equal(state.isApplicable(agent0, Action.PullS), null);
        Assert.equal(state.isApplicable(agent0, Action.PullSE), null);

        Agent agent1 = state.getAgent(1);
        Assert.equal(state.isApplicable(agent1, Action.PullE) != null, true);
        Assert.equal(state.isApplicable(agent1, Action.PullNE) != null, true);
        Assert.equal(state.isApplicable(agent1, Action.PullSE) != null, true);

        Assert.equal(state.isApplicable(agent1, Action.PullWN), null);
        Assert.equal(state.isApplicable(agent1, Action.PullN), null);


        System.err.println("\033[32m IsApplicable2 method test passed \033[0m");
        numPassedTests++;
    }



    public void cellTest() {
        State state = Util.StateDeepCopy(this.s);
        Cell[][] cells = state.getCells();
        Agent agent = state.getAgent(0);
        Assert.equal(cells[0][0].getAgent(), agent);
    }


    public void testDeepCopyOfState() {
        numTests++;

        // Setup original cells
        Cell[][] cells = new Cell[5][5];
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                cells[i][j] = new Cell(new Coordinate(i, j));
            }
        }


        // Add agent
        TreeSet<Agent> agents = new TreeSet<>();
        agents.add(new Agent(cells[2][2].coords(), 0, Color.Blue));

        // Add box
        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(new Box(cells[1][1].coords(), 'A', Color.Blue));

        // Add goal
        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(cells[4][4].coords(), 'A', GoalType.box));

        // Add wall
        ArrayList<Coordinate> walls = new ArrayList<>();
        walls.add(cells[0][0].coords());

        State original = new State(cells, agents, boxes, walls);
        State.addGoals(original, goals);
        // Perform deep copy
        State copy = Util.StateDeepCopy(original);

        // === VERIFY DEEP COPY ===

        // 1. Check that cells array is a new instance
        Assert.equal(original.getCells() != copy.getCells(), true);
        Assert.equal(original.getCells()[1][1] != copy.getCells()[1][1], true);

        // 2. Check that agent is deep-copied
        Agent originalAgent = original.getAgent(0);
        Agent copiedAgent = copy.getAgent(0);
        Assert.equal(originalAgent != copiedAgent, true);
        Assert.equal(originalAgent.number(), copiedAgent.number());
        Assert.equal(originalAgent.color(), copiedAgent.color());
        Assert.equal(originalAgent.coords() == copiedAgent.coords(), true); // Coordinate shadow copy

        // 3. Check that box is deep-copied
        Box originalBox = original.getCells()[1][1].getBox();
        Box copiedBox = copy.getCells()[1][1].getBox();
        Assert.equal(originalBox != copiedBox, true);
        Assert.equal(originalBox.name(), copiedBox.name());
        Assert.equal(originalBox.color(), copiedBox.color());
        Assert.equal(originalBox.coords() == copiedBox.coords(), true); // Coordinate shadow copy

        // 4. Check wall (cell type) copied
        Assert.equal(copy.getCells()[0][0].isWall(), true);
        Assert.equal(original.getCells()[0][0].isWall(), true);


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
