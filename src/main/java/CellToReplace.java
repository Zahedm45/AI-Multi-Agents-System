import java.util.Objects;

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

class Cell {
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


/*    public void setWall() {
        this.wall = true;
        this.goal = null;
    }*/

/*    public void removeWall() {
        this.wall = false;
    }*/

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
        if (goal != null && Main.DEBUG) Assert.fail("Setting a wall on a goal cell?");
        this.wall = true;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }

    public void removeWall() {
        this.wall = false;
    }
}



enum OccupierType {
    free,
    wall,
    box,
    agent
}

public class CellToReplace {
    private final Coordinate coordinate;
    private OccupierType occupierType = OccupierType.free;
    private Object occupierObj = null;
    private GoalType goalCell = GoalType.non;


    public CellToReplace(Coordinate coordinate) {
        this.coordinate = coordinate;
    }


    public CellToReplace(CellToReplace cellToReplace) {
        this.coordinate = cellToReplace.coordinate;
        this.occupierType = cellToReplace.occupierType;

        if (occupierType == OccupierType.agent) {
            this.occupierObj = new Agent(cellToReplace.getAgent());

        } else if (occupierType == OccupierType.box) {
            this.occupierObj = new Box(cellToReplace.getBox());

        } else if (occupierType == OccupierType.wall) {
            this.occupierObj = null;
        }

        this.goalCell = cellToReplace.goalCell;
    }

    /*---------------------------- Setter methods -------------------------------*/
    public void setBox(Box box) {
/*        if (Main.DEBUG) {
            if (occupierObj == box) {
                Assert.fail("Box " + box.name +  " is already on Cell (" + row() + ", " + col() +").");
                return;
            }
            if (occupierType != OccupierType.free) {
                Assert.fail("Box " + box.name +  " wants to move to cell: " +
                        row() + "," + col() + ", but it is occupied by " + occupierObj);
            }
        }
        occupierType = OccupierType.box;
        // updates box's coordinate
        box.setCoords(this.coordinate);
        occupierObj = box;*/
    }

    public void setAgent(Agent agent) {
/*        if (occupierObj == agent) {
            Assert.fail("Agent " + agent.number() +  " cannot be set on Cell (" + row() + ", " + col() +") since it is already on it.");
            return;
        }

        if (occupierType != OccupierType.free) {
            Assert.fail(coordsToString() + " not free. " + occupierType);
        }

        occupierType = OccupierType.agent;
        // updates agents coordinate
        agent.setCoords(this.coordinate);
        occupierObj = agent;*/
    }

    /**
     * This method should only be called for updating current world state as there will be
     * situation where agents and boxes bump into each other.
     * @param agent
     */
    void setAgentToOnlyCurrentWorldState(Agent agent) {
/*        occupierType = OccupierType.agent;
        // updates agents coordinate
        agent.setCoords(this.coordinate);
        occupierObj = agent;*/
    }

    void setBoxToOnlyCurrentWorldState(Box box) {
/*        occupierType = OccupierType.box;
        // updates box's coordinate
        box.setCoords(this.coordinate);
        occupierObj = box;*/
    }



    public void setWall() {
        if (occupierType != OccupierType.free) {
            Assert.fail("Wall cannot be set on cell (" + row() + ", " + col() +") as it has " + occupierObj);
        }
        occupierType = OccupierType.wall;
        this.occupierObj = null;
        //occupierObj = true;
    }


    /***
     * It marks the corresponding cell as a goal cell.
     */

    public void setGoal(GoalType goalType) {
        if (occupierType == OccupierType.wall) {
            Assert.fail("Cell (" + row() + ", " + col() +") has a wall.");
        }
        goalCell = goalType;
    }

    public void removeAgent(Agent agent){
/*        if (occupierType == OccupierType.agent) {
            setFree();*/
        if (occupierObj == agent) {
            setFree();

        } else {
            if (Main.DEBUG) Assert.fail(coordsToString() + "is not occupied by agent.");
        }

    }

    public void removeBox(Box box){
        /*if (occupierType == OccupierType.box) {
            setFree();
        }*/
        if (occupierObj == box) {
            setFree();
        } else {
            if (Main.DEBUG) Assert.fail(coordsToString() + "is not occupied by box.");
        }
    }


    public void removeAgentWithHashNumCheck(Agent agent){
/*        if (((Agent) occupierObj).number() == agent.number()) {
            setFree();

        } else {
            if (Main.DEBUG) Assert.fail(coordsToString() + "is not occupied by agent.");
        }*/

    }
    public void removeBoxWithHashCheck(Box box){
        if (occupierObj.hashCode() == box.hashCode()) {
            setFree();
        } else {
            if (Main.DEBUG) Assert.fail(coordsToString() + "is not occupied by box.");
        }
    }

    void setFree() {
/*
        TODO
        consider whehter it will makes sense to let not allow to make a cell
        free if it is occupied by a wall.
*/
        if (occupierType == OccupierType.wall) {
            Assert.fail("Trying to free a wall");
        }
        this.occupierType = OccupierType.free;
        occupierObj = null;
    }

    void removeAgentAndBox() {
        if (occupierType != OccupierType.wall) {
            this.occupierType = OccupierType.free;
            occupierObj = null;
        }
    }


    /*---------------------------- Getter methods -------------------------------*/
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

    public OccupierType occupierType() {
        return occupierType;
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


    public GoalType goalType() {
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

    public boolean amIOccupier(Agent agent1) {
        Agent agent2 = getAgent();
        if (agent2 != null) {
            return agent1 == agent2;
        }
        return false;
    }

    public boolean amIOccupier(Box box1) {
        Box box2 = getBox();
        if (box2 != null) {
            return box2 == box1;
        }
        return false;
    }

    public boolean isItMe(Box box1) {
        Box box2 = getBox();
        if (box2 == null) return false;
        return box2.hashCode() == box1.hashCode();
    }


    public boolean isItMe(Agent agent1) {
/*        Agent agent2 = getAgent();
        if (agent2 == null) return false;
        return agent2.number() == agent1.number();*/
        return false;
    }

    public boolean isObjOnGoal(Goal goal) {
/*        if (goal.type() == GoalType.agent && occupierType == OccupierType.agent) {
           return goal.coords() == ((Agent) occupierObj).coords();
        }

        if (goal.type() == GoalType.box && occupierType == OccupierType.box) {
            return goal.coords() == ((Box) occupierObj).coords();
        }
        return false;*/
        return false;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CellToReplace cellToReplace = (CellToReplace) o;
        return coordinate == cellToReplace.coordinate &&
                occupierType == cellToReplace.occupierType &&
                goalCell == cellToReplace.goalCell &&
                (Objects.equals(occupierObj, cellToReplace.occupierObj));
    }

    @Override
    public int hashCode() {
        int result = coordinate.hashCode();
        result = 31 * result + occupierType.hashCode();
        result = 31 * result + goalCell.hashCode();
        result = 31 * result + (occupierObj != null ? occupierObj.hashCode() : 0);
        return result;
    }


    @Override
    public String toString() {
        return "Cell{" +
                "coordinate=" + coordinate +
                ", occupierType=" + occupierType +
                ", goalCell=" + goalCell +
                '}';
    }

    public String coordsToString() {
        return "Cell (" + col() + ", " + row() + ") ";
    }
}

