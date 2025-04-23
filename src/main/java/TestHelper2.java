import java.util.ArrayList;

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


    static void checkDataSync(State state) {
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

            Assert.equal(cell.getBox(), null);
            Assert.equal(cell.isFree(), false);
            Assert.equal(cell.isWall(), false);
            Assert.equal(cell.getOccupierType(), OccupierType.agent);
        }

        for (ArrayList<Box> boxes: state.getAllBoxesByColor().values()) {
            for (Box box1: boxes) {
                Cell cell = cells[box1.row()][box1.col()];
                Box box2 = cell.getBox();
                if (box1 != box2) {
                    Assert.fail("Both boxes must have to be the same.");
                }
                Assert.equal(cell.getAgent(), null);
                Assert.equal(cell.isFree(), false);
                Assert.equal(cell.isWall(), false);
                Assert.equal(cell.getOccupierType(), OccupierType.box);

            }
        }
    }
}
