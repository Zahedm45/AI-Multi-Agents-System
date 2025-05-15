import java.util.*;

public class CBS {
    State __initState;
    StaticValueKeeper __initStaticVal;
    int initAgentSize;
    StateVal stateVal;

    public CBS(State initState) {
        initState.printState("Before turning boxes without agents into wall: ");
        this.__initState = setWallsForBoxesWithoutAgents(State.cells, new StateVal(initState));
        __initState.printState("After turning boxes without agents into wall: ");

        initAgentSize = initState.agentPos.length;
        __initStaticVal = new StaticValueKeeper();
        this.stateVal = new StateVal(initState);

    }




    public Action[][] search() {

        ArrayList<State> states = initState();

        for (State curState: states) {

            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] plan = GraphSearch.search(curState, frontier);
            if (plan == null) {
                Assert.warn("Couldn't solve");
                return null;
            }

        }

        return null;

    }

    private ArrayList<State> initState() {
        ArrayList<State> states = new ArrayList<>(stateVal.boxesByColor.size());
        for (Color color : Color.values()) {
            TreeSet<AgentWithPos> agents = stateVal.agentsByColor.get(color);
            if (agents == null || agents.size() == 0) continue;
            ArrayList<BoxWithPos> boxes = stateVal.boxesByColor.get(color);
            ArrayList<Goal> goals = stateVal.goalsByColor.get(color);
            Cell[] cells = Util.makeDuplicateCell(__initStaticVal.cells);
            State state = new State(agents, boxes, goals, cells);
            states.add(state);
        }
        return states;
    }


    private void solve(State state) {

    }

    private State setWallsForBoxesWithoutAgents(Cell[] cells, StateVal stateVal) {
        EnumSet<Color> colorSet = EnumSet.noneOf(Color.class);
        ArrayList<BoxWithPos> boxesWithoutAgents = stateVal.boxesWithoutAgents;
        for (BoxWithPos bwp: boxesWithoutAgents) {
            Cell cell = cells[bwp.flatIdx];
            if (Main.DEBUG) Assert.equals(cell.isGoal(), false);
            cell.setWall();
            colorSet.add(bwp.box.color);
        }

        int size = stateVal.boxesWithPos.size() - stateVal.boxesWithoutAgents.size();
                ArrayList<BoxWithPos> newBoxList = new ArrayList<>(size);
        for (BoxWithPos bwp : stateVal.boxesWithPos) {
            if (colorSet.contains(bwp.box.color)) continue;
            newBoxList.add(bwp);
        }

        ArrayList<Goal> goals = new ArrayList<>(Arrays.asList(State.goals));
        return new State(stateVal.agentsWithPos, newBoxList, goals, cells);
    }

}



class ColorWiseState {
    final Color color;
    final TreeSet<AgentWithPos> agents;
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    State state;


    public ColorWiseState(Color color, TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals) {
        this.color = color;
        this.agents = agents;
        this.boxes = boxes;
        this.goals = goals;
    }
}