enum OccupierType {
    free,
    wall,
    box,
    agent
}
enum GoalType {
    non,   // non means the cell is not a goal cell
    agent,
    box,
    completed
}

public class Cell {
    private final Position pos;
    private OccupierType occupierType = OccupierType.free;
    private Object occupierObj;
    private GoalType goalCell = GoalType.non;


    public Cell(Position pos) {
        this.pos = pos;
    }

    public void setBox(Box box) {
        occupierType = OccupierType.box;
        occupierObj = box;
    }

    public void setAgent(Agent agent) {
        occupierType = OccupierType.agent;
        occupierObj = agent;
    }


    public void setWall(boolean val) {
        occupierType = OccupierType.wall;
        occupierObj = val;
    }


    /***
     * It marks the corresponding cell as a goal cell.
     */
    public void setAgentGoal(Goal goal) {
        goalCell = GoalType.agent;
    }

    public void setBoxGoal(Goal goal) {
        goalCell = GoalType.box;
    }



    public boolean isFree() {
        return occupierType == OccupierType.free;
    }


    public boolean isWall() {
        return occupierType == OccupierType.wall;
    }

    public Box getBox() {
        if (occupierType == OccupierType.box) {
            return (Box) occupierObj;
        }
        return null;
    }

    public Agent getAgent() {
        if (occupierType == OccupierType.agent) {
            return (Agent) occupierObj;
        }
        return null;
    }

    public Position getPos() {
        return pos;
    }

    public int row() {
        return pos.row();
    }

    public int col() {
        return getPos().col();
    }

    public boolean isGoalCell() {
        return goalCell != GoalType.non;
    }

    public boolean isAgentGoalCell() {
        return goalCell == GoalType.agent;

    }

    public boolean isBoxGoalCell() {
        return goalCell == GoalType.box;
    }


}
