import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class CBS {
    State __initState;
    StaticValueKeeper __initStaticVal;
    int initAgentSize;
    StateVal __stateVal;
    GoalAssigner goalAssigner;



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

    private void solve(ArrayList<AgentCBS> tasks) {
        ObjectOpenHashSet<AgentCBS> finalized = new ObjectOpenHashSet<>();

        PriorityQueue<AgentCBS> frontier = new PriorityQueue<>(
                tasks.size(),
                Comparator.comparingInt(a -> a.solvedState.g())
        );
        frontier.addAll(tasks);

        int largestCost = goalAssigner.largestCost;


        while (!frontier.isEmpty()) {
            AgentCBS curTask = frontier.poll();
            if (Main.DEBUG) Assert.equals(curTask.solvedState.g() + 1, curTask.posSet().size());
            if (finalized.contains(curTask)) continue;

            State solvedState = null;
            for (AgentCBS otherTask: tasks) {
                //if (curTask == task2) continue;

                int conflictCount = 0;

                while (conflictCount < 3) {
                    ConflictResult conflictResult = getConflictingResult(curTask, otherTask);

                    curTask.addConstraints(conflictResult);
                    State node1 = curTask.solve();

                    otherTask.addConstraints(conflictResult);
                    State node2 = otherTask.solve();

                    if (node1 == null) {
                        // choose node2
                    } else if (node2 == null) {

                        // choose node1
                    } else if (node1.g() < largestCost && node2.g() < largestCost) {
                        // Min(node1, node2)
                    } else if (node1.g() < largestCost && node2.g() >= largestCost){
                        // choose node1
                    } else if (node1.g() >= largestCost && node2.g() < largestCost) {
                        // choose node2
                    }

                    // TODO remove the constrains from not chosen node.
                    conflictCount++;
                }
            }



            if (solvedState != null) {
                frontier.add(curTask);

            } else {
                //TODO curTask and otherTask have more than 3 conflicts, so we need to merge them and solve together.
            }

        }

    }


    private ConflictResult getConflictingResult(AgentCBS taskToSolve, AgentCBS otherTask) {

        IntOpenHashSet conflictingCells = null;

        Node head = taskToSolve.linkedList.head();
        Int2ObjectMap<IntOpenHashSet> otherPosSet = otherTask.posSet();

        int otherG = otherTask.solvedState.g();
        int counter = 0;
        while (counter < otherG) {
            State thisState = head.state;
            int g = thisState.g();
            IntOpenHashSet otherInnerPosSet = otherPosSet.get(g);
            if (otherInnerPosSet == null) {
                counter++;
                continue;
            }


            int[] agentPos = thisState.agentPos;
            int[] boxPos = thisState.boxPos;

            for (int i = 0; i < agentPos.length; i++) {
                if (otherInnerPosSet.contains(agentPos[i])) {
                    if (conflictingCells == null) {
                        int otherObjSize = otherTask.solvedState.agentPos.length + otherTask.solvedState.boxPos.length;
                        int objSize = Math.min(agentPos.length + boxPos.length, otherObjSize);
                        conflictingCells = new IntOpenHashSet(objSize);
                    }

                    conflictingCells.add(agentPos[i]);
                }
            }


            for (int i = 0; i < boxPos.length; i++) {
                if (otherInnerPosSet.contains(boxPos[i])) {
                    if (conflictingCells == null) {
                        int otherObjSize = otherTask.solvedState.agentPos.length + otherTask.solvedState.boxPos.length;
                        int objSize = Math.min(agentPos.length + boxPos.length, otherObjSize);
                        conflictingCells = new IntOpenHashSet(objSize);
                    }

                    conflictingCells.add(boxPos[i]);
                }
            }

            if (conflictingCells != null) {
                return new ConflictResult(g, conflictingCells);
            }

            if (head.next != null) head = head.next;
            counter++;
        }

      return null;
    }





    private ArrayList<AgentCBS> initTasks() {
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        goalAssigner = new GoalAssigner(__initState, __initStaticVal, __stateVal, distances);
        //tasks.sort((a, b) -> Integer.compare(b.solvedState.g(), a.solvedState.g()));
        //tasks.sort(Comparator.comparingInt(a -> a.solvedState.g()));


        return goalAssigner.assignGoals();
    }



}



class ConflictResult {
    final int g;
    final IntOpenHashSet conflictingCells;

    public ConflictResult(int g, IntOpenHashSet conflictingCells) {
        this.g = g;
        this.conflictingCells = conflictingCells;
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