import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.TreeSet;

public class AgentCBS {
    //private final AgentWithPos agentWithPos;
    private final TreeSet<AgentWithPos> agents;  // This list contains only  one agent
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] cells;


    private ArrayList<Goal> goals;
    IntOpenHashSet goalSet;
    private ArrayList<BoxWithPos> boxes;
    private int totalCost;

    State state = null;
    StaticValueKeeper staticVal = null;

    AgentCbsWrapper lastSolvedState;




    public AgentCBS(AgentWithPos agentWithPos, Cell[] initCellsWithoutGoals, Int2ObjectMap<Int2IntMap> distances) {
        this.agents = new TreeSet<>();
        this.agents.add(agentWithPos);
        this.distances = distances;


        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();
        totalCost = Integer.MAX_VALUE;

        cells = Util.duplicateCellsWithoutGoals(initCellsWithoutGoals);


    }

    public State calculateTotalCost(Goal goal, ArrayList<BoxWithPos> boxes) {
        if (this.goalSet.contains(goal.flatIdx)) {
            Assert.warn("Goal already added");
            return null;
        }

        ArrayList<Goal> newGoalList = new ArrayList<>(this.goals.size() + 1);
        newGoalList.addAll(this.goals);
        newGoalList.add(goal);

        ArrayList<BoxWithPos> newBoxList = new ArrayList<>(this.boxes.size() + boxes.size());
        newBoxList.addAll(this.boxes);
        newBoxList.addAll(boxes);

        State newState = new State(this.agents, newBoxList, newGoalList, this.cells);
        newState.printState("ToBeSolve: Agent "+ agent().agent.number +". State for goal: " + goal);

        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(newState, distances));
        State solvedState = GraphSearch.search2(newState, frontier);
        if (solvedState == null) {
            Assert.warn("Couldn't solve");
            return null;
        }
        solvedState.printState("Solved: Agent "+ agent().agent.number +". State for goal: " + goal);


        for (Goal g: newGoalList) {
            cells[g.flatIdx].removeGoal();
        }

        lastSolvedState = new AgentCbsWrapper(newBoxList, newGoalList, solvedState, new StaticValueKeeper());
        return solvedState;
    }


    public void addLastGoal() {
        for (Goal goal : lastSolvedState.goals) {
            cells[goal.flatIdx].setGoal(goal);
            goalSet.add(goal.flatIdx);
        }
        this.goals = lastSolvedState.goals;
        this.boxes = lastSolvedState.boxes;
        this.state = lastSolvedState.state;
        this.staticVal = lastSolvedState.staticVal;
        this.totalCost = lastSolvedState.state.g();

    }

    public AgentWithPos agent() {
        return this.agents.getFirst();
    }

    public int totalCost() {return totalCost;}


/*    public void addGoal(Goal goal) {
        if (Main.DEBUG) Assert.equals(goalSet.contains(goal.flatIdx), false);
        goals.add(goal);

    }*/
}


class AgentCbsWrapper {
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    final State state;
    final StaticValueKeeper staticVal;

    public AgentCbsWrapper(ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals,
                           State state, StaticValueKeeper staticVal) {

        this.boxes = boxes;
        this.goals = goals;
        this.state = state;
        this.staticVal = staticVal;
    }
}