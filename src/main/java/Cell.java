package src.main.java;

public class Cell {
    //private Position pos;
    private boolean wall;
    private Box box;
    private Agent agent;
    private boolean isFree;

    public Cell(boolean wall, Box box, Agent agent) {
        //this.pos = pos;
        this.wall = wall;
        this.box = box;
        this.agent = agent;
        this.isFree = false;
    }

    public Cell() {
        this.isFree = false;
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

    public boolean isFree() {
        return isFree;
    }
}
