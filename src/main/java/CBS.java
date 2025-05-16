import it.unimi.dsi.fastutil.ints.*;

import java.util.*;

public class CBS {
    State __initState;
    StaticValueKeeper __initStaticVal;
    int initAgentSize;
    StateVal __stateVal;

    public CBS(State initState) {
        initState.printState("Before turning boxes without agents into wall: ");
        this.__initState = CleanLevel.setWallsForBoxesWithoutAgents(State.cells, new StateVal(initState));
        // TODO If there too many boxes for one or a few goals, then turn the boxes into walls
        __initState.printState("After turning boxes without agents into wall: ");

        initAgentSize = __initState.agentPos.length;
        __initStaticVal = new StaticValueKeeper();
        this.__stateVal = new StateVal(__initState);

    }


    public Action[][] search() {

        ArrayList<ColorWiseState> colorWiseStates = initState();

/*
        for (ColorWiseState cs : colorWiseStates) {
            State curState = cs.state;
            State.setStaticValues(cs.staticVal);
            curState.printState("Current state to be solved. Color: " + cs.color);
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            State solvedState = GraphSearch.search2(curState, frontier);
            if (solvedState == null) {
                Assert.warn("Couldn't solve");
                return null;
            }

            solvedState.printState("Solved state. Color: " + cs.color);
            Action[][] plan = solvedState.extractPlan();


        }
*/

        return null;

    }

    private ArrayList<ColorWiseState> initState() {
        ArrayList<ColorWiseState> states = new ArrayList<>(__stateVal.boxesByColor.size());
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);


        GoalAssigner goalAssigner = new GoalAssigner(__initState, __initStaticVal, __stateVal, distances);
        ArrayList<AgentCBS> tasks = goalAssigner.assignGoals();
        tasks.sort((a, b) -> Integer.compare(b.solvedState.g(), a.solvedState.g()));

        //Int2IntMap constraints = new Int2IntOpenHashMap();

        Int2ObjectMap<IntOpenHashSet> constraints = new Int2ObjectOpenHashMap<>();

        for (AgentCBS task : tasks) {
            State solvedState = task.solvedState;
            State roorState = task.rootState;
            StaticValueKeeper staticVal = task.staticVal;
            Print.logState(roorState, task.cells, staticVal.agents, staticVal.boxes, "Root-state -> Agent: " + task.agent().agent.number);
            Print.logState(solvedState, task.cells, staticVal.agents, staticVal.boxes, "Solved-state: -> Agent: " + task.agent().agent.number);
/*            int counter = 0;
            while (true) {
                State state = task.solvedState;
                IntOpenHashSet posSet = state.getAgentBoxPosSet();
                constraints.put(state.g(), posSet);

            }*/
        }

        constraints.get(2);


        return states;
    }


    private void solve(State state) {

    }
}



class ColorWiseState {
    final Color color;
    final TreeSet<AgentWithPos> agents;
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    State state;
    StaticValueKeeper staticVal;


    public ColorWiseState(Color color, TreeSet<AgentWithPos> agents,
                          ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals,
                          State state, StaticValueKeeper staticVal) {
        this.color = color;
        this.agents = agents;
        this.boxes = boxes;
        this.goals = goals;
        this.state = state;
        this.staticVal = staticVal;
    }
}