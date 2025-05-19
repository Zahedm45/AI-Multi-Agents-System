
class CurrentWorldCell {
    private Agent agent;
    private Box box;
    final boolean wall;
    private Goal goal;


    public CurrentWorldCell(Cell cell) {
        this.wall = cell.isWall();
        this.goal = cell.goal();
    }

    public Agent agent() {
        return agent;
    }

    public Box box() {
        return box;
    }

    public Goal goal() {
        return goal;
    }

    public boolean isFree() {
        if (box == null && agent == null && !wall) return true;
        return false;
    }

    /* ---------------- Setter ----------------- */

    public void setAgent(Agent agent) {
        this.agent = agent;
        if (Main.DEBUG) {
            Assert.equals(box == null);
        }
    }

    public void setBox(Box box) {
        this.box = box;
        if (Main.DEBUG) {
            Assert.equals(agent == null);
        }
    }



    public void setGoal(Goal goal) {
        this.goal = goal;
    }

}

public class Cell {
    private boolean wall;
    private Goal goal;  // Goal only be changed when reusing the flattened array of cell for different sub-goals

    public Cell(boolean wall, Goal goal) {
        this.wall = wall;
        this.goal = goal;
    }


    public Goal goal() {
        return goal;
    }

    public boolean isGoal() {
        return goal != null;
    }

    public Goal getGoal() {
        return goal;
    }

    public void setGoal(Goal goal) {
        //if (goal == null) Print.warn("Should this be null?");
        this.goal = goal;
    }


    public void removeGoal() {
        this.goal = null;
    }

    public boolean isWall() {
        return this.wall;
    }

    @Override
    public String toString() {
        return "Cell{" +
                "wall=" + wall +
                ", goal=" + goal +
                '}';
    }

    public void setWall() {
        // if (goal != null && Main.DEBUG) Assert.fail("Setting a wall on a goal cell?");
        this.wall = true;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }

    public void removeWall() {
        this.wall = false;
    }
}
