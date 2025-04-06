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
    private final Coordinate coordinate;
    private OccupierType occupierType = OccupierType.free;
    private Object occupierObj;
    private GoalType goalCell = GoalType.non;


    public Cell(Coordinate coordinate) {
        this.coordinate = coordinate;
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

    public void setGoal(Goal goal) {
        goalCell = goal.type();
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

    public Coordinate coords() {
        return coordinate;
    }

    public int row() {
        return coordinate.row();
    }

    public int col() {
        return coordinate.col();
    }


    public GoalType goal() {
        return goalCell;
    }

    public boolean isGoalCell() {
        return goalCell != GoalType.non;
    }

    public boolean isAgentGoal() {
        return goalCell == GoalType.agent;

    }

    public boolean isBoxGoal() {
        return goalCell == GoalType.box;
    }


}
