import it.unimi.dsi.fastutil.ints.*;

import java.util.*;

public class GoalAssigner {
    final ArrayList<AgentCBS> agentsCBS;
    final State state;
    final StaticValueKeeper staticVal;
    final StateVal stateVal;
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] initCellsWithoutGoals;

    //ObjectOpenHashSet<BoxWithPos> assignedBoxes = new ObjectOpenHashSet<>();




    public GoalAssigner(State initState, StaticValueKeeper initStaticVal, StateVal initStateVal, Int2ObjectMap<Int2IntMap> distances) {
        this.state = initState;
        this.stateVal = initStateVal;
        this.distances = distances;
        this.staticVal = initStaticVal;


        initCellsWithoutGoals = Util.duplicateCellsWithoutGoals(initStaticVal.cells);

        this.agentsCBS = new ArrayList<>(initState.agentPos.length);
        TreeSet<AgentWithPos> allAgents = stateVal.agentsWithPos;
        if (Main.DEBUG) Assert.equals(allAgents.size(), staticVal.agents.length);

        for (AgentWithPos awp : stateVal.agentsWithPos) {
            AgentCBS newAgentCBS = new AgentCBS(awp, initCellsWithoutGoals, distances);
            this.agentsCBS.add(newAgentCBS);
        }
    }


    public void assignGoals() {
        for (Goal goal : staticVal.boxGoals) {
            assignBoxGoal(goal);
        }
    }



    public void assignBoxGoal(Goal goal) {
        ArrayList<BoxWithPos> boxesOfGoal = stateVal.boxesByName.get(goal.name);
        Assert.equals(boxesOfGoal != null && !boxesOfGoal.isEmpty());

        State bestState;
        AgentCBS bestAgent;


        Int2ObjectSortedMap<AgentCBS> map = new Int2ObjectAVLTreeMap<>();


        for (AgentCBS acbs: agentsCBS) {
            Color goalColor = boxesOfGoal.get(0).box.color;
            if (acbs.agent().agent.color != goalColor) continue;
            int oldTotalCost = acbs.totalCost();
            State state = acbs.calculateTotalCost(goal, boxesOfGoal);
            if (state == null) {
                // Selected agent can't reach to goal
                continue;
            }
            int newTotalCost = state.g();
            //int costForThisGoal = newTotalCost - oldTotalCost;
            //Print.print(cost + "");
            map.put(newTotalCost, acbs);
        }

        AgentCBS agentCBS = map.get(0);
        agentCBS.addLastGoal();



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
