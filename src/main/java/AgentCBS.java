import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.TreeSet;


public class AgentCBS {
    private final AgentWithPos agentWithPos;
    private final TreeSet<AgentWithPos> agentAsAList;  // This list contains only  one agent
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] cells;

    private ArrayList<Goal> goals;
    IntOpenHashSet goalSet;
    private ArrayList<BoxWithPos> boxes;

    State state = null;
    StaticValueKeeper staticVal = null;

    Simulation lastSim;




    public AgentCBS(AgentWithPos agentWithPos, Cell[] initCellsWithoutGoals, Int2ObjectMap<Int2IntMap> distances) {
        this.agentAsAList = new TreeSet<>();
        this.agentAsAList.add(agentWithPos);
        this.agentWithPos = agentWithPos;
        this.distances = distances;


        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();

        cells = Util.duplicateCellsWithoutGoals(initCellsWithoutGoals);


    }

    public State calculateTotalCost(Goal goal, ArrayList<BoxWithPos> boxes) {
        if (this.goalSet.contains(goal.flatIdx)) {
            Assert.warn("Goal already added");
            return null;
        }

        this.goals.add(goal);
        int bestTotalCost = Integer.MAX_VALUE;
/*        BoxWithPos bestBox = null;
        State bestSolvedState = null;*/
        Simulation bestSim = null;
        for (BoxWithPos bwp: boxes) {
            this.boxes.add(bwp);
            State newState = new State(this.agentAsAList, this.boxes, this.goals, this.cells);
            newState.printState("ToBeSolve: Agent "+ agent().agent.number +". State for goal: " + goal);
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(newState, distances));
            State solvedState = GraphSearch.search2(newState, frontier);

            if (solvedState == null) {
                Assert.warn("Couldn't solve");
                return null;
            }
            solvedState.printState("Solved: Agent "+ agent().agent.number +". State for goal: " + goal);

            if (solvedState.g() < bestTotalCost) {
                bestTotalCost = solvedState.g();
                bestSim = new Simulation(bwp, goal, solvedState, new StaticValueKeeper());
            }

            this.boxes.removeLast();
        }

        this.lastSim = bestSim;

        this.goals.removeLast();
        cells[goal.flatIdx].removeGoal();

        return bestSim.state;
    }


    public void addLastGoal() {
        this.boxes.add(lastSim.box);

        Goal lastSimGoal = lastSim.goal;
        this.goals.add(lastSimGoal);
        this.cells[lastSimGoal.flatIdx].setGoal(lastSimGoal);
        this.state = lastSim.state;
        this.staticVal = lastSim.staticVal;
    }

    public AgentWithPos agent() {
        return this.agentWithPos;
    }


}


class Simulation {
    final BoxWithPos box;
    final Goal goal;
    final State state;
    final StaticValueKeeper staticVal;

    public Simulation(BoxWithPos box, Goal goal, State state, StaticValueKeeper staticVal) {
        this.box = box;
        this.goal = goal;
        this.state = state;
        this.staticVal = staticVal;
    }
}
