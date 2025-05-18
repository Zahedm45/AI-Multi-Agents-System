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
        for (AgentCBS task : tasks) {
            task.posSet();
            task.initLinkedList();

            task.solvedState.printPos("Agent: " + task.agent().agent.number);
            Int2ObjectMap<IntOpenHashSet> val = task.posSet();
            Print.printConsole(val);
        }

        solve(tasks);
        return extractPlan();

    }

    private void solve(ArrayList<AgentCBS> tasks) {
        ObjectOpenHashSet<AgentCBS> finalized = new ObjectOpenHashSet<>();

        PriorityQueue<AgentCBS> frontier = new PriorityQueue<>(
                tasks.size(),
                Comparator.comparingInt(a -> a.solvedState.g())
        );
        frontier.addAll(tasks);

        while (!frontier.isEmpty()) {
            AgentCBS curTask = frontier.poll();
            if (finalized.contains(curTask)) continue;
            int curAgentNum = curTask.agent().agent.number;

            boolean hasConflict = false;

            for (AgentCBS otherTask : tasks) {
                if (otherTask == curTask || finalized.contains(otherTask)) continue;
                boolean resolved = false;
                int otherAgentNum = otherTask.agent().agent.number;
                for (int i = 1; i <= 200; i++) {
                    Print.print("Iteration: " + i);

                     ConflictResult conflictResult = getConflictingResult(curTask, otherTask);
                    if (conflictResult == null) {
                        resolved = true;
                        break; // No (more) conflicts with this otherTaskk
                    }

                    Int2ObjectSortedMap<IntOpenHashSet> sortedMap1 = new Int2ObjectAVLTreeMap<>();
                    sortedMap1.putAll(curTask.posSet());
                    Print.print("Agent(current): " + curAgentNum + " path: "+ sortedMap1.toString());


                    Int2ObjectSortedMap<IntOpenHashSet> sortedMap2 = new Int2ObjectAVLTreeMap<>();
                    sortedMap2.putAll(otherTask.posSet());
                    Print.print("Agent(other): " + otherAgentNum + " path: "+ sortedMap2.toString());


                    Print.print("Agent: " + curAgentNum + " is conflicting with agent " +
                            otherAgentNum +" on " + conflictResult.toString());
                    if (conflictResult.atCurrentG != null) curTask.addConstraints(conflictResult.atCurrentG);
                    if (conflictResult.atPrevG != null) curTask.addConstraints(conflictResult.atPrevG);

                    State node1 = curTask.solve(goalAssigner);
                    if (node1 == null) {
                        Print.warn("Can't be solved");
                        Assert.fail("Both failed to solve");
                        break;
                    }


                    Int2ObjectSortedMap<IntOpenHashSet> sortedMap3 = new Int2ObjectAVLTreeMap<>();
                    sortedMap3.putAll(curTask.posSet());
                    Print.print("Agent: " + curAgentNum + " new path: "+ sortedMap3.toString());

                }


                if (!resolved) {
                    hasConflict = true;
                    Print.print("Agent " + curAgentNum + " cannot be solved without agent " + otherAgentNum);

                    // curTask has more than 3 conflicts with otherTask
                    // TODO Merge them and solve together. Once solved, set hasConflict = false. Breack when it is solved




                    throw  new NotImplementedException();

                } else {
                    Print.print("Resolved agent " + curAgentNum);
                }

            }


            if (!hasConflict) {
                finalized.add(curTask);
                addToGlobalConstraints(curTask);
                Print.print("Completely resolved agent " + curAgentNum);
                Int2ObjectSortedMap<IntOpenHashSet> sortedMap = new Int2ObjectAVLTreeMap<>();
                sortedMap.putAll(curTask.posSet());
                Print.print(" Final positions : " + sortedMap.toString());
                sortedMap.clear();
                sortedMap.putAll(State.globalConstraints);
                Print.print("Global constraints: " + sortedMap);

            } else {
                frontier.add(curTask);
            }
        }

    }




                        /*if (node1 == null) {
                        curTask.removeConstraints(conflictResult.atCurrentG);
                        curTask.removeConstraints(conflictResult.atPrevG);

                        // choose node2
                        otherTask.addConstraints(conflictResult.atCurrentG);
                        otherTask.addConstraints(conflictResult.atPrevG);

                        State node2 = otherTask.solve(goalAssigner);
                        if (node2 == null) {
                            //Assert.fail("Can't be solved");
                            Print.warn("Can't be solved");
                            Assert.fail("Both failed to solve");
                            break;
                        }
                    }*/




    /* while (!frontier.isEmpty()) {
            AgentCBS curTask = frontier.poll();
            if (Main.DEBUG) Assert.equals(curTask.solvedState.g() + 1, curTask.posSet().size());
            if (finalized.contains(curTask)) continue;

            State solvedState = null;
            for (AgentCBS otherTask: tasks) {
                if (otherTask == curTask || finalized.contains(otherTask)) continue;

                int conflictCount = 0;

                while (conflictCount < 3) {
                    ConflictResult conflictResult = getConflictingResult(curTask, otherTask);
                    if (conflictResult == null) {
                        // No conflicts
                    }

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
*/




    private ConflictResult getConflictingResult(AgentCBS taskToSolve, AgentCBS otherTask) {

/*        Print.printConsole( taskToSolve.agent().agent.number+" MyTask: " + taskToSolve.posSet().toString());
        Print.printConsole( otherTask.agent().agent.number+" OtherTask: " + otherTask.posSet().toString());*/


        IntOpenHashSet conflictingCellsAtCurrG = null;
        IntOpenHashSet conflictingCellsAtPrevG = null;

        //taskToSolve.initLinkedList();
        //Node myNode = taskToSolve.linkedList.head();
        Int2ObjectMap<IntOpenHashSet> myPosSet = taskToSolve.posSet();
        Int2ObjectMap<IntOpenHashSet> otherPosSet = otherTask.posSet();

        int posSize = Math.max(myPosSet.get(0).size(), otherPosSet.get(0).size());

        IntOpenHashSet prevMyInnerPosSet = null;
        IntOpenHashSet prevOtherInnerPosSet = null;
        int myLargestG = taskToSolve.solvedState.g();
        int otherLargestG = otherTask.solvedState.g();

        int horizon = Math.max(myLargestG, otherLargestG);

        IntOpenHashSet myInnerPosSet;
        IntOpenHashSet otherInnerPosSet;

        for (int i = 0; i <= horizon; i++) {

            myInnerPosSet = myPosSet.get(i);
            if (myInnerPosSet == null) {
                if (i > myLargestG) myInnerPosSet = myPosSet.get(myLargestG);
                else Assert.fail("Why there is no position map for g " + 1 + "?");
            }

            otherInnerPosSet = otherPosSet.get(i);
            if (otherInnerPosSet == null) {
                if (i > otherLargestG) otherInnerPosSet = otherPosSet.get(otherLargestG);
                else Assert.fail("Why there is no position map for g " + 1 + "?");
            }



            for (int flatIdx :myInnerPosSet) {
                if (otherInnerPosSet.contains(flatIdx)) {
                    if (conflictingCellsAtCurrG == null) conflictingCellsAtCurrG = new IntOpenHashSet(posSize);
                    conflictingCellsAtCurrG.add(flatIdx);
                }

                if (prevOtherInnerPosSet == null) continue;

                if (prevOtherInnerPosSet.contains(flatIdx)) {
                    if (!otherInnerPosSet.contains(flatIdx)) {
                        if (conflictingCellsAtCurrG == null) conflictingCellsAtCurrG = new IntOpenHashSet(posSize);
                        conflictingCellsAtCurrG.add(flatIdx);
                    }
                }
            }


            if (prevMyInnerPosSet != null) {

                for (int flatIdx: otherInnerPosSet) {
                    if (prevMyInnerPosSet.contains(flatIdx)) {
                        if (!myInnerPosSet.contains(flatIdx)) {
                            if (conflictingCellsAtPrevG == null) conflictingCellsAtPrevG = new IntOpenHashSet(posSize);
                            conflictingCellsAtPrevG.add(flatIdx);
                        }
                    }
                }
            }


            if (conflictingCellsAtCurrG != null || conflictingCellsAtPrevG != null) {

                ConflictCells curG = null;
                if (conflictingCellsAtCurrG != null) curG = new ConflictCells(i, conflictingCellsAtCurrG);

                ConflictCells prevG = null;
                if (conflictingCellsAtPrevG != null) prevG = new ConflictCells(i - 1, conflictingCellsAtPrevG);

                return new ConflictResult(curG, prevG);
            }


            prevMyInnerPosSet = myInnerPosSet;
            prevOtherInnerPosSet = otherInnerPosSet;

        }

        return null;
    }




    private ConflictCells getConflictingResult2(AgentCBS taskToSolve, AgentCBS otherTask) {


        IntOpenHashSet conflictingCells = null;
        taskToSolve.initLinkedList();
        Node head = taskToSolve.linkedList.head();
        Int2ObjectMap<IntOpenHashSet> otherPosSet = otherTask.posSet();
        int posSize = Math.min(
                taskToSolve.rootState.agentPos.length +
                taskToSolve.rootState.boxPos.length,
                otherPosSet.get(0).size()
        );


        int otherG = otherTask.solvedState.g();
        IntOpenHashSet prevOtherInnerPosSet = null;
        int counter = 0;
        while (counter <= otherG) {
            State thisState = head.state;
            int g = thisState.g();
            IntOpenHashSet otherInnerPosSet = otherPosSet.get(g);
            if (otherInnerPosSet == null) {
                Assert.fail("It should never be null");
                counter++;
                continue;
            }

            int[] agentPos = thisState.agentPos;
            int[] boxPos = thisState.boxPos;


            for (int i = 0; i < agentPos.length; i++) {
                int flatIdx = agentPos[i];
                // Bump into each other?
                if (otherInnerPosSet.contains(flatIdx)) {
                    if (conflictingCells == null) conflictingCells = new IntOpenHashSet(posSize);

                    conflictingCells.add(flatIdx);
                }

                // Swapping cells?
                if (prevOtherInnerPosSet == null) continue;

                if (prevOtherInnerPosSet.contains(flatIdx)) {
                    if (conflictingCells == null) conflictingCells = new IntOpenHashSet(posSize);
                    conflictingCells.add(flatIdx);
                }

            }

            for (int i = 0; i < boxPos.length; i++) {

                int flatIdx = boxPos[i];
                if (otherInnerPosSet.contains(flatIdx)) {
                    if (conflictingCells == null) conflictingCells = new IntOpenHashSet(posSize);
                    conflictingCells.add(flatIdx);
                }

                if (prevOtherInnerPosSet == null) continue;

                if (prevOtherInnerPosSet.contains(flatIdx)) {
                    if (conflictingCells == null) conflictingCells = new IntOpenHashSet(posSize);
                    conflictingCells.add(flatIdx);
                }
            }


            if (conflictingCells != null) {
                return new ConflictCells(g, conflictingCells);
            }


            prevOtherInnerPosSet = otherInnerPosSet;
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


    private Action[][] extractPlan() {
        ArrayList<AgentCBS> tasks = goalAssigner.agentsCBS;
        int numAgents = __initState.agentPos.length;
        int totalSteps = goalAssigner.largestCost;

        Action[][] plan = new Action[totalSteps][];
        for (int t = 0; t < totalSteps; t++) {
            plan[t] = new Action[numAgents];
        }


        for (AgentCBS task : tasks) {
            Agent[] agents = task.staticVal.agents;
            State state = task.solvedState;

            while (state.jointAction != null) {

                int time = state.g() - 1;

                for (int i = 0; i < agents.length; i++) {
                    int agentNum = agents[i].number;
                    plan[time][agentNum] = state.jointAction[i];
                }


                state = state.parent;
            }

            for (int i = task.solvedState.g(); i < totalSteps; i++) {
                for (int j = 0; j < agents.length; j++) {
                    int agentNum = agents[j].number;
                    if (Main.DEBUG) {
                        Assert.equals(plan[i][agentNum], null);
                    }
                    plan[i][agentNum] = Action.NoOp;
                }
            }

        }

        return plan;
    }




    private void addToGlobalConstraints(AgentCBS task) {
        task.posSet().forEach((g, innerSet) -> {

            for (int flatIdx: innerSet) {

                boolean added = State.globalConstraints.computeIfAbsent(g, k -> new IntOpenHashSet()).add(flatIdx);
                if (Main.DEBUG) Assert.equals(added, true);
            }

            if (g == task.solvedState.g()) {
                State.globalConstraints.computeIfAbsent(-1, k -> new IntOpenHashSet()).addAll(innerSet);
            }
        });

    }

}






class ConflictResult {
    final ConflictCells atCurrentG;
    final ConflictCells atPrevG;

    public ConflictResult(ConflictCells atCurrentG, ConflictCells atPrevG) {
        this.atCurrentG = atCurrentG;
        this.atPrevG = atPrevG;
    }

    @Override
    public String toString() {
        return "{ " +
                "atCuG=" + atCurrentG +
                ", atPreG=" + atPrevG +
                " }";
    }
}

class ConflictCells {
    final int g;
    final IntOpenHashSet conflictingCells;

    public ConflictCells(int g, IntOpenHashSet conflictingCells) {
        this.g = g;
        this.conflictingCells = conflictingCells;
    }

    @Override
    public String toString() {
        return "{ " +
                "g=" + g +
                ", cells=" + conflictingCells.toString() +
                " }";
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