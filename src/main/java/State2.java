import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class State2 {
    final int[] agentPos;
    final int[] boxPos;
    public final ApplicableAction[] jointAction;
    public final State2 parent;
    private final int g;
    private int hash = -1;


    static Cell2[] cellToReplaces;
    static Box[] boxes;
    private static final Random RNG = new Random(1);


    public State2(int[] agentPos, int[] boxPos, Cell2[] cellToReplaces, Box[] boxes) {
        this.agentPos = agentPos;
        this.boxPos = boxPos;

        this.parent = null;
        this.g = 0;
        this.jointAction = null;

        // static values
        State2.cellToReplaces = cellToReplaces;
        State2.
    }

    public State2(State2 parent, ApplicableAction[] jointAction) {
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


    public ArrayList<State2> getExpandedStates() {
        int agentLen = this.agentPos.length;
        Action[] allActions = Action.values();
        int numActions = allActions.length;

        // Determine list of applicable actions for each individual agent.
        Action[][] jointActions = new Action[agentLen][];

        for (int i = 0; i < agentLen; i++) {
            ArrayList<Action> agentActions = new ArrayList<>(numActions);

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
}
