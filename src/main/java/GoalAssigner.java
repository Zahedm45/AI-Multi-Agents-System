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
    static Cell[] initCellsWithoutGoals;

    ObjectOpenHashSet<BoxWithPos> assignedBoxes = new ObjectOpenHashSet<>();






    public GoalAssigner(State initState, StaticValueKeeper initStaticVal, StateVal initStateVal, Int2ObjectMap<Int2IntMap> distances) {
        this.state = initState;
        this.stateVal = initStateVal;
        this.agents = new ArrayList<>(initState.agentPos.length);
        this.distances = distances;
        initCellsWithoutGoals = Util.duplicateCellsWithoutGoals(State.cells);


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

    State state = null;
    StaticValueKeeper staticVal = null;


    public AgentCBS(AgentWithPos agentWithPos, Int2ObjectMap<Int2IntMap> distances) {
        this.agentWithPos = agentWithPos;
        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();
        this.distances = distances;
        totalCost = Integer.MAX_VALUE;





    }

    public int calculateTotalCost(Goal goal, Int2IntMap disFromGoal, ArrayList<BoxWithPos> boxes) {
        if (state == null) {
            TreeSet<AgentWithPos> agentList = new TreeSet<>();
            agentList.add(agentWithPos);
            Cell[] cells = Util.duplicateCellsWithoutGoals(GoalAssigner.initCellsWithoutGoals);

            State state = new State(agentList, boxes, goals, cells);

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
