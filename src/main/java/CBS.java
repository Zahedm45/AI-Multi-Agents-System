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

        ArrayList<AgentCBS> tasks = initTasks();
        for (AgentCBS task: tasks) {
            task.initPosSet();
            task.initLinkedList();
            Int2ObjectMap<IntOpenHashSet> val = task.posSet();
            Print.printConsole(val);
        }

        solve(tasks);
        return null;

    }

    private void solve(ArrayList<AgentCBS> tasks) {

        Int2ObjectMap<IntOpenHashSet> constraints = new Int2ObjectOpenHashMap<>();
        int largestCost = tasks.getLast().solvedState.g();
        for (AgentCBS task1 : tasks) {
            solveConflicts(task1, tasks, largestCost);
        }
    }

    private void solveConflicts(AgentCBS taskToSolve, ArrayList<AgentCBS> allTasks, int largestCost) {

/*
        State rootState = taskToSolve.rootState;
        Int2ObjectMap<IntOpenHashSet> posSet = new Int2ObjectOpenHashMap<>();

        while (rootState != null && rootState.g() <= taskToSolve.solvedState.g()) {
            IntOpenHashSet posSetInCurrState = rootState.getAgentBoxPosSet();
            posSet.put(rootState.g(), posSetInCurrState);
            rootState = rootState.child;

        }

        rootState = taskToSolve.rootState;





        Print.printConsole(posSet.toString());

*/





/*        for (AgentCBS task: allTasks) {
            State state2 = task.rootState;

        }



        State state1 = task1.rootState;
        IntOpenHashSet posSet = state1.getAgentBoxPosSet();
        int counter = 0;
        for (AgentCBS task2: tasks) {
            if (task2 == task1) continue;
            State state2 = task2.rootState;

            // Find the first conflict


        }*/
    }

    private ArrayList<AgentCBS> initTasks() {
        ArrayList<ColorWiseState> states = new ArrayList<>(__stateVal.boxesByColor.size());
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);

        GoalAssigner goalAssigner = new GoalAssigner(__initState, __initStaticVal, __stateVal, distances);
        ArrayList<AgentCBS> tasks = goalAssigner.assignGoals();
        //tasks.sort((a, b) -> Integer.compare(b.solvedState.g(), a.solvedState.g()));
        tasks.sort(Comparator.comparingInt(a -> a.solvedState.g()));


        return tasks;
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