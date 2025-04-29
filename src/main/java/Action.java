import java.util.Objects;

enum ActionType {
    NoOp,
    Move,
    Push,
    Pull,
}

public enum Action {
    /*
        List of possible actions. Each action has the following parameters,
        taken in order from left to right:
        1. The name of the action as a string. This is the string sent to the server
        when the action is executed. Note that for Pull and Push actions the syntax is
        "Push(X,Y)" and "Pull(X,Y)" with no spaces.
        2. Action type: NoOp, Move, Push or Pull (only NoOp and Move initially supported)
        3. agentRowDelta: the vertical displacement of the agent (-1,0,+1)
        4. agentColDelta: the horisontal displacement of the agent (-1,0,+1)
        5. boxRowDelta: the vertical displacement of the box (-1,0,+1)
        6. boxColDelta: the horisontal discplacement of the box (-1,0,+1)
        Note: Origo (0,0) is in the upper left corner. So +1 in the vertical direction is down (S)
        and +1 in the horisontal direction is right (E).
    */
    NoOp("NoOp", ActionType.NoOp, 0, 0, 0, 0),

    MoveN("Move(N)", ActionType.Move, -1, 0, 0, 0),
    MoveS("Move(S)", ActionType.Move, 1, 0, 0, 0),
    MoveE("Move(E)", ActionType.Move, 0, 1, 0, 0),
    MoveW("Move(W)", ActionType.Move, 0, -1, 0, 0),

    PushN("Push(N,N)", ActionType.Push, -1, 0, -1, 0),
    PushS("Push(S,S)", ActionType.Push, 1, 0, 1, 0),
    PushE("Push(E,E)", ActionType.Push, 0, 1, 0, 1),
    PushW("Push(W,W)", ActionType.Push, 0, -1, 0, -1),

    PushNE("Push(N,E)", ActionType.Push, -1, 0, 0, 1),
    PushNW("Push(N,W)", ActionType.Push, -1, 0, 0, -1),
    PushSE("Push(S,E)", ActionType.Push, 1, 0, 0, 1),
    PushSW("Push(S,W)", ActionType.Push, 1, 0, 0, -1),

    PushEN("Push(E,N)", ActionType.Push, 0, 1, -1, 0),
    PushES("Push(E,S)", ActionType.Push, 0, 1, 1, 0),
    PushWN("Push(W,N)", ActionType.Push, 0, -1, -1, 0),
    PushWS("Push(W,S)", ActionType.Push, 0, -1, 1, 0),

    PullN("Pull(N,N)", ActionType.Pull, -1, 0, -1, 0),
    PullS("Pull(S,S)", ActionType.Pull, 1, 0, 1, 0),
    PullE("Pull(E,E)", ActionType.Pull, 0, 1, 0, 1),
    PullW("Pull(W,W)", ActionType.Pull, 0, -1, 0, -1),

    PullNE("Pull(N,E)", ActionType.Pull, -1, 0, 0, 1),
    PullNW("Pull(N,W)", ActionType.Pull, -1, 0, 0, -1),
    PullSE("Pull(S,E)", ActionType.Pull, 1, 0, 0, 1),
    PullSW("Pull(S,W)", ActionType.Pull, 1, 0, 0, -1),

    PullEN("Pull(E,N)", ActionType.Pull, 0, 1, -1, 0),
    PullES("Pull(E,S)", ActionType.Pull, 0, 1, 1, 0),
    PullWN("Pull(W,N)", ActionType.Pull, 0, -1, -1, 0),
    PullWS("Pull(W,S)", ActionType.Pull, 0, -1, 1, 0);


    public final String name;
    public final ActionType type;
    public final int agentRowDelta; // vertical displacement of agent (-1,0,+1)
    public final int agentColDelta; // horisontal displacement of agent (-1,0,+1)
    public final int boxRowDelta; // vertical diplacement of box (-1,0,+1)
    public final int boxColDelta; // horisontal displacement of box (-1,0,+1)

    Action(String name, ActionType type, int ard, int acd, int brd, int bcd) {
        this.name = name;
        this.type = type;
        this.agentRowDelta = ard;
        this.agentColDelta = acd;
        this.boxRowDelta = brd;
        this.boxColDelta = bcd;
    }
}


class ApplicableAction {
    final Action action;
    final Coordinate destCoords;
    final Coordinate srcBoxCoords;

    public ApplicableAction(Action action, Coordinate destCoords, Coordinate srcBoxCoords) {
        this.action = action;
        this.destCoords = destCoords;
        this.srcBoxCoords = srcBoxCoords;
    }

    @Override
    public String toString() {
        return "ApplicableAction{" +
                "action=" + action +
                ", src=" + srcBoxCoords +
                ", dest=" + destCoords +
                '}';
    }
}


class ActionWrapper {
    final Coordinate boxSrc;
    final Coordinate boxDest;
    final Coordinate agentDest;

    public ActionWrapper(Coordinate boxSrc, Coordinate boxDest, Coordinate agentDest) {
        this.boxSrc = boxSrc;
        this.boxDest = boxDest;
        this.agentDest = agentDest;
    }

    public ActionWrapper(Coordinate agentDest) {
        this.agentDest = agentDest;
        this.boxSrc = null;
        this.boxDest = null;
    }



/*    public static ActionWrapper getActionWrapper(Agent agent, Action action, CellToReplace[][] cellToReplaces) {
        int agentDestRow = agent.row() + action.agentRowDelta;
        int agentDestCol = agent.col() + action.agentColDelta;
        CellToReplace agentDestCellToReplace = cellToReplaces[agentDestRow][agentDestCol];

        switch (action.type) {
            case NoOp -> {
                return new ActionWrapper(agent.coords());
            }
            case Move -> {
                return new ActionWrapper(agentDestCellToReplace.coords());
            }
            case Push -> {
                Box box = cellToReplaces[agentDestRow][agentDestCol].getBox();
                if (box == null) {
                    Assert.fail("There is no box at coords " + agentDestRow + "," + agentDestCol);
                }
                int boxDestRow = agentDestRow + action.boxRowDelta;
                int boxDestCol = agentDestCol + action.boxColDelta;
                CellToReplace boxDestCellToReplace = cellToReplaces[boxDestRow][boxDestCol];
                return new ActionWrapper(box.coords(), boxDestCellToReplace.coords(), agentDestCellToReplace.coords());
            }
            case Pull -> {
                int boxCurrRow = agent.row() - action.boxRowDelta;
                int boxCurrCol = agent.col() - action.boxColDelta;
                Box box = cellToReplaces[boxCurrRow][boxCurrCol].getBox();
                return new ActionWrapper(box.coords(), agent.coords(), agentDestCellToReplace.coords());

            }
            default -> {
                throw new RuntimeException("Given action does match to any of the define action");
            }
        }
    }*/


    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + (boxSrc != null ? boxSrc.hashCode() : 0);
        result = 31 * result + (boxDest != null ? boxDest.hashCode() : 0);
        result = 31 * result + (agentDest != null ? agentDest.hashCode() : 0);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        ActionWrapper that = (ActionWrapper) obj;

        if (!Objects.equals(boxSrc, that.boxSrc)) return false;
        if (!Objects.equals(boxDest, that.boxDest)) return false;
        return Objects.equals(agentDest, that.agentDest);
    }

}