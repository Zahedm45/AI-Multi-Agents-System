public class Cell {
    private final Position pos;
    private boolean wall;
    private Box box;
    private Agent agent;
    private boolean isFree;
    // 0 = it is not a goal cell, 1 = goal is an agent, and 2 = goal cell is a box.
    private short goalCell = 0;



    public Cell(boolean wall, Box box, Agent agent, Position pos) {
        this.pos = pos;
        this.wall = wall;
        this.box = box;
        this.agent = agent;
        this.isFree = false;

    }

    public Cell(Position pos) {
        this.pos = pos;
        this.isFree = true;
    }

    public void setBox(Box box) {
        this.box = box;
        this.isFree = false;
    }

    public void setAgent(Agent agent) {
        this.agent = agent;
        this.isFree = false;
    }


    public void setWall(boolean val) {
        this.wall = val;
        this.isFree = false;
    }

    /***
     * It marks the corresponding cell as a goal cell of an agent.
     */
    public void setAgentGoal() {
        this.goalCell = 1;
    }

    /***
     * It marks the corresponding cell as a goal cell of a box.
     */
    public void setBoxGoal() {
        this.goalCell = 2;
    }


    public boolean isFree() {
        return isFree;
    }


    public boolean isWall() {
        return wall;
    }

    public Box getBox() {
        return box;
    }

    public Agent getAgent() {
        return agent;
    }

    public Position getPos() {
        return pos;
    }

    public boolean isGoalCell() {
        return goalCell != 0;
    }

    public boolean isAgentGoalCell() {
        return goalCell == 1;

    }

    public boolean isBoxGoalCell() {
        return goalCell == 2;
    }


}
