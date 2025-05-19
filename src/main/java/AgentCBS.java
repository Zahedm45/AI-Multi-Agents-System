import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.TreeSet;


public class AgentCBS {
    //private final AgentWithPos agentWithPos;
    private final TreeSet<AgentWithPos> agentAsAList;  // This list contains only  one agent
    final Int2ObjectMap<Int2IntMap> distances;
    final Cell[] cells;

    private ArrayList<Goal> goals;
    IntOpenHashSet goalSet;
    private ArrayList<BoxWithPos> boxes;

    State rootState = null;
    State solvedState = null;
    StaticValueKeeper staticVal = null;

    private Simulation lastSim;

    IntOpenHashSet initConstraints;
    private Int2ObjectMap<IntOpenHashSet> posSet = null;
    LinkedList linkedList = null;
    boolean[] occupied = null;



    public AgentCBS(AgentWithPos agentWithPos, Cell[] initCellsWithoutGoals, Int2ObjectMap<Int2IntMap> distances, IntOpenHashSet initConstraints) {
        this.agentAsAList = new TreeSet<>();
        this.agentAsAList.add(agentWithPos);
        //this.agentWithPos = agentWithPos;
        this.distances = distances;


        goals = new ArrayList<>();
        goalSet = new IntOpenHashSet();
        boxes = new ArrayList<>();

        cells = Util.duplicateCellsWithoutGoals(initCellsWithoutGoals);


        for (AgentWithPos awp: agentAsAList) {
            initConstraints.remove(awp.flatIdx);
        }

        this.initConstraints = initConstraints;

    }

    public State calculateTotalCost(Goal goal, ArrayList<BoxWithPos> boxes) {
        if (this.goalSet.contains(goal.flatIdx)) {
            Assert.warn("Goal already added");
            return null;
        }

        this.goals.add(goal);
        int bestTotalCost = Integer.MAX_VALUE;

        Simulation bestSim = null;
        for (BoxWithPos bwp: boxes) {
            this.boxes.add(bwp);
            initConstraints.remove(bwp.flatIdx);
            Int2ObjectMap<IntOpenHashSet> constraints = new Int2ObjectOpenHashMap<>();
            constraints.put(0, initConstraints);


            State newState = new State(this.agentAsAList, this.boxes, this.goals, this.cells, constraints, 0);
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
                bestSim = new Simulation(bwp, goal, solvedState, newState, new StaticValueKeeper());
            }

            this.boxes.removeLast();
            initConstraints.add(bwp.flatIdx);
        }

        this.lastSim = bestSim;

        this.goals.removeLast();
        cells[goal.flatIdx].removeGoal();

        return this.lastSim.state;
    }


    /**
     *
     * @return Box that was chosen for the corresponding goal
     */
    public BoxWithPos addLastGoal() {
        this.boxes.add(lastSim.box);

        Goal lastSimGoal = lastSim.goal;
        this.goals.add(lastSimGoal);
        this.goalSet.add(lastSimGoal.flatIdx);
        this.cells[lastSimGoal.flatIdx].setGoal(lastSimGoal);
        this.solvedState = lastSim.state;
        this.rootState = lastSim.rootState;
        this.staticVal = lastSim.staticVal;

        linkedList = null;
        posSet = null;
        initConstraints.remove(lastSim.box.flatIdx);

        return lastSim.box;
    }



    public void addAgentGoal(Goal goal) {
        Assert.equals(goal.type, GoalType.agent);
        this.goals.add(goal);
        this.goalSet.add(goal.flatIdx);
    }


    public AgentWithPos agent() {
        //return this.agentWithPos;
        return this.agentAsAList.getFirst();
    }



    public Int2ObjectMap<IntOpenHashSet> posSet() {
        if (this.posSet == null) {
            initPosSet();
        }

        if (Main.DEBUG) Assert.equals(posSet.size() -1, solvedState.g());
        return posSet;
    }


    private void initPosSet() {
        if (occupied == null) occupied = new boolean[cells.length];

        this.posSet = new Int2ObjectOpenHashMap<>(solvedState.g() + 2);
        State s = solvedState;
        while (true) {
            int[] agentPos = s.agentPos;
            int[] boxPos = s.boxPos;
            IntOpenHashSet set = new IntOpenHashSet(agentPos.length + boxPos.length);

            for (int i = 0; i < boxPos.length; i++) {
                int flatIdx = boxPos[i];
                set.add(flatIdx);
                occupied[flatIdx] = true;
            }

            for (int i = 0; i < agentPos.length; i++) {
                int flatIdx = agentPos[i];
                set.add(flatIdx);
                occupied[flatIdx] = true;
            }

            posSet.put(s.g(), set);
            if (s.parent == null) break;
            s = s.parent;
        }

        if (Main.DEBUG) Assert.equals(s == rootState);
    }


    /*private void initPosSet() {
        this.posSet = new Int2ObjectOpenHashMap<>(solvedState.g());
        State s = solvedState;
        while (true) {
            posSet.put(s.g(), s.getAgentBoxPosSet());
            if (s.parent == null) break;
            s = s.parent;
        }

        if (Main.DEBUG) Assert.equals(s == rootState);
    }*/



    public State solve(GoalAssigner goalAssigner) {
        Int2ObjectMap<IntOpenHashSet> constraints = null;
        int largestKey = 0;
        if (staticVal != null) {
            constraints = staticVal.constraints;
            largestKey = staticVal.largestKeyInConstraints;
        }

        State stateToBeSolved = new State(this.agentAsAList, this.boxes, this.goals, this.cells, constraints, largestKey);
        stateToBeSolved.printState("ToBeSolve: Agent "+ agent().agent.number +"");
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(stateToBeSolved, distances));
        State solvedState = GraphSearch.search2(stateToBeSolved, frontier);
        if (solvedState == null) {
            Assert.warn("Couldn't solve");
            return null;
        }
        solvedState.printState("Solved: Agent "+ agent().agent.number +"");

        this.rootState = stateToBeSolved;
        this.solvedState = solvedState;
        this.staticVal = new StaticValueKeeper();
        linkedList = null;
        posSet = null;
        occupied = null;



        if (solvedState.g() > goalAssigner.largestCost) {
            goalAssigner.largestCost = solvedState.g();
        }
        return solvedState;
    }

    public void initLinkedList() {
        if (linkedList != null) {
            //Print.warn("Linked list cannot be initialized because head is not null");
            return;
        }
        linkedList = new LinkedList();
        State s = solvedState;
        while (true) {
            linkedList.prepend(s);

            if (s.parent == null) break;
            s = s.parent;
        }

        if (Main.DEBUG) {
            Assert.equals(linkedList.tail().state == solvedState);
            Assert.equals(linkedList.head().state == rootState);
        }
    }


    public void addConstraints(ConflictCells conflictResult) {
        if (staticVal.constraints == null) {
            staticVal.constraints = new Int2ObjectOpenHashMap<>();
        }

        int g = conflictResult.g;
        if (g > staticVal.largestKeyInConstraints) staticVal.largestKeyInConstraints = g;

        IntOpenHashSet set = staticVal.constraints.get(g);
        if (set == null) {
            set = new IntOpenHashSet();
            staticVal.constraints.put(g, set);
        }
        set.addAll(conflictResult.conflictingCells);
    }



    public void removeConstraints(ConflictCells conflictResult) {
        IntOpenHashSet set = staticVal.constraints.get(conflictResult.g);
        if (set != null) {
            set.removeAll(conflictResult.conflictingCells);
        }
    }


    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        AgentCBS otherAcbs = (AgentCBS) other;

        Assert.fail(this.agent().agent.number+ ", other agent: " +
                otherAcbs.agent().agent.number  +
                " Should never be called as no two agent have the same number");

        return otherAcbs.agent().agent.number == this.agent().agent.number;

    }

    @Override
    public int hashCode() {
        return agent().hashCode();
    }



    /*public void printPos() {
        System.err.format(msg + "\n");

        Node head = linkedList.head();
        State state = solvedState;
        while (head != null) {
            System.err.format("G: " + state.g + " ");
            System.err.format("Ag: " + Arrays.toString(state.agentPos) +" ");
            System.err.format("Bo: " + Arrays.toString(state.boxPos) + "\n");


         head = head.next;
        }
        System.err.format("\n");
    }*/
}






class Simulation {
    final BoxWithPos box;
    final Goal goal;
    final State state;
    final StaticValueKeeper staticVal;
    final State rootState;

    public Simulation(BoxWithPos box, Goal goal, State state, State rootState, StaticValueKeeper staticVal) {
        this.box = box;
        this.goal = goal;
        this.state = state;
        this.staticVal = staticVal;
        this.rootState = rootState;
    }
}



