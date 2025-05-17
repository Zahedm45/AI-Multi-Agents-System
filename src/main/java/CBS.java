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
            task.posSet();
            task.initLinkedList();
            Int2ObjectMap<IntOpenHashSet> val = task.posSet();
            Print.printConsole(val);
        }

        solve(tasks);
        return null;

    }

    private void solve(ArrayList<AgentCBS> taskssss) {
        PriorityQueue<AgentCBS> frontier = new PriorityQueue<>(
                tasks.size(),
                Comparator.comparingInt(a -> a.solvedState.g())
        );
        frontier.addAll(tasks);



        while (!frontier.isEmpty()) {
            AgentCBS curTask = frontier.poll();
            if (Main.DEBUG) Assert.equals(curTask.solvedState.g(), curTask.posSet().size());

            State solvedState = null;
            for (AgentCBS otherTask: tasks) {
                //if (curTask == task2) continue;

                int conflictCount = 0;

                while (isConflicting(curTask, otherTask) && conflictCount < 3) {
                    conflictCount++;
                    solvedState = curTask.solve();
                }
                if (solvedState != null) {

                } else {
                    //TODO curTask and otherTask have more than 3 conflicts, so we need to merge them and solve together.

                }

            }

            frontier.add(curTask);
        }

    }


    private boolean isConflicting(AgentCBS taskToSolve, AgentCBS taskToCheckAgainst) {

        Int2ObjectMap<IntOpenHashSet> constrains = taskToSolve.staticVal.constrains;

        Node head = taskToSolve.linkedList.head();
        Int2ObjectMap<IntOpenHashSet> otherPosSet = taskToCheckAgainst.posSet();

        int otherG = taskToCheckAgainst.solvedState.g();
        int counter = 0;
        while (counter < otherG) {
            State thisState = head.state;
            int g = thisState.g();
            IntOpenHashSet otherInnerPosSet = otherPosSet.get(g);
            //if (otherInnerPosSet == null) return false;
            if (otherInnerPosSet == null) {
                counter++;
                continue;
            }


            int[] agentPos = thisState.agentPos;
            for (int i = 0; i < agentPos.length; i++) {
                if (otherInnerPosSet.contains(agentPos[i])) {
                    constrains.computeIfAbsent(g, k -> new IntOpenHashSet()).add(agentPos[i]);
                    return true;
                }
            }

            int[] boxPos = thisState.boxPos;
            for (int i = 0; i < boxPos.length; i++) {
                if (otherInnerPosSet.contains(boxPos[i])) {
                    constrains.computeIfAbsent(g, k -> new IntOpenHashSet()).add(boxPos[i]);
                    return true;
                }
            }


            if (head.next != null) head = head.next;
            counter++;
        }

      return false;
    }





    private ArrayList<AgentCBS> initTasks() {
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        GoalAssigner goalAssigner = new GoalAssigner(__initState, __initStaticVal, __stateVal, distances);
        ArrayList<AgentCBS> tasks = goalAssigner.assignGoals();
        //tasks.sort((a, b) -> Integer.compare(b.solvedState.g(), a.solvedState.g()));
        //tasks.sort(Comparator.comparingInt(a -> a.solvedState.g()));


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