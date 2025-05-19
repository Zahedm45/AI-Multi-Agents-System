import it.unimi.dsi.fastutil.ints.*;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class GoalAssigner {
    final ArrayList<AgentCBS> agentsCBS;
    final State state;
    final StaticValueKeeper staticVal;
    final StateVal stateVal;
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] initCellsWithoutGoals;
    int largestCost = 0;

    ObjectOpenHashSet<BoxWithPos> assignedBoxes;
    //boolean[] occupied = null;



    public GoalAssigner(State initState, StaticValueKeeper initStaticVal, StateVal initStateVal, Int2ObjectMap<Int2IntMap> distances) {
        this.state = initState;
        this.stateVal = initStateVal;
        this.distances = distances;
        this.staticVal = initStaticVal;
        this.assignedBoxes = new ObjectOpenHashSet<>(initState.boxPos.length);


        initCellsWithoutGoals = Util.duplicateCellsWithoutGoals(initStaticVal.cells);

        this.agentsCBS = new ArrayList<>(initState.agentPos.length);
        TreeSet<AgentWithPos> allAgents = stateVal.agentsWithPos;
        if (Main.DEBUG) Assert.equals(allAgents.size(), staticVal.agents.length);

        for (AgentWithPos awp : stateVal.agentsWithPos) {
            IntOpenHashSet allPosSet = state.getAgentBoxPosSet();
            AgentCBS newAgentCBS = new AgentCBS(awp, initCellsWithoutGoals, distances, allPosSet);
            this.agentsCBS.add(newAgentCBS);
        }
    }


    public ArrayList<AgentCBS> assignGoals() {
        for (Goal goal: staticVal.agentGoals) {
            for (AgentCBS task: agentsCBS) {
                if (task.agent().agent.numChar == goal.name) {
                    task.addAgentGoal(goal);
                }
            }
        }


        for (Goal goal : staticVal.boxGoals) {
            assignBoxGoal(goal);
        }


        //Print.print("Largest cost: " + largestCost);
        for (AgentCBS acbs: agentsCBS) {
            if (acbs.goalSet == null || acbs.goalSet.isEmpty()) {
                Print.print("No goal for agent: " + acbs.agent().agent.number);
                continue;
            }

            // TODO only solve again if needed
            acbs.solve(this);
            String msg = "Agent: " + acbs.agent().agent.number;
            Print.logState(acbs.solvedState, acbs.cells,  acbs.staticVal.agents, acbs.staticVal.boxes, msg);
        }

        initGoalLessTasks();

        if (assignedBoxes.size() == stateVal.boxesWithPos.size()) {
            return agentsCBS;
        }

        // TODO
/*
        ArrayList<BoxWithPos> boxToDistribute = new ArrayList<>();
        for (BoxWithPos bwp: stateVal.boxesWithPos) {
            if (!assignedBoxes.contains(bwp)) {
                if (isRequiredToMove(bwp)) {
                    boxToDistribute.add(bwp);
                } else {
                      // TODO
                }
            }
        }
*/

        return agentsCBS;
    }



    public void assignBoxGoal(Goal goal) {
        ArrayList<BoxWithPos> boxesOfGoal = stateVal.boxesByName.get(goal.name);
        Assert.equals(boxesOfGoal != null && !boxesOfGoal.isEmpty());
        Int2ObjectSortedMap<AgentCBS> map = new Int2ObjectAVLTreeMap<>();

        for (AgentCBS acbs: agentsCBS) {
            Color goalColor = boxesOfGoal.get(0).box.color;
            if (acbs.agent().agent.color != goalColor) continue;
            State state = acbs.calculateTotalCost(goal, boxesOfGoal);
            if (state == null) {
                // Selected agent can't reach to goal
                Assert.fail("Selected agent can't reach to goal");
                continue;
            }
            map.put(state.g(), acbs);
        }

        AgentCBS agentCBS = map.firstEntry().getValue();
        BoxWithPos bwp = agentCBS.addLastGoal();
        assignedBoxes.add(bwp);
        if (agentCBS.solvedState.g() > largestCost) {
            largestCost = agentCBS.solvedState.g();
        }
    }

/*    public void assignAgentGoal(Goal goal ) {

    }*/


    public boolean isRequiredToMove(BoxWithPos bwp) {

        for (AgentCBS task: this.agentsCBS) {
            if (task.occupied[bwp.flatIdx]) {
                Cell cell = task.cells[bwp.flatIdx];
                cell.setWall();
                int oldCost = task.solvedState.g();
                State state = task.solve(this);
                cell.removeWall();

                if (state == null) return true;
                if (Main.DEBUG) Assert.equals(state == task.solvedState);
                int newCost = task.solvedState.g();

                if (newCost >= oldCost + 4) {
                    return true; // Cost increased too much
                }
            }
        }

        return false;
    }




    private void initGoalLessTasks() {
        Print.log("\n\nAfter initial solving part: ");
        for (AgentCBS task: agentsCBS) {
            if (task.solvedState == null) {
                task.solve(this);
            }
/*            int agentNum = task.agent().agent.number;

            Print.logState(task.rootState, task.staticVal.cells, task.staticVal.agents,
                    task.staticVal.boxes, "ToBeSolve: Agent "+ agentNum+"");

            Print.logState(task.solvedState, task.staticVal.cells, task.staticVal.agents,
                    task.staticVal.boxes, "Solved: Agent "+ agentNum +"");
            Int2ObjectMap<IntOpenHashSet> val = task.posSet();
            Print.printConsole(val);*/

        }
    }



    private void distributeBoxes(ArrayList<BoxWithPos> boxToDistribute) {
        agentsCBS.sort(Comparator.comparingInt(a -> a.solvedState.g()));

        for (BoxWithPos bwp: boxToDistribute) {
            Int2IntMap distFromBwp = distances.get(bwp.flatIdx);
            for (AgentCBS task: agentsCBS) {
                if (distFromBwp.get(task.agent().flatIdx) == Integer.MAX_VALUE) continue;

            }
        }


    }


}





class GoalPermutator {

    public static void permute(ArrayList<Goal> goals, int start, ArrayList<ArrayList<Goal>> result) {


        if (start == goals.size() - 1) {
            result.add(new ArrayList<>(goals));
            return;
        }

        for (int i = start; i < goals.size(); i++) {
            Collections.swap(goals, start, i);
            permute(goals, start + 1, result);
            Collections.swap(goals, start, i);
        }
    }

    public static ArrayList<ArrayList<Goal>> getAllPermutations(ArrayList<Goal> goals) {
        ArrayList<ArrayList<Goal>> result = new ArrayList<>();
        permute(goals, 0, result);
        return result;
    }
}
