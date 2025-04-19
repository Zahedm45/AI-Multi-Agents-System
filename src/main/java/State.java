import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;


public class State {
    private final Cell[][] cells;
    private final Agent[] agents;
    private final HashMap<Color, ArrayList<Box>> boxesByColor;
    static final HashMap<Coordinate, Goal> goalsByCoordinate = new HashMap<>(16, 1.0f);

    public final State parent;
    private final int g; // Depth/cost
    public final Action[] jointAction;
    private int hash = -1;


    public State(Cell[][] cells, ArrayList<Agent> agents, ArrayList<Box> boxes,
                 ArrayList<Coordinate> walls, ArrayList<Goal> goals) {
        this.cells = cells;

        // Adds agents
        this.agents = new Agent[agents.size()];
        for (Agent agent : agents) {
            this.agents[agent.getNumber()] = agent;
            this.cells[agent.row()][agent.col()].setAgent(agent);
        }

        // Adds boxes
        this.boxesByColor = new HashMap<>(Main.MAX_NUM_COLOR, 1.0f);
        for (Box box : boxes) {
            // add to boxesByColor
            this.boxesByColor.computeIfAbsent(box.color(), k -> new ArrayList<>()).add(box);
            // add box to corresponding cell
            cells[box.row()][box.col()].setBox(box);
        }

        // Walls
        for (Coordinate cord : walls) {
            cells[cord.row()][cord.col()].setWall();
        }

        // Goals
        for (Goal goal : goals) {
            State.goalsByCoordinate.put(goal.coords(), goal);
            // Marks the cell as an agent-goal cell
            cells[goal.coords().row()][goal.coords().col()].setGoal(goal);
        }

        this.parent = null;
        this.g = 0;
        this.jointAction = null;
    }

    // This is for deep copy
    public State(State s) {
        Cell[][] newCells = new Cell[s.cells.length][];

        for (int i = 0; i < s.cells.length; i++) {
            newCells[i] = new Cell[s.cells[i].length];
            for (int j = 0; j < s.cells[i].length; j++) {
                newCells[i][j] = new Cell(s.cells[i][j]);
            }
        }
        this.cells = newCells;

        Agent[] newAgents = new Agent[s.agents.length];
        for (Agent agent : s.agents) {
            newAgents[agent.getNumber()] = new Agent(agent);
        }
        this.agents = newAgents;

        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(s.boxesByColor.size(), 1.0f);
        s.boxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box : boxes) {
                newBoxes.add(new Box(box));
            }
            newBoxesByColor.put(key, newBoxes);
        });
        this.boxesByColor = newBoxesByColor;


        this.parent = s.parent;
        this.g = s.g;

        if (s.jointAction != null) {
            this.jointAction = Arrays.copyOf(s.jointAction, s.jointAction.length);

        } else {
            this.jointAction = null;
        }

    }

    /*---------------------------- Setter methods -------------------------------*/

    public void updateAgentCell(Agent agent, Cell destCell) {
        cells[agent.row()][agent.col()].removeAgent();
        destCell.setAgent(agent);
        hashUpdateNeeded();
    }

    public void updateBoxCell(Box box, Cell destCell) {
        cells[box.row()][box.col()].removeBox();
        destCell.setBox(box);
        hashUpdateNeeded();
    }


    private void hashUpdateNeeded() {
        if (hash != -1) {
            hash = -1;
        }
    }


/*
    public void addGoal(Goal goal) {
        State.goalsByCoordinate.put(goal.coords(), goal);
        // Marks the cell as an agent-goal cell
        cells[goal.coords().row()][goal.coords().col()].setGoal(goal);
        hashUpdateNeeded();
    }
*/


    /*---------------------------- Getter methods ------------------------------*/
    public Cell[][] getCells() {
        return cells;
    }

    public Agent[] getAgents() {
        return this.agents;
    }

    public Agent getAgent(int agentNum) {
        return this.agents[agentNum];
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

    boolean isValidCoords(int row, int col) {
        if (row >= 0 && row < Main.numRows && col >= 0 && col < Main.numCols) {
            return true;
        }
        return false;
    }

    public boolean isApplicable(Agent agent, Action action) {
        int agentCurrRow = agent.row();
        int agentCurrCol = agent.col();
        int agentDestRow, agentDestCol;

        int boxCurrRow, boxCurrCol;
        int boxDestRow, boxDestCol;

        if (action.type == ActionType.NoOp) return true;

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;

        if (action.type == ActionType.Move) {
            return cells[agentDestRow][agentDestCol].isFree();
        }
        if (action.type == ActionType.Push) {
            boxCurrRow = agentDestRow;
            boxCurrCol = agentDestCol;

            /*          TODO
            If all level are not bordered by walls, we need to check if the desired coordinate is valid
            if (!isValidCoords(boxCurrRow, boxCurrCol)) return false;*/
            Box box = cells[boxCurrRow][boxCurrCol].getBox();
            if (box == null || box.color() != agent.color()) {
                return false;
            }
            boxDestRow = boxCurrRow + action.boxRowDelta;
            boxDestCol = boxCurrCol + action.boxColDelta;
            return cells[boxDestRow][boxDestCol].isFree();
        }
        if (action.type == ActionType.Pull) {

            // TODO
            if (!cells[agentDestRow][agentDestCol].isFree()) {
                return false;
            }
            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            Box box = cells[boxCurrRow][boxCurrCol].getBox();
            // Checks if a box exists
            if (box != null) {
                return box.color() == agent.color();
            }

/*            boxDestRow = agentCurrRow;
            boxDestCol = agentCurrCol;
            Cell boxDestCell = cells[boxDestRow][boxDestCol];
            OccupierType type = boxDestCell.getOccupierType();
            if (type == OccupierType.box || type == OccupierType.wall) {
                // This should not be true as box's destination cell is agent's current cell.
                return false;
            }
            *//* Reference equality check. This is just to that box's destination cell is currently occupied by
            the given agent.,*//*
            return boxDestCell.getAgent() == agent;*/
        }


        // Unreachable:
        return false;
    }

    public ArrayList<Box> getBoxesByColor(Color color) {
        return boxesByColor.get(color);
    }

    public HashMap<Color, ArrayList<Box>> getAllBoxesByColor() {
        return boxesByColor;
    }

    public void printState() {
        StringBuilder str = new StringBuilder();
        str.append("\n\n");
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];

                if (cell.isGoalCell() && cell.isFree()) {
                    Goal goal = State.goalsByCoordinate.get(cell.coords());
                    str.append("\033[33m" + goal.name() + "\033[0m");
                }

                if (cell.isFree() && !cell.isGoalCell()) {
                    str.append(" ");

                } else if (cell.getAgent() != null) {
                    str.append(cell.getAgent().getNumber());

                } else if (cell.getBox() != null) {
                    str.append(cell.getBox().getName());

                } else if (cell.isWall()) {
                    str.append("+");
                } else {
                    if (!cell.isGoalCell()) {
                        throw new RuntimeException("Cell is not free, but one of the mentioned object either");
                    }
                }
            }
            str.append("\n");
        }
        str.append("\n");
        System.err.format(str.toString());
    }


    public int updateHash() {
        final int prime = 31;
        int result = 1;

        // Unique values for cell types
        final int wallHash = 131;
        final int boxHash = 231;
        final int agentHash = 331;
        final int boxGoalHash = 431;
        final int agentGoalHash = 531;

        // TODO we need to also consider adding g value to hash.

        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[0].length; col++) {
                Cell cell = cells[row][col];

                if (cell.coords() == null) {
                    Assert.fail("Cell has null coordinates");
                }
                result = prime * result + cell.coords().hashCode();

                if (cell.isGoalCell()) {
                    if (cell.isAgentGoal()) {
                        result = prime * result + agentGoalHash;
                    } else if (cell.isBoxGoal()) {
                        result = prime * result + boxGoalHash;
                    }
                }

                // Handles non-free cells (walls, boxes, agents)
                if (!cell.isFree()) {
                    if (cell.isWall()) {
                        result = prime * result + wallHash;

                    } else if (cell.getBox() != null) {
                        result = prime * result + boxHash;
                    }
                    if (cell.getAgent() != null) {
                        result = prime * result + agentHash;
                    }
                }
            }
        }
        return result;
    }

    @Override
    public int hashCode() {
        if (this.hash != -1) {
            return this.hash;
        }

        this.hash = updateHash();
        return this.hash;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        State other = (State) obj;

        if (this.cells.length != other.cells.length || this.cells[0].length != other.cells[0].length) {
            return false;
        }

        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[0].length; col++) {
                Cell c1 = this.cells[row][col];
                Cell c2 = other.cells[row][col];

                if (!Objects.equals(c1.coords(), c2.coords())) {
                    return false;
                }
                ;
                if (c1.isGoalCell() != c2.isGoalCell()) {
                    return false;
                }
                ;
                if (c1.isAgentGoal() != c2.isAgentGoal()) {
                    return false;
                }
                if (c1.isBoxGoal() != c2.isBoxGoal()) {
                    return false;
                }
                if (c1.isWall() != c2.isWall()) {
                    return false;
                }
                if (c1.isFree() != c2.isFree()) {
                    return false;
                }
                if (!Objects.equals(c1.getBox(), c2.getBox())) {
                    return false;
                }
                Agent agent1 = c1.getAgent();
                Agent agent2 = c2.getAgent();
                if (!Objects.equals(agent1, agent2)) {
                    return false;
                }
            }
        }

        return true;
    }


}
