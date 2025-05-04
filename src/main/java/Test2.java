import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.BitSet;

public class Test2 {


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
}
