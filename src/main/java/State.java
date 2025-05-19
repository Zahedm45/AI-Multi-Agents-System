import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import it.unimi.dsi.fastutil.chars.CharSet;
import it.unimi.dsi.fastutil.ints.*;

import java.util.*;

public class State {
    final int[] agentPos;   // This tells where an agent is located in cells(flattened array)
    int[] boxPos;     // This tells where a box is located in cells(flattened array)
    public final Action[] jointAction;
    public final State parent;
    private final int g;
    private int hash = -1;
    private int completedGoals = -1;
    private int heuristicVal = -1;



    /* Nothing in these variables changes except references */
    static Cell[] cells;
    static Agent[] agents;   // To access the Agent object, use the same index as agentPos
    static Box[] boxes;     // To access the Box object, use the same index as boxPos
    static Goal[] goals;
    static Goal[] boxGoals;
    static Goal[] agentGoals;
    static final Random RNG = new Random(1);
    static Int2ObjectMap<IntOpenHashSet> constraints;
    static int largestKeyInConstraints;
    static Int2ObjectMap<IntOpenHashSet> globalConstraints = new Int2ObjectOpenHashMap<>();


    /**
     * This is mainly for creating an initial state in Main.
     *
     * @param agentPos
     * @param boxPos     Position of boxes in the flattened array. Variables boxPos and boxes must contain the same
     *                   boxes in the same order.
     * @param cells
     * @param agents
     * @param boxes
     * @param goals
     * @param boxGoals
     * @param agentGoals
     */
    public State(int[] agentPos, int[] boxPos, Cell[] cells, Agent[] agents,
                 Box[] boxes, Goal[] goals, Goal[] boxGoals, Goal[] agentGoals) {

        this.agentPos = agentPos;
        this.boxPos = boxPos;

        this.parent = null;
        this.g = 0;
        this.jointAction = null;

        // static values
        State.cells = cells;
        State.agents = agents;
        State.boxes = boxes;
        State.goals = goals;
        State.boxGoals = boxGoals;
        State.agentGoals = agentGoals;
        State.constraints = new Int2ObjectOpenHashMap<>();


        // TODO double check if boxes in variables 'boxes' and boxPos are in the same order.
        // TODO also do for agents and agentPos
    }


    /**
     * This for creating an instance of State, without the static values. But must be set those
     * values separately before running any algorithm on this state.
     *
     * @param agentPos
     * @param boxPos
     */
    public State(int[] agentPos, int[] boxPos) {
        this.agentPos = agentPos;
        this.boxPos = boxPos;
        this.parent = null;
        this.g = 0;
        this.jointAction = null;
    }

    /**
     * For deep copy (for test purpose)
     *
     * @param state
     */
    public State(State state) {
        this.agentPos = new int[state.agentPos.length];
        System.arraycopy(state.agentPos, 0, this.agentPos, 0, state.agentPos.length);
        this.boxPos = new int[state.boxPos.length];
        System.arraycopy(state.boxPos, 0, this.boxPos, 0, state.boxPos.length);
        if (state.jointAction == null) this.jointAction = null;
        else {
            this.jointAction = Arrays.copyOf(state.jointAction, state.jointAction.length);
        }
        this.parent = state;
        this.g = state.g;
    }

    /**
     * This will be use for creating successor states.
     *
     * @param parent
     * @param jointAction
     */
    public State(State parent, Action[] jointAction) {

        this.agentPos = new int[parent.agentPos.length];
        System.arraycopy(parent.agentPos, 0, this.agentPos, 0, parent.agentPos.length);
        this.boxPos = new int[parent.boxPos.length];
        System.arraycopy(parent.boxPos, 0, this.boxPos, 0, parent.boxPos.length);
        this.jointAction = Arrays.copyOf(jointAction, jointAction.length);
        this.parent = parent;
        this.g = parent.g + 1;

        int agentCurrPosFlatIdx;
        int[] unflattenedIdx;
        int agentCurrRow;
        int agentCurrCol;
        int agentDestRow;
        int agentDestCol;
        int agentDestFlatIdx;
        int boxDestRow;
        int boxDestCol;
        for (int i = 0; i < jointAction.length; i++) {
            Action action = jointAction[i];
            if (action.type == ActionType.NoOp) continue;
            agentCurrPosFlatIdx = this.agentPos[i];
            unflattenedIdx = Util.unflattenedIdx(agentCurrPosFlatIdx);
            agentCurrRow = unflattenedIdx[0];
            agentCurrCol = unflattenedIdx[1];

            agentDestRow = agentCurrRow + action.agentRowDelta;
            agentDestCol = agentCurrCol + action.agentColDelta;
            agentDestFlatIdx = Util.flattenedIdx(agentDestRow, agentDestCol);
            // Move
            if (action.type == ActionType.Move) {
                this.agentPos[i] = agentDestFlatIdx;
                continue;
            }

            // Push: agentCurPos, agentDest, boxDest
            // Pull: agentCurPos, agentDest, boxCurrPos

            // Push
            if (action.type == ActionType.Push) {
                this.agentPos[i] = agentDestFlatIdx;

                boxDestRow = agentDestRow + action.boxRowDelta;
                boxDestCol = agentDestCol + action.boxColDelta;
                int boxDestFlatIdx = Util.flattenedIdx(boxDestRow, boxDestCol);
                int boxIdx = boxIndexAt(agentDestFlatIdx);
                if (boxIdx < 0)
                    Assert.fail("Push: no box in front of agent " + i);
                this.boxPos[boxIdx] = boxDestFlatIdx;
                continue;
            }

            if (action.type == ActionType.Pull) {
                this.agentPos[i] = agentDestFlatIdx;

                int boxCurrRow = agentCurrRow - action.boxRowDelta;
                int boxCurrCol = agentCurrCol - action.boxColDelta;
                int boxCurrPosFlat = Util.flattenedIdx(boxCurrRow, boxCurrCol);
                int boxIdx = boxIndexAt(boxCurrPosFlat);
                if (boxIdx < 0) Assert.fail("Pull: no box to pull for agent " + i);

                this.boxPos[boxIdx] = agentCurrPosFlatIdx;
            }

        }

        if (Main.DEBUG) {
            Test.agentsBoxesSyncCheck(this, agentPos, boxPos, State.agents, State.boxes, State.cells);
            //Test2.agentBlockingTest(this, State.cells);
        }
    }


    /**
     * Only walls are required to sat in the cells.
     * Static values is not needed to be sat separately.
     * @param agentsWithPos
     * @param boxesWithPos
     * @param goalList
     * @param cells
     */
    public State(TreeSet<AgentWithPos> agentsWithPos, ArrayList<BoxWithPos> boxesWithPos,
                 ArrayList<Goal> goalList, Cell[] cells, Int2ObjectMap<IntOpenHashSet> constraints,
                 int largestKey
                 ) {

        int[] agentPos = new int[agentsWithPos.size()];
        Agent[] agents = new Agent[agentsWithPos.size()];
        int i = 0;
        for (AgentWithPos awp : agentsWithPos) {
            agents[i] = awp.agent;
            agentPos[i] = awp.flatIdx;
            i++;
            if (Main.DEBUG) Assert.equals(cells[awp.flatIdx].isWall(), false);
        }
        this.agentPos = agentPos;


        i = 0;
        int[] boxPos = new int[boxesWithPos.size()];
        Box[] boxes = new Box[boxesWithPos.size()];
        for (BoxWithPos bwp : boxesWithPos) {
            boxes[i] = bwp.box;
            boxPos[i] = bwp.flatIdx;
            i++;
            if (Main.DEBUG) Assert.equals(cells[bwp.flatIdx].isWall(), false);
        }
        this.boxPos = boxPos;



        i = 0;
        ArrayList<Goal> agentGoals = new ArrayList<>(goalList.size());
        ArrayList<Goal> boxGoals = new ArrayList<>(goalList.size());
        Goal[] goals = new Goal[goalList.size()];
        for (Goal goal : goalList) {
            Cell cell = cells[goal.flatIdx];
            if (Main.DEBUG) Assert.equals(cell.isWall(), false);
            cell.setGoal(goal);
            goals[i] = goal;
            if (goal.type == GoalType.agent) agentGoals.add(goal);
            else if (goal.type == GoalType.box) boxGoals.add(goal);
            else Assert.fail("Goals with not known type.");
            i++;
        }

        State.agents = agents;
        State.boxes = boxes;
        State.goals = goals;
        State.agentGoals = agentGoals.toArray(new Goal[0]);
        State.boxGoals = boxGoals.toArray(new Goal[0]);
        State.cells = cells;
        State.RNG.setSeed(1);
        //State.constrains = new Int2ObjectOpenHashMap<>();
        State.constraints = constraints;
        State.largestKeyInConstraints = largestKey;

        this.jointAction = null;
        this.parent = null;
        this.g = 0;
    }





    public Box boxByCellIdx(int index) {
        for (int i = 0; i < boxPos.length; i++) {
            if (boxPos[i] == index) {
                return State.boxes[i];
            }
        }
        return null;
    }

    public Agent agentByCellIdx(int index) {
        for (int i = 0; i < agentPos.length; i++) {
            if (agentPos[i] == index) return State.agents[i];
        }
        return null;
    }

    public BitSet agentSet() {
        BitSet agentsSet = new BitSet();
        Agent[] agents = State.agents;
        for (int i = 0; i < agentPos.length; i++) {
            agentsSet.set(agents[i].number);
        }
        return agentsSet;
    }


    public void setHash(int hash) {
        this.hash = hash;
    }

    /**
     * index of the box currently standing on cellIdx,
     * or –1 when no box is on that cell
     */
    private int boxIndexAt(int cellIdx) {
        for (int b = 0; b < this.boxPos.length; b++)
            if (this.boxPos[b] == cellIdx) return b;
        return -1;
    }

    public Action[][] extractPlan() {
        Action[][] plan = new Action[this.g][];
        State state = this;
        while (state.jointAction != null) {
            plan[state.g - 1] = state.jointAction;
            state = state.parent;
        }
        return plan;
    }


    public void  printPos(String msg) {
        System.err.format(msg + "\n");
        State state = this;
        while (state != null) {
            System.err.format("G: " + state.g + " ");
            System.err.format("Ag: " + Arrays.toString(state.agentPos) +" ");
            System.err.format("Bo: " + Arrays.toString(state.boxPos) + "\n");


            state = state.parent;
        }
        System.err.format("\n");
    }


    public IntOpenHashSet getAgentBoxPosSet() {
        IntOpenHashSet set = new IntOpenHashSet(agentPos.length + boxPos.length);
        for (int i = 0; i < boxPos.length; i++) {
            set.add(boxPos[i]);
        }

        for (int i = 0; i < agentPos.length; i++) {
            set.add(agentPos[i]);
        }
        return set;
    }

    public int numCompletedGoals() {
        int counter = 0;
        for (int i = 0; i < this.agentPos.length; i++) {
            Goal goal = State.cells[this.agentPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.agent && goal.name == State.agents[i].numChar) {
                    counter++;
                }
            }
        }

        for (int i = 0; i < this.boxPos.length; i++) {
            Goal goal = State.cells[this.boxPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.box && goal.name == State.boxes[i].name) {
                    counter++;
                }
            }
        }

        return counter;
    }


    public boolean isGoalState() {
        if (g < State.largestKeyInConstraints) return false;

        int counter = 0;
        for (int i = 0; i < this.agentPos.length; i++) {
            Goal goal = State.cells[this.agentPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.agent && goal.name == State.agents[i].numChar) {
                    counter++;
                }
            }
        }

        for (int i = 0; i < this.boxPos.length; i++) {
            Goal goal = State.cells[this.boxPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.box && goal.name == State.boxes[i].name) {
                    counter++;
                }
            }
        }

        completedGoals = counter;
        return counter == State.goals.length;
    }


    public int heuristicVal(Heuristic heuristic) {
        if (heuristicVal == -1) {
            heuristicVal = heuristic.f(this);
        }
        return heuristicVal;
    }


    public boolean betterThan(State other, Heuristic heuristic) {
        Assert.fail("Don't use it");
        for (Goal goal :State.goals) {

        }

        int myGoals = this.completedGoals();
        int otherGoals = other.completedGoals();
        if (myGoals != otherGoals) {
            return myGoals > otherGoals;

        }
        else if (this.g != other.g) return this.g < other.g;
        else return this.heuristicVal(heuristic) < other.heuristicVal(heuristic);
    }



    public int completedGoals() {
        if (completedGoals == -1) {
            completedGoals = numCompletedGoals();
        }
        return completedGoals;
    }

    public IntOpenHashSet completedGoalSet() {
        Goal[] goals = State.goals;
        IntOpenHashSet completedGoalSet = new IntOpenHashSet(goals.length);

        for (int i = 0; i < this.agentPos.length; i++) {
            Goal goal = State.cells[this.agentPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.agent && goal.name == State.agents[i].numChar) {
                    if (Main.DEBUG) {
                        Assert.equals(goal.flatIdx == this.agentPos[i] );
                    }

                    completedGoalSet.add(goal.flatIdx);
                }
            }
        }

        for (int i = 0; i < this.boxPos.length; i++) {
            Goal goal = State.cells[this.boxPos[i]].goal();
            if (goal != null) {
                if (goal.type == GoalType.box && goal.name == State.boxes[i].name) {
                    if (Main.DEBUG) {
                        Assert.equals(goal.flatIdx == this.boxPos[i] );
                    }
                    completedGoalSet.add(goal.flatIdx);
                }
            }
        }
        return completedGoalSet;
    }

    public int g() {
        return this.g;
    }

    public ArrayList<State> getExpandedStates() {
        BitSet agentBoxPosSet = new BitSet(boxPos.length + agentPos.length);

        // With a cell position, if there is an agent, can be accesses the agent obj.
        Int2ObjectOpenHashMap<Agent> agentMap = new Int2ObjectOpenHashMap<>(agentPos.length);
        // This set is to check if a cell has an agent
        BitSet agentPosSet = new BitSet(agentPos.length);
        for (int i = 0; i < agentPos.length; i++) {
            int flattenedArrayIdx = agentPos[i];
            agentPosSet.set(flattenedArrayIdx);
            Agent agent = State.agents[i];
            agentMap.put(flattenedArrayIdx, agent);
            agentBoxPosSet.set(flattenedArrayIdx);
        }

        // With a cell position, if there is a box, can be accesses the box obj.
        Int2ObjectOpenHashMap<Box> boxMap = new Int2ObjectOpenHashMap<>(boxPos.length);
        BitSet boxPosSet = new BitSet(boxPos.length);
        for (int i = 0; i < boxPos.length; i++) {
            int flattenedArrayIdx = boxPos[i];
            boxPosSet.set(flattenedArrayIdx);
            Box box = State.boxes[i];
            boxMap.put(flattenedArrayIdx, box);
            agentBoxPosSet.set(flattenedArrayIdx);
        }


        int agentLen = this.agentPos.length;
        Action[] allActions = Action.values();
        int numActions = allActions.length;

        // Determine list of applicable actions for each individual agent.
        Action[][] applicableActions = new Action[agentLen][];

        for (int agentIdx = 0; agentIdx < agentLen; agentIdx++) {
            ArrayList<Action> agentActions = new ArrayList<>(numActions);
            for (Action action : allActions) {
                if (isApplicable(agentIdx, action, agentBoxPosSet, agentMap, boxMap)) {
                    agentActions.add(action);
                }
            }

            applicableActions[agentIdx] = agentActions.toArray(new Action[0]);
        }


        // Iterate over joint actions, check conflict and generate child states.
        Action[] jointAction = new Action[agentLen];
        int[] actionsPermutation = new int[agentLen];
        ArrayList<State> expandedStates = new ArrayList<>();

        while (true) {
            for (int i = 0; i < agentLen; ++i) {
                jointAction[i] = applicableActions[i][actionsPermutation[i]];
            }

            if (!this.isConflicting(jointAction)) {
                expandedStates.add(new State(this, jointAction));
            }

            // Advance permutation
            boolean done = false;
            for (int agent = 0; agent < agentLen; ++agent) {
                if (actionsPermutation[agent] < applicableActions[agent].length - 1) {
                    ++actionsPermutation[agent];
                    break;
                } else {
                    actionsPermutation[agent] = 0;
                    if (agent == agentLen - 1) {
                        done = true;
                    }
                }
            }
            // Last permutation?
            if (done) {
                break;
            }
        }

        // TODO consider avoiding the shuffling.
        Collections.shuffle(expandedStates, State.RNG);
        return expandedStates;
    }





    public Boolean isApplicable(int agentIdx,
                                Action action,
                                BitSet agentBoxPosSet,
                                Int2ObjectOpenHashMap<Agent> agentMap,
                                Int2ObjectOpenHashMap<Box> boxMap
    ) {

        int agentCurFlatIdx = agentPos[agentIdx];
        //int agentPrevPos = parent.agentPos[agentIdx];
        int[] unflattenedIdx = Util.unflattenedIdx(agentCurFlatIdx);
        int agentCurrRow = unflattenedIdx[0];
        int agentCurrCol = unflattenedIdx[1];
        Agent agent = State.agents[agentIdx];
        int agentDestRow;
        int agentDestCol;
        int boxCurrRow;
        int boxCurrCol;
        int boxDestRow;
        int boxDestCol;
        int nextTime = g + 1;

        if (action.type == ActionType.NoOp) {
            return isAllowedCellInConstraints(agentCurFlatIdx, nextTime, agentCurFlatIdx);
        }

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;
        int agentDestFlatIdx = Util.flattenedIdx(agentDestRow, agentDestCol);

        if (action.type == ActionType.Move) {
            Cell destCell = State.cells[agentDestFlatIdx];
            if (!destCell.isWall() && !agentBoxPosSet.get(agentDestFlatIdx)) {
                return isAllowedCellInConstraints(agentDestFlatIdx, nextTime, agentCurFlatIdx);
            }
        }


        if (action.type == ActionType.Push) {
            boxCurrRow = agentDestRow;
            boxCurrCol = agentDestCol;
            int boxCurrFlatIdx = Util.flattenedIdx(boxCurrRow, boxCurrCol);
            Box box = boxMap.get(boxCurrFlatIdx);
            if (box == null || box.color != agent.color) {
                return false;
            }


            boxDestRow = boxCurrRow + action.boxRowDelta;
            boxDestCol = boxCurrCol + action.boxColDelta;
            int boxDestFlatIdx = Util.flattenedIdx(boxDestRow, boxDestCol);
            if (State.cells[boxDestFlatIdx].isWall()) return false;
            if (!agentBoxPosSet.get(boxDestFlatIdx)) {
                return isAllowedCellInConstraints(boxDestFlatIdx, nextTime, boxCurrFlatIdx) &&
                        isAllowedCellInConstraints(agentDestFlatIdx, nextTime, agentCurFlatIdx);
            }

        }

        if (action.type == ActionType.Pull) {
            Cell destCell = State.cells[agentDestFlatIdx];
            if (destCell.isWall()) return false;
            if (agentBoxPosSet.get(agentDestFlatIdx)) return false;


            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            int boxCurrFlattenedIdx = Util.flattenedIdx(boxCurrRow, boxCurrCol);
            Box box = boxMap.get(boxCurrFlattenedIdx);

            if (box != null) {
                if (box.color == agent.color) {
                    return isAllowedCellInConstraints(agentCurFlatIdx, nextTime, boxCurrFlattenedIdx) &&
                            isAllowedCellInConstraints(agentDestFlatIdx, nextTime, agentCurFlatIdx);
                }
            }

        }
        return false;
    }




    private boolean isConflicting(Action[] jointAction) {
        int agentCurrPosFlattenedIdx;
        int[] unflattenedIdx;
        int agentCurrRow;
        int agentCurrCol;
        int agentDestRow;
        int agentDestCol;
        int agentDestFlattenedIdx;

        BitSet set = new BitSet(jointAction.length * agentPos.length);
        for (int i = 0; i < jointAction.length; i++) {
            Action action = jointAction[i];
            agentCurrPosFlattenedIdx = agentPos[i];
            unflattenedIdx = Util.unflattenedIdx(agentCurrPosFlattenedIdx);
            agentCurrRow = unflattenedIdx[0];
            agentCurrCol = unflattenedIdx[1];
            agentDestRow = agentCurrRow + action.agentRowDelta;
            agentDestCol = agentCurrCol + action.agentColDelta;
            agentDestFlattenedIdx = Util.flattenedIdx(agentDestRow, agentDestCol);

            // Push: agentCurPos, agentDest, boxDest
            // Pull: agentCurPos, agentDest, boxCurrPos

            switch (action.type) {
                case NoOp:
                    if (set.get(agentCurrPosFlattenedIdx)) return true;
                    set.set(agentCurrPosFlattenedIdx);
                    break;
                case Move:
                    if (!set.get(agentDestFlattenedIdx)) {
                        set.set(agentDestFlattenedIdx);
                    } else return true;
                    break;

                case Push:
                    int boxDestRow = agentDestRow + action.boxRowDelta;
                    int boxDestCol = agentDestCol + action.boxColDelta;
                    int boxDestFlattenedIdx = Util.flattenedIdx(boxDestRow, boxDestCol);

                    if (!set.get(agentCurrPosFlattenedIdx) &&
                            !set.get(agentDestFlattenedIdx) &&
                            !set.get(boxDestFlattenedIdx)) {
                        set.set(agentCurrPosFlattenedIdx);
                        set.set(agentDestFlattenedIdx);
                        set.set(boxDestFlattenedIdx);
                    } else return true;
                    break;

                case Pull:
                    int boxCurrRow = agentCurrRow - action.boxRowDelta;
                    int boxCurrCol = agentCurrCol - action.boxColDelta;
                    int boxCurrPosFlattenedIdx = Util.flattenedIdx(boxCurrRow, boxCurrCol);
                    if (!set.get(agentCurrPosFlattenedIdx) &&
                            !set.get(agentDestFlattenedIdx) &&
                            !set.get(boxCurrPosFlattenedIdx)) {
                        set.set(agentCurrPosFlattenedIdx);
                        set.set(agentDestFlattenedIdx);
                        set.set(boxCurrPosFlattenedIdx);

                    } else return true;
            }
        }

        return false;
    }


    private boolean isAllowedInConstraints(State state) {
        throw new NotImplementedException();
    }


/*    private boolean isAllowedInGlobalCons(int flatIdx, int time) {
        Int2ObjectMap<IntOpenHashSet> constraints = State.globalConstraints;
        if (constraints.isEmpty()) return true;

        IntOpenHashSet finalPosSet = constraints.get(-1);
        if (finalPosSet != null && finalPosSet.contains(flatIdx)) return false;

        IntOpenHashSet inner = constraints.get(time);
        if (inner == null || inner.isEmpty()) return true;


        return !inner.contains(flatIdx);
    }*/

    private boolean isAllowedInGlobalCons(int flatIdx, int time, int prevIdx) {
        if (time < 0) Assert.fail("G = 0");
        Int2ObjectMap<IntOpenHashSet> constraints = State.globalConstraints;
        if (constraints.isEmpty()) return true;

        // Terminal position constraints (agent's goal cell stays reserved)
        IntOpenHashSet finalPosSet = constraints.get(-1);
        if (finalPosSet != null && finalPosSet.contains(flatIdx)) return false;

        // Is any other finalized agent going to occupy my targeted cell?
        IntOpenHashSet nextPosSet = constraints.get(time + 1);
        if (nextPosSet != null && nextPosSet.contains(flatIdx)) return false;




        // Vertex conflict: someone is in the same cell at the same time
        IntOpenHashSet inner = constraints.get(time);
        if (inner != null && inner.contains(flatIdx)) return false;


        IntOpenHashSet prevPos = constraints.get(time - 1);
        if (prevPos != null && prevPos.contains(flatIdx)) return false;

        // Edge conflict: someone moves from flatIdx to prevIdx at this time
        IntOpenHashSet prevTimeSet = constraints.get(time - 1);
        if (prevTimeSet != null && prevTimeSet.contains(flatIdx)) {
            IntOpenHashSet currTimeSet = constraints.get(time);
            if (currTimeSet != null && currTimeSet.contains(prevIdx)) {
                return false;
            }
        }

        return true;
    }



    private boolean isAllowedCellInConstraints(int flatIdx, int time, int prevFlatIdx) {
        if (!isAllowedInGlobalCons(flatIdx, time, prevFlatIdx)) return false;

        Int2ObjectMap<IntOpenHashSet> constraints = State.constraints;
        if (constraints == null || constraints.isEmpty()) return true;
        IntOpenHashSet inner = constraints.get(time);
        if (inner == null || inner.isEmpty()) return true;
        return !inner.contains(flatIdx);
    }


    public void printState(String msg) {
        if (!Main.DEBUG) return;
        Print.logState(this, State.cells, State.agents, State.boxes, msg);
       /* StringBuilder str = new StringBuilder();
        str.append("\n");
        if (!msg.isEmpty() && !msg.isBlank()) {
            str.append(msg).append("\n  ");
        }


        // Print column headers
        for (int col = 0; col < Main.numCols; col++) {
            str.append(col % 10);
        }
        str.append("\n");

        for (int idx = 0; idx < State.cells.length; idx++) {
            int[] rowCol = Util.unflattenedIdx(idx);
            int row = rowCol[0];
            int col = rowCol[1];

            if (col == 0) {
                str.append(row % 10).append(" ");
            }


            Agent agent = agentByCellIdx(idx);
            Box box = boxByCellIdx(idx);
            Cell cell = State.cells[idx];
            if (cell != null) {
                if (cell.goal() != null && box == null && agent == null) {
                    str.append("\033[33m").append(cell.goal().name).append("\033[0m");
                } else if (cell.isWall()) {
                    str.append("+");
                }
            }


            if (agent != null && box != null) {
                Assert.fail("Agent and box in one cell " + row + ", " + col);
            }

            if (agent != null) {
                str.append(agent.number);
            } else if (box != null) {

                str.append(box.name);

            } else if (cell == null) {
                str.append(" ");

            } else if (!cell.isWall() && cell.goal() == null) str.append(" ");


            // After last column, add newline
            if ((idx + 1) % Main.numCols == 0) {
                str.append("\n");
            }
        }

        str.append("\n");
        //System.err.format(str.toString());
        Print.print(str.toString());*/
    }


    @Override
    public int hashCode() {
        if (hash != -1) {
            return hash;
        }

        int result = 31;
        for (int i = 0; i < agentPos.length; i++) {
            result = 31 * result + agentPos[i];
        }

        for (int i = 0; i < boxPos.length; i++) {
            result = 31 * result + boxPos[i];
        }

        if (State.constraints != null) {
           result = 31 * result + g;
        }

        return hash = result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        State other = (State) obj;
        return this.g == other.g &&
                Arrays.equals(agentPos, other.agentPos) &&
                Arrays.equals(boxPos, other.boxPos);
    }




    /* -------------------------------------- Static methods --------------------------------------    */

    static void setStaticValues(StaticValueKeeper values) {
        State.cells = values.cells;
        State.agents = values.agents;
        State.boxes = values.boxes;
        State.goals = values.goals;
        State.boxGoals = values.boxGoals;
        State.agentGoals = values.agentGoals;
        State.constraints = values.constraints;
        State.largestKeyInConstraints = values.largestKeyInConstraints;
    }



    public static EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor(State state, Box[] boxes) {
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = new EnumMap<>(Color.class);
        int[] boxPos = state.boxPos;
        if (boxes.length != boxPos.length) {
            Assert.fail("boxes and boxPos must have the same length");
        }

        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            Box box = boxes[i];
            BoxWithPos boxWithPos = new BoxWithPos(box, flatIdx);
            boxesByColor.computeIfAbsent(box.color, k -> new ArrayList<>()).add(boxWithPos);
        }
        return boxesByColor;
    }


    public static Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName(State state, Box[] boxes) {
        int[] boxPos = state.boxPos;
        if (boxes.length != boxPos.length) {
            Assert.fail("Boxes and boxPos are not the same size.");
        }
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = new Char2ObjectOpenHashMap<>(boxes.length);
        for (int i = 0; i < boxes.length; i++) {
            int flatIdx = boxPos[i];
            Box box = boxes[i];
            BoxWithPos boxWithPos = new BoxWithPos(box, flatIdx);
            boxesByName.computeIfAbsent(box.name, k -> new ArrayList<>()).add(boxWithPos);
        }

        return boxesByName;
    }


    public static BoxByColorAndName boxesByColorAndName(State state, Box[] boxes) {
        int[] boxPos = state.boxPos;
        if (boxes.length != boxPos.length) {
            Assert.fail("Boxes and boxPos are not the same size.");
        }
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = new EnumMap<>(Color.class);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = new Char2ObjectOpenHashMap<>(boxes.length);
        for (int i = 0; i < boxes.length; i++) {
            int flatIdx = boxPos[i];
            Box box = boxes[i];
            BoxWithPos boxWithPos = new BoxWithPos(box, flatIdx);
            boxesByColor.computeIfAbsent(box.color, k -> new ArrayList<>()).add(boxWithPos);
            boxesByName.computeIfAbsent(box.name, k -> new ArrayList<>()).add(boxWithPos);

        }
        return new BoxByColorAndName(boxesByColor, boxesByName);
    }


    public static EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor(State state, Agent[] agents) {
        int[] agentPos = state.agentPos;
        if (agents.length != agentPos.length) {
            Assert.fail("agents and agentPos are not the same size.");
        }

        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = new EnumMap<>(Color.class);
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            Agent agent = agents[i];
            AgentWithPos agentWithPos = new AgentWithPos(agent, flatIdx);
            agentsByColor.computeIfAbsent(agent.color, k -> new TreeSet<>()).add(agentWithPos);
        }

        return agentsByColor;
    }


    public static AgentsAndBoxesWithoutGoal boxesWithoutGoal(State state, Box[] boxes, Agent[] agents, Goal[] goals) {
        Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx = new Int2ObjectOpenHashMap<>(boxes.length);

        CharSet goalSet = new CharOpenHashSet();
        for (int i = 0; i < goals.length; i++) {
            goalSet.add(goals[i].name);
        }

        ArrayList<BoxWithPos> boxWithPos = new ArrayList<>();
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = new Int2ObjectOpenHashMap<>(8);
        int[] boxPos = state.boxPos;
        for (int i = 0; i < boxes.length; i++) {
            int flatIdx = boxPos[i];
            Box box = boxes[i];
            BoxWithPos b = new BoxWithPos(box, flatIdx);
            if (!goalSet.contains(box.name)) {
                boxesWithoutGoal.put(b.box.hash, b);
            }
            boxesByFlatIdx.put(flatIdx, b);
            boxWithPos.add(b);
        }

        TreeSet<AgentWithPos> agentWithPosList = new TreeSet<>();
        Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx = new Int2ObjectOpenHashMap<>(agents.length);
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = new Char2ObjectOpenHashMap<>(agents.length);
        TreeSet<AgentWithPos> agentsWithoutGoal = new TreeSet<>();
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            int flatIdx = state.agentPos[i];
            AgentWithPos agentWithPos = new AgentWithPos(agent, flatIdx);
            if (!goalSet.contains(agent.numChar)) {
                agentsWithoutGoal.add(agentWithPos);
            }
            agentByName.put(agent.numChar, agentWithPos);
            agentsByFlatIdx.put(flatIdx, agentWithPos);
            agentWithPosList.add(agentWithPos);
        }

        return new AgentsAndBoxesWithoutGoal(boxesWithoutGoal, agentsWithoutGoal, agentByName, agentsByFlatIdx, boxesByFlatIdx, agentWithPosList, boxWithPos);
    }


    public static EnumMap<Color, ArrayList<Goal>> goalsByColor(Goal[] goals, Agent[] agents, Box[] boxes) {
        Char2ObjectOpenHashMap<Color> colorMap = new Char2ObjectOpenHashMap<>(Color.values().length);
        for (Agent agent: agents) {
            colorMap.put(agent.numChar, agent.color);
        }

        for (Box box: boxes) { colorMap.put(box.name, box.color); }


        EnumMap<Color, ArrayList<Goal>> goalsByColor = new EnumMap<>(Color.class);
        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            Color color = colorMap.get(goal.name);
            if (Main.DEBUG) Assert.equals(color != null);
            goalsByColor.computeIfAbsent(color, k -> new ArrayList<>()).add(goal);
        }

        return goalsByColor;
    }



    public static TreeSet<AgentWithPos> agentsWithPos(int[] agentPos, Agent[] agents) {
        TreeSet<AgentWithPos> agentWithPos = new TreeSet<>();
        for (int i = 0; i < agentPos.length; i++) {
            agentWithPos.add(new AgentWithPos(agents[i], agentPos[i]));
        }

        return agentWithPos;
    }



    public static Int2ObjectOpenHashMap<Agent> agentsByPosIdx(State state, Agent[] agents) {
        int[] agentPos = state.agentPos;
        Int2ObjectOpenHashMap<Agent> agentsToReturn = new Int2ObjectOpenHashMap<>(agentPos.length);
        for (int i = 0; i < agentPos.length; i++) {
            agentsToReturn.put(agentPos[i], agents[i]);
        }
        return agentsToReturn;
    }


    public static Int2ObjectOpenHashMap<Box> boxesPosByIdx(State state, Box[] boxes) {
        int[] boxPos = state.boxPos;
        Int2ObjectOpenHashMap<Box> boxesToReturn = new Int2ObjectOpenHashMap<>(boxPos.length);
        for (int i = 0; i < boxPos.length; i++) {
            boxesToReturn.put(boxPos[i], boxes[i]);
        }
        return boxesToReturn;
    }


}

class StaticValueKeeper {
    final Cell[] cells;
    final Agent[] agents;
    final Box[] boxes;
    final Goal[] goals;
    final Goal[] boxGoals;
    final Goal[] agentGoals;
    Int2ObjectMap<IntOpenHashSet> constraints;
    int largestKeyInConstraints;

/*    public StaticValueKeeper(Cell[] cells, Agent[] agents, Box[] boxes, Goal[] goals, Goal[] boxGoals,
                             Goal[] agentGoals, ) {
        this.cells = cells;
        this.agents = agents;
        this.boxes = boxes;
        this.goals = goals;
        this.boxGoals = boxGoals;
        this.agentGoals = agentGoals;

    }*/


    public StaticValueKeeper() {
        this.cells = State.cells;
        this.agents = State.agents;
        this.boxes = State.boxes;
        this.goals = State.goals;
        this.boxGoals = State.boxGoals;
        this.agentGoals = State.agentGoals;
        this.constraints = State.constraints;
        this.largestKeyInConstraints = State.largestKeyInConstraints;

    }


}


class StateVal {
    final BoxByColorAndName obj1;
    final Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName;
    final EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor;
    final EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor;
    final AgentsAndBoxesWithoutGoal obj2;
    final Char2ObjectOpenHashMap<AgentWithPos> agentByName;
    final Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal;
    final TreeSet<AgentWithPos> agentsWithoutGoal;
    final Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx;
    final Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx;
    final TreeSet<AgentWithPos> agentsWithPos;
    final ArrayList<BoxWithPos> boxesWithPos;
    final EnumMap<Color, ArrayList<Goal>> goalsByColor;
    final ArrayList<BoxWithPos> boxesWithoutAgents;

    public StateVal(State state) {
        obj1 = State.boxesByColorAndName(state, State.boxes);
        boxesByName = obj1.boxesByName;
        boxesByColor = obj1.boxesByColor;
        agentsByColor = State.agentsByColor(state, State.agents);
        obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        agentByName = obj2.agentByName;
        boxesWithoutGoal = obj2.boxesWithoutGoal;
        agentsWithoutGoal = obj2.agentsWithoutGoal;
        agentsByFlatIdx = obj2.agentsByFlatIdx;
        boxesByFlatIdx = obj2.boxesByFlatIdx;
        agentsWithPos = obj2.agentWithPos;
        boxesWithPos = obj2.boxWithPos;
        this.goalsByColor = State.goalsByColor(State.goals, State.agents, State.boxes);


        this.boxesWithoutAgents = new ArrayList<>();
        boxesByColor.forEach((color, boxes) -> {
            TreeSet<AgentWithPos> agents = agentsByColor.get(color);
            if (agents == null || agents.isEmpty()) {
                boxesWithoutAgents.addAll(boxes);
            }
        });
    }





}