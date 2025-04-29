import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Map;
import java.util.Random;

public class State {
    final int[] agentPos;   // This tells where an agent is located in cells(flattened array)
    final int[] boxPos;     // This tells where a box is located in cells(flattened array)
    public final ApplicableAction[] jointAction;
    public final State parent;
    private final int g;
    private int hash = -1;


    static Cell[] cells;
    static Agent[] agents;   // To access the Agent object, use the same index as agentPos
    static Box[] boxes;     // To access the Box object, use the same index as boxPos
    private static final Random RNG = new Random(1);


    public State(int[] agentPos, int[] boxPos, Cell[] cells, Agent[] agents, Box[] boxes) {
        this.agentPos = agentPos;
        this.boxPos = boxPos;

        this.parent = null;
        this.g = 0;
        this.jointAction = null;

        // static values
        State.cells = cells;
        State.agents = agents;
        State.boxes = boxes;
        this.printState("Test");
    }

    public State(State parent, ApplicableAction[] jointAction) {
        this.agentPos = new int[parent.agentPos.length];
        System.arraycopy(parent.agentPos, 0, this.agentPos, 0, parent.agentPos.length);
        this.boxPos = new int[parent.boxPos.length];
        System.arraycopy(parent.boxPos, 0, this.boxPos, 0, parent.boxPos.length);
        this.jointAction = new ApplicableAction[parent.jointAction.length];
        System.arraycopy(parent.jointAction, 0, this.jointAction, 0, parent.jointAction.length);

        this.parent = parent;
        this.g = parent.g + 1;



        // Apply each action
    /*    for (int i = 0; i < this.jointAction.length; i++) {
            ApplicableAction appAction = this.jointAction[i];
            Action action = appAction.action;
            if (action.type == ActionType.NoOp) continue;

            Agent agent = this.agents[i];
            Cell destCell = State.cellToReplaces[appAction.destCoords.row()][appAction.destCoords.col()];
            if (action.type == ActionType.Move) {
                updateAgentCell(agent, destCell);
                continue;
            }

            if (action.type == ActionType.Push) {
                int boxCurrRow = agent.row() + action.agentRowDelta;
                int boxCurrCol = agent.col() + action.agentColDelta;
                Cell boxCurrCell = cellToReplaces[boxCurrRow][boxCurrCol];
                Box box = boxCurrCell.getBox();
                if (box == null && Main.DEBUG) {
                    this.printState("Statr constactor");
                    System.err.format("Joint action " + Arrays.toString(jointAction));
                    Assert.fail("Box is null");
                }
                push(agent, boxCurrCell, box, destCell);
                continue;
            }

            if (action.type == ActionType.Pull) {
                int boxCurrRow = agent.row() - action.boxRowDelta;
                int boxCurrCol = agent.col() - action.boxColDelta;
                Box box = cellToReplaces[boxCurrRow][boxCurrCol].getBox();
                Cell agentCurrCell = cellToReplaces[agent.row()][agent.col()];
                pull(agent, destCell, box, agentCurrCell);
            }
        }

        if (Main.DEBUG) TestHelper2.checkDataSync(this);
*/
    }


    BitSet agentBoxPos() {
        BitSet agentBoxPosSet = new BitSet(boxPos.length + agentPos.length);
        for (int i = 0; i < agentPos.length; i++) {
            agentBoxPosSet.set(agentPos[i]);
        }

        for (int i = 0; i < boxPos.length; i++) {
            agentBoxPosSet.set(boxPos[i]);
        }
        return agentBoxPosSet;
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
            Agent agent = State.agents[flattenedArrayIdx];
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
        Action[][] jointActions = new Action[agentLen][];

        for (int agentIdx = 0; agentIdx < agentLen; agentIdx++) {
            ArrayList<Action> agentActions = new ArrayList<>(numActions);
            for (Action action : allActions) {
                if (isApplicable(agentIdx, action,agentBoxPosSet, agentMap, boxMap)) {
                    agentActions.add(action);
                }
            }
        }



  /*
        for (int i = 0; i < agentLen; i++) {
            ArrayList<ApplicableAction> agentActions = new ArrayList<>(numActions);
            Agent agent = agents[i];
            for (Action action: allActions) {
                ApplicableAction applicableAction = isApplicable(agent, action);
                if (applicableAction != null) {
                    agentActions.add(applicableAction);
                }
            }
            applicableActions[i] = agentActions.toArray(new ApplicableAction[0]);
        }

        // Iterate over joint actions, check conflict and generate child states.
        ApplicableAction[] jointAction = new ApplicableAction[agentLen];
        int[] actionsPermutation = new int[agentLen];
        ArrayList<State> expandedStates = new ArrayList<>(16);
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
        return expandedStates;*/
        return null;
    }

    public Boolean isApplicable(int agentIdx,
                                Action action,
                                BitSet agentBoxPosSet,
                                Int2ObjectOpenHashMap<Agent> agentMap,
                                Int2ObjectOpenHashMap<Box> boxMap
    ) {

        int agentFlattenedIdx = agentPos[agentIdx];
        int[] unflattenedIdx = Util.unflattenedIdx(agentFlattenedIdx);
        int agentCurrRow = unflattenedIdx[0];
        int agentCurrCol = unflattenedIdx[1];
        int agentDestRow;
        int agentDestCol;
        int boxCurrRow;
        int boxCurrCol;
        int boxDestRow;
        int boxDestCol;
        if (action.type == ActionType.NoOp) {
            // TODO
            return true;
        }

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;
        int agentDestFlatIdx = Util.flattenedIdx(agentDestRow, agentDestCol);

        if (action.type == ActionType.Move) {
            Cell destCell = State.cells[agentDestFlatIdx];
            if (!destCell.wall && !agentBoxPosSet.get(agentDestFlatIdx)) {
                return true;
            }
        }

        Agent agent = State.agents[agentIdx];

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
            if (State.cells[boxDestFlatIdx].wall) return false;
            if (!agentBoxPosSet.get(boxDestFlatIdx)) return true;

        }

        if (action.type == ActionType.Pull) {
            Cell destCell = State.cells[agentDestFlatIdx];
            if (destCell.wall) return false;
            if (agentBoxPosSet.get(agentDestFlatIdx)) return false;


            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            int boxCurrFlattenedIdx = Util.flattenedIdx(boxCurrRow, boxCurrCol);
            Box box = boxMap.get(boxCurrFlattenedIdx);
            if (box != null) {
                if (box.color == agent.color) return true;
            }

        }
        return false;
    }

    public ApplicableAction isApplicable2(Agent agent, Action action) {
        int agentCurrRow = agent.row();
        int agentCurrCol = agent.col();
        int agentDestRow, agentDestCol;

        int boxCurrRow, boxCurrCol;
        int boxDestRow, boxDestCol;

        if (action.type == ActionType.NoOp) {
            if (StateToReplace.isConflictingInSubGoalStates(agentCurrRow, agentCurrCol, agent)) {
                return null;
            }
            return new ApplicableAction(action, agent.coords(), agent.coords());
        }

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;

        if (action.type == ActionType.Move) {
            if (StateToReplace.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                return null;
            }


            CellToReplace destCellToReplace = StateToReplace.cellToReplaces[agentDestRow][agentDestCol];
            if (destCellToReplace.isFree()) {
                return new ApplicableAction(action, destCellToReplace.coords(), destCellToReplace.coords());
            }
            return null;
        }

        if (action.type == ActionType.Push) {
            boxCurrRow = agentDestRow;
            boxCurrCol = agentDestCol;
            // TODO If all level are not bordered by walls, we need to check for out of bound.
            Box box = StateToReplace.cellToReplaces[boxCurrRow][boxCurrCol].getBox();
            if (box == null || box.color() != agent.color()) {
                return null;
            }
            boxDestRow = boxCurrRow + action.boxRowDelta;
            boxDestCol = boxCurrCol + action.boxColDelta;

            if (StateToReplace.isConflictingInSubGoalStates(boxDestRow, boxDestCol, box)) {
                return null;
            }

            CellToReplace destCellToReplace = StateToReplace.cellToReplaces[boxDestRow][boxDestCol];
            if (destCellToReplace.isFree()) {
                return new ApplicableAction(action, destCellToReplace.coords(), box.coords());
            }
            return null;
        }

        if (action.type == ActionType.Pull) {

            // TODO all levels contain borders of walls?

            CellToReplace destCellToReplace = StateToReplace.cellToReplaces[agentDestRow][agentDestCol];
            if (!destCellToReplace.isFree()) {
                return null;
            }

            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            Box box = StateToReplace.cellToReplaces[boxCurrRow][boxCurrCol].getBox();


            // Checks if a box exists
            if (box != null) {
                if (box.color() == agent.color()) {
                    if (StateToReplace.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                        return null;
                    }
                    return new ApplicableAction(action, destCellToReplace.coords(), box.coords());
                }
            }
        }
        return null;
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

    public boolean isFreeCell(int flattenedIdx) {
        return null;
    }

    public void printState2(String msg) {
        StringBuilder str = new StringBuilder();
        str.append("\n");
        str.append(msg + "\n");

/*        for (int i = 0; i < State.cells.length; i++) {
            str.append(i % 10);
        }
        str.append("\n");*/

        for (int idx = 0; idx < State.cells.length; idx++) {
            int[] rowCol = Util.unflattenedIdx(idx);
            int row = rowCol[0];
            int col = rowCol[1];
            Cell cell = State.cells[idx];
            if (cell == null) {
                str.append(" ");
                continue;
            }

            Goal goal = cell.goal;
            if (goal != null) {
                str.append("\033[33m" + goal.name() + "\033[0m");
            }
            if (cell.wall) {
                str.append("+");
            }

            Box box = boxByCellIdx(idx);
            if (box != null) str.append(box.name);
            Agent agent = agentByCellIdx(idx);
            if (agent != null) str.append(agent.number);
            if (box != null && agent != null) Assert.fail("Agent and box in one cell " + row + ", " + col);

            if (idx % Main.numCols == 0) {
                str.append("\n");
            }
        }

        str.append("\n");
        System.err.format(str.toString());
    }


    public void printState(String msg) {
        StringBuilder str = new StringBuilder();
        str.append("\n");
        str.append(msg).append("\n  ");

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

            Cell cell = State.cells[idx];
            if (cell != null) {
                if (cell.goal != null) {
                    str.append("\033[33m").append(cell.goal.name()).append("\033[0m");
                } else if (cell.wall) {
                    str.append("+");
                }
            }

            Agent agent = agentByCellIdx(idx);
            Box box = boxByCellIdx(idx);
            if (agent != null && box != null) {
                Assert.fail("Agent and box in one cell " + row + ", " + col);
            }

            if (agent != null) {
                str.append(agent.number);
            } else if (box != null) {
                str.append(box.name);
            } else if (cell == null) {
                str.append(" ");
            } else if (!cell.wall && cell.goal == null) str.append(" ");


            // After last column, add newline
            if ((idx + 1) % Main.numCols == 0) {
                str.append("\n");
            }
        }

        str.append("\n");
        System.err.format(str.toString());
    }



}
