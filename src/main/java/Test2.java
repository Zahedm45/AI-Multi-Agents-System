import java.util.BitSet;

public class Test2 {


    public static void agentsBoxesSyncCheck(State state, int[] agentPos, int[] boxPos, Agent[] agents, Box[] boxes, Cell[] cells) {

        BitSet set = new  BitSet();
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            set.set(flatIdx);
            Agent agent = agents[i];
        }

        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            if (set.get(flatIdx)) {
                Box box = boxes[i];
                //Assert.fail();
            }
        }
    }
}
