import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

public class Test2 {
    State initState;

    public Test2(State initState) {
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
                Assert.fail("Here");
            }
            Assert.equals(!cell.isWall());
        }

        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            Assert.equals(!set.contains(flatIdx));
            Assert.equals(!cells[flatIdx].isWall());

        }
    }


    void blockingPathTest() {
        State state = initState;
        if (!Main.levelName.equals("ALS100")) return;
        //Cell[] cells = Util.makeDuplicateCell(State.cells);
        Cell[] cells = State.cells;
        Goal[] goals = State.goals;

        int A = Util.flattenedIdx(2, 15);
        int FOUR = Util.flattenedIdx(2, 14);
        int ONE = Util.flattenedIdx(3, 14);

        LevelSplit ls = new LevelSplit(state);
        //int[] rowCol = Util.unflattenedIdx(53);
        boolean val = ls.isBlockingPath(A, cells, Main.numRows, Main.numCols);
        Assert.equals(val, false);
        cells[A].removeGoal();
        cells[A].setWall();


        val = ls.isBlockingPath(FOUR, cells, Main.numRows, Main.numCols);
        Assert.equals(val, false);
        cells[FOUR].removeGoal();
        cells[FOUR].setWall();



        state.printState("Test2");

        val = ls.isBlockingPath(ONE, cells, Main.numRows, Main.numCols);
        Assert.equals(val, true);
        cells[ONE].removeGoal();
        cells[ONE].setWall();

    }


}
