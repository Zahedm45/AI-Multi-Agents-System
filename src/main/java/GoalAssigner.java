import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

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

        for (AgentCBS acbs: agentsCBS) {
            Color goalColor = boxesOfGoal.get(0).box.color;
            if (acbs.agent().agent.color != goalColor) continue;
            int cost = acbs.calculateTotalCost(goal, boxesOfGoal);
            Print.print(cost + "");
        }

    }
}






class AgentCBS {
    //private final AgentWithPos agentWithPos;
    private final TreeSet<AgentWithPos> agents;  // This list contains only  one agent
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] initCells;


    private ArrayList<Goal> goals;
    IntOpenHashSet goalSet;
    private ArrayList<BoxWithPos> boxes;
    private int totalCost;


    State state = null;
    StaticValueKeeper staticVal = null;


    public AgentCBS(AgentWithPos agentWithPos, Cell[] initCellsWithoutGoals, Int2ObjectMap<Int2IntMap> distances) {
        this.agents = new TreeSet<>();
        this.agents.add(agentWithPos);
        this.distances = distances;


        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();
        totalCost = Integer.MAX_VALUE;

        initCells = Util.duplicateCellsWithoutGoals(initCellsWithoutGoals);


    }

    public int calculateTotalCost(Goal goal, ArrayList<BoxWithPos> boxes) {
        if (this.goalSet.contains(goal.flatIdx)) {
            Assert.warn("Goal already added");
            return Integer.MAX_VALUE;
        }

        ArrayList<Goal> newGoalList = new ArrayList<>(this.goals.size() + 1);
        newGoalList.addAll(this.goals);
        newGoalList.add(goal);

        ArrayList<BoxWithPos> newBoxList = new ArrayList<>(this.boxes.size() + boxes.size());
        newBoxList.addAll(this.boxes);
        newBoxList.addAll(boxes);

        State newState = new State(this.agents, newBoxList, newGoalList, this.initCells);
        newState.printState("ToBeSolve: Agent "+ agent().agent.number +". State for goal: " + goal);

        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(newState, distances));
        State solvedState = GraphSearch.search2(newState, frontier);
        if (solvedState == null) {
            Assert.warn("Couldn't solve");
            return Integer.MAX_VALUE;
        }
        solvedState.printState("Solved: Agent "+ agent().agent.number +". State for goal: " + goal);


        // TODO Remove the goals that are added above
        for (Goal g: newGoalList) {
            initCells[g.flatIdx].removeGoal();
        }
        return solvedState.g();
    }


    public AgentWithPos agent() {
        return this.agents.getFirst();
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
