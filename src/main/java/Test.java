import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.TreeSet;

public class Test {
    State initState;

    public Test(State initState) {
        this.initState = initState;
    }

    public static void agentsBoxesSyncCheck(State state, int[] agentPos, int[] boxPos, Agent[] agents, Box[] boxes, Cell[] cells) {


        Assert.equals(agentPos.length, agents.length);
        Assert.equals(boxPos.length, boxes.length);
        Assert.equals(cells.length, Main.numRows * Main.numCols);


        IntOpenHashSet set = new IntOpenHashSet();
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            set.add(flatIdx);
            Agent agent = agents[i];
            Cell cell = cells[flatIdx];
            if (cell.isWall()) {
                int[] rowCol = Util.unflattenedIdx(flatIdx);
                Assert.fail("There is a wall on agent(" + agent.number + ") position(" + Arrays.toString(rowCol) +")");
            }
            Assert.equals(!cell.isWall());
        }

        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            if (set.contains(flatIdx)) {
                //Print.logState(state, "Datasync check");
            }
            Assert.equals(!set.contains(flatIdx));  // agent box on the same cell
            Assert.equals(!cells[flatIdx].isWall());

        }
    }


    void cleanStateTest() {
        if (!Main.levelName.equals("TESTALS102")) return;
        Cell[] cells = State.cells;

        StaticValueKeeper initStaticVal = new StaticValueKeeper();

        Assert.equals(cells[Util.flattenedIdx(1, 9)].isGoal(), false);
        Assert.equals(cells[Util.flattenedIdx(5, 10)].isGoal(), false);
        Assert.equals(State.goals.length, 5);

        initState.printState("State before turning unrequired objects into goals: ");
        State newState = CleanLevel.setWallsForUnrequitedObjs(initState, State.cells, initStaticVal, new GoalWrapper(), new IntOpenHashSet());
        initState.printState("After before turning unrequired objects into goals: ");

        Assert.equals(State.goals.length, 9);
        Assert.equals(Arrays.equals(initStaticVal.agents, State.agents));
        Assert.equals(Arrays.equals(initStaticVal.boxes, State.boxes));

        Assert.equals(State.cells[Util.flattenedIdx(1, 17)].isGoal(), true);
        Assert.equals(State.cells[Util.flattenedIdx(5, 15)].isGoal(), true);


        Print.succeeded("Test cleanStateTest succeeded");
    }


    void findNearestNoBlockingPathTest() {
        State state = initState;
        if (!Main.levelName.equals("TESTALS100")) return;
        LevelSplit ls = new LevelSplit(state);
        Cell[] cells = Util.makeDuplicateCell(State.cells);
        Util.printCell(cells, new TreeSet<>(), new ArrayList<>());

        int flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(2, 3), cells);
        int[] rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 1 && rowCol[1] == 1);
        cells[flatIdx].setWall();


        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(3, 9), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 5 && rowCol[1] == 15);
        cells[flatIdx].setWall();


        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(5, 14), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 5 && rowCol[1] == 14);



/*        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(5, 14), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 4 && rowCol[1] == 14);*/



        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(5, 6), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 5 && rowCol[1] == 1);
        cells[flatIdx].setWall();


        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(4, 6), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 5 && rowCol[1] == 2);
        cells[flatIdx].setWall();




        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(1, 15), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 1 && rowCol[1] == 17);
        cells[flatIdx].setWall();


        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(1, 7), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 1 && rowCol[1] == 2);


        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(3, 5), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 3 && rowCol[1] == 1);


        initState.printState("findNearestNoBlockingPathTest: ");
        flatIdx = CleanLevel.findNearestNonBlockingPosition(Util.flattenedIdx(3, 16), cells);
        rowCol = Util.unflattenedIdx(flatIdx);
        Assert.equals(rowCol[0] == 1 && rowCol[1] == 16);

        Print.succeeded("Test findNearestNoBlockingPathTest succeeded");

    }

    void blockingPathTest() {
        State state = initState;
        if (!Main.levelName.equals("ALS100")) return;
        LevelSplit ls = new LevelSplit(state);
        Cell[] cells = Util.makeDuplicateCell(State.cells);
        //Cell[] cells = State.cells;
        //Goal[] goals = State.goals;

        int A = Util.flattenedIdx(2, 15);
        int FOUR = Util.flattenedIdx(2, 14);
        int ONE = Util.flattenedIdx(3, 14);


        //int[] rowCol = Util.unflattenedIdx(53);
        boolean val = CleanLevel.isBlockingPath(A, cells);
        Assert.equals(val, false);
        cells[A].removeGoal();
        cells[A].setWall();


        val = CleanLevel.isBlockingPath(FOUR, cells);
        Assert.equals(val, false);
        cells[FOUR].removeGoal();
        cells[FOUR].setWall();



        state.printState("Test2");

        val = CleanLevel.isBlockingPath(ONE, cells);
        Assert.equals(val, true);
        cells[ONE].removeGoal();
        cells[ONE].setWall();



        // Reset cells
        Cell[] cells2 = Util.makeDuplicateCell(State.cells);
        int flatIdx = Util.flattenedIdx(3, 15);
        val = CleanLevel.isBlockingPath(flatIdx, cells2);
        Assert.equals(val, true);


        cells2[Util.flattenedIdx(1, 1)].setWall();
        cells2[Util.flattenedIdx(2, 1)].setWall();
        cells2[Util.flattenedIdx(3, 1)].setWall();
        cells2[Util.flattenedIdx(4, 1)].setWall();
        Util.printCell(cells2, new TreeSet<>(), new ArrayList<>());
        val = CleanLevel.isBlockingPath(Util.flattenedIdx(5, 1), cells2);
        Assert.equals(val, false);
        //cells[Util.flattenedIdx(5, 1)].setWall();




        val = CleanLevel.isBlockingPath(Util.flattenedIdx(5, 17), cells2);
        Assert.equals(val, false);

        val = CleanLevel.isBlockingPath(Util.flattenedIdx(4, 17), cells2);
        Assert.equals(val, true);

        val = CleanLevel.isBlockingPath(Util.flattenedIdx(3, 17), cells2);
        Assert.equals(val, true);


        val = CleanLevel.isBlockingPath(Util.flattenedIdx(3, 16), cells2);
        Assert.equals(val, true);


        val = CleanLevel.isBlockingPath(Util.flattenedIdx(3, 15), cells2);
        Assert.equals(val, true);


        val = CleanLevel.isBlockingPath(Util.flattenedIdx(3, 14), cells2);
        Assert.equals(val, false);




        val = CleanLevel.isBlockingPath(Util.flattenedIdx(1, 17), cells2);
        Assert.equals(val, false);

        val = CleanLevel.isBlockingPath(Util.flattenedIdx(1, 16), cells2);
        Assert.equals(val, true);




        // Reset cells
        Cell[] cells3 = Util.makeDuplicateCell(State.cells);
        cells3[Util.flattenedIdx(3, 2)].setWall();
        cells3[Util.flattenedIdx(3, 3)].setWall();
        cells3[Util.flattenedIdx(2, 3)].setWall();
        Util.printCell(cells3, new TreeSet<>(), new ArrayList<>());
        flatIdx = Util.flattenedIdx(1, 3);
        Assert.equals(CleanLevel.isBlockingPath(flatIdx, cells3), false);
        cells3[Util.flattenedIdx(3, 1)].setWall();
        Util.printCell(cells3, new TreeSet<>(), new ArrayList<>());
        Assert.equals(CleanLevel.isBlockingPath(flatIdx, cells3), true);




        Cell[] cells4 = Util.makeDuplicateCell(State.cells);
        cells4[Util.flattenedIdx(3, 1)].setWall();
        cells4[Util.flattenedIdx(3, 2)].setWall();


        cells4[Util.flattenedIdx(1, 3)].setWall();
        Assert.equals(CleanLevel.isBlockingPath(Util.flattenedIdx(2, 3), cells4), true);
        Assert.equals(CleanLevel.isBlockingPath(Util.flattenedIdx(3, 3), cells4), false);
        cells4[Util.flattenedIdx(2, 3)].setWall();
        Util.printCell(cells4, new TreeSet<>(), new ArrayList<>());
        Assert.equals(CleanLevel.isBlockingPath(Util.flattenedIdx(3, 3), cells4), false);

        Print.succeeded("Test blockingPathTest succeeded");
    }


    void blockingPathTest2() {
        State state = initState;
        if (!Main.levelName.equals("TESTALS104")) return;
        LevelSplit ls = new LevelSplit(state);
        Cell[] cells = Util.makeDuplicateCell(State.cells);
        IntOpenHashSet posSet = state.getAgentBoxPosSet();

        for (Goal goal: State.goals) {
            posSet.add(goal.flatIdx);
        }

        //int[] rowCol = Util.unflattenedIdx(53);
        boolean val = CleanLevel.isBlockingPath2(Util.flattenedIdx(2, 15), cells, posSet);
        Assert.equals(val, false);

 /*       val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 6), cells, posSet);
        Assert.equals(val, false);*/
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 5), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 4), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 1), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 0), cells, posSet);
        Assert.equals(val, false);

        int flatIdx = Util.flattenedIdx(5, 1);
        cells[flatIdx].setGoal(new Goal(flatIdx, '3', GoalType.agent));
        posSet.add(flatIdx);

        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 6), cells, posSet);
        Assert.equals(val, true);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 5), cells, posSet);
        Assert.equals(val, true);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 4), cells, posSet);
        Assert.equals(val, true);

        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 7), cells, posSet);
        Assert.equals(val, false);

        // Some arbitrary cells
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(4, 9), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(3, 4), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(1, 4), cells, posSet);
        Assert.equals(val, false);

        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(3, 16), cells, posSet);
        Assert.equals(val, true);


        // Corners
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(1, 1), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(3, 1), cells, posSet);
        Assert.equals(val, false);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 1), cells, posSet);
        Assert.equals(val, false);


        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(1, 15), cells, posSet);
        Assert.equals(val, true);
        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(5, 14), cells, posSet);
        Assert.equals(val, false);


        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(3, 6), cells, posSet);
        Assert.equals(val, true);

        val = CleanLevel.isBlockingPath2(Util.flattenedIdx(3, 8), cells, posSet);
        Assert.equals(val, false);


        Print.succeeded("Test blocking PathTest2 succeeded");
    }


    static int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}; // Up, Down, Left, Right



    static void agentBlockingTest(State state, Cell[] cells) {
        for (int flatIdx : state.agentPos) {
            agentBlockingTestHelper(flatIdx, cells, state);
        }

        for (Goal goal : State.goals) {
            agentBlockingTestHelper(goal.flatIdx, cells, state);
        }
    }

    static void agentBlockingTestHelper(int flatIdx, Cell[] cells, State state) {
        int[] rowCol = Util.unflattenedIdx(flatIdx);
        int row = rowCol[0];
        int col = rowCol[1];

        boolean blocked = true;

        for (int[] d : DIR) {
            int newRow = row + d[0];
            int newCol = col + d[1];

            if (newRow >= 0 && newRow < Main.numRows && newCol >= 0 && newCol < Main.numCols) {

                int neighborFlatIdx = Util.flattenedIdx(newRow, newCol);

                if (!cells[neighborFlatIdx].isWall()) {
                    blocked = false;
                    break;
                }
            }
        }

        if (blocked) {
            state.printState("Agent blocked: ");
            Assert.fail("Blocked");
            System.out.println("Agent at (" + row + ", " + col + ") is blocked by walls.");
        }
    }



    void findingBlockingObjsTest() {
        State state = initState;
        if (!Main.levelName.equals("TESTALS103")) return;


        Cell[] cells = Util.makeDuplicateCell(State.cells);
        int srcF = Util.flattenedIdx(5, 1);
        int destF = Util.flattenedIdx(1, 1);
        Assert.equals(FindBlocker.isReachable(srcF, destF, cells), true);
        cells[Util.flattenedIdx(5, 5)].setWall();
        Assert.equals(FindBlocker.isReachable(srcF, destF, cells), false);

        srcF = Util.flattenedIdx(5, 17);
        Assert.equals(FindBlocker.isReachable(srcF, destF, cells), true);
        cells[Util.flattenedIdx(3, 15)].setWall();
        Assert.equals(FindBlocker.isReachable(srcF, destF, cells), false);

        Print.succeeded("Test findingBlockingObjsTest succeeded");

    }



    void aaafunTest() {
        State state = initState;
        if (!Main.levelName.equals("AAAFUN")) return;

        ArrayList<State> states = state.getExpandedStates();
        state.printState("Test");
    }



    void constraintsCheck() {
        State state = initState;
        if (!Main.levelName.equals("TESTACBS2")) return;
/*        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        GoalAssigner goalAssigner = new GoalAssigner();*/

        ArrayList<State> states = state.getExpandedStates();
        Assert.equals(states.size(), 3);

        IntOpenHashSet innerCons = new IntOpenHashSet();
        innerCons.add(Util.flattenedIdx(1, 2));
        innerCons.add(Util.flattenedIdx(2, 1));

        Int2ObjectOpenHashMap<IntOpenHashSet> constraints = new Int2ObjectOpenHashMap<>();
        constraints.put(1, innerCons);
        State.constraints = constraints;
        states = state.getExpandedStates();
        Assert.equals(states.size(), 1);

        State state2 = states.getFirst();
        states = state2.getExpandedStates();
        Assert.equals(states.size(), 3);



        constraints = new Int2ObjectOpenHashMap<>();
        constraints.put(2, innerCons);
        State.constraints = constraints;
        states = state2.getExpandedStates();
        Assert.equals(states.size(), 1);

        states = state2.getExpandedStates();
        Assert.equals(states.size(), 1);


    }



    void constraintsCheck2() {
        State state = initState;
        if (!Main.levelName.equals("TESTACBS3")) return;
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        StaticValueKeeper staticVal = new StaticValueKeeper();
        StateVal stateVal = new StateVal(state);
        GoalAssigner goalAssigner = new GoalAssigner(state, staticVal, stateVal, distances);






    }


    void goalPermutatorTest() {
        ArrayList<Goal> myGoals = new ArrayList<>();
        myGoals.add(new Goal(0, 'A', GoalType.box));
        myGoals.add(new Goal(1, 'B', GoalType.box));
        myGoals.add(new Goal(2, '0', GoalType.agent));

        ArrayList<ArrayList<Goal>> permutations = GoalPermutator.getAllPermutations(myGoals);

        for (ArrayList<Goal> perm : permutations) {
            Print.printConsole(perm);
            //System.out.println(perm);
        }

    }

}
