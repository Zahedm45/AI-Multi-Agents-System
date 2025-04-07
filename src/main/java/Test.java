import java.util.HashMap;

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

    public void initStateTest(State state) {
        assert state.getCells().length == 7 : "Num of col should be 6";
        assert state.getCells()[0].length == 19 : "Num of col should be 6";


        assert !state.getCells()[0][0].isFree() : "There should be a wall";
        assert !state.getCells()[0][3].isFree() : "There should be a wall";
        assert !state.getCells()[0][18].isFree() : "There should be a wall";

        assert !state.getCells()[1][1].isFree() : "There is an agent";
        assert state.getCells()[1][1].getAgent().getNameId() == '0';
        assert state.getCells()[1][1].getAgent().color() == Color.Blue;

        assert state.getCells()[2][4].isFree() : "It must be free";

        System.err.println("\033[32m Initialization of state test passed \033[0m");
    }



    public void testShortestPathCalculation(
            HashMap<Coordinate, HashMap<Coordinate, Integer>> distances,
            State init_state
    ) {

        Cell[][] cells = init_state.getCells();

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


        dis = Dist.shortestPath(cells[3][7], cells[1][1], distances);
        Assert.equal(dis, 8, "Shortest path must be 8");

        dis = Dist.shortestPath(cells[3][7], cells[5][17], distances);
        Assert.equal(dis, 12, "Shortest path must be 12");

        System.err.println("\033[32m Calculation of shortest path test passed \033[0m");
    }


    public void isApplicableMethodTest(State state) {

        Agent agent = state.getAgentsByName().get('0');
        Assert.equal(state.isApplicable(agent, Action.MoveW), false);
        Assert.equal(state.isApplicable(agent, Action.MoveN), false);

        Assert.equal(state.isApplicable(agent, Action.MoveE), true);
        Assert.equal(state.isApplicable(agent, Action.MoveS), true);

        state.updateAgentCell(agent, state.getCells()[3][17]);
        state.printState();
        Assert.equal(state.isApplicable(agent, Action.MoveS), false);
        Assert.equal(state.isApplicable(agent, Action.MoveN), false);


/*        state.getCells()[3][18].setFree();
        state.printState();
        Assert.equal(state.isApplicable(agent, Action.PushE), true);*/
    }

    public void cellTest(State state) {
        Cell[][] cells = state.getCells();
        Agent agent = state.getAgentsByName().get('0');
        Assert.equal(cells[0][0].getAgent(), agent);
    }
}
