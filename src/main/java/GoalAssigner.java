import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class GoalAssigner {
    ArrayList<AgentCBS> agents;
    State state;
    StateVal stateVal;
    Int2ObjectMap<Int2IntMap> distances;

    ObjectOpenHashSet<BoxWithPos> assignedBoxes = new ObjectOpenHashSet<>();






    public GoalAssigner(State state, StateVal stateVal, Int2ObjectMap<Int2IntMap> distances) {
        this.state = state;
        this.stateVal = stateVal;
        this.agents = new ArrayList<>(state.agentPos.length);
        //Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        this.distances = distances;


    }

    public void assignGoal(Goal goal) {
        if (goal.type == GoalType.agent) {

        }





    }
}


class AgentCBS {
    AgentWithPos agentWithPos;
    private ArrayList<Goal> goals;
    IntOpenHashSet goalSet;
    private ArrayList<BoxWithPos> boxes;

    Int2ObjectMap<Int2IntMap> distances;
    private int totalCost;

    State state;


    public AgentCBS(AgentWithPos agentWithPos, Int2ObjectMap<Int2IntMap> distances) {
        this.agentWithPos = agentWithPos;
        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();
        this.distances = distances;


    }

    public int calculateTotalCost(Goal goal, Int2IntMap disFromGoal, ArrayList<BoxWithPos> boxes) {

        for (BoxWithPos bwp: boxes) {

        }

        return 0;
    }


    private int bestPermutation() {

        return 0;
    }

    public void addGoal(Goal goal) {
        if (Main.DEBUG) Assert.equals(goalSet.contains(goal.flatIdx), false);
        goals.add(goal);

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
