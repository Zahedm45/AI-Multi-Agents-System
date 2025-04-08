import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;


public class State {
    private final Cell[][] cells;
    private final HashMap<Character, Agent> agentsByName;
    //private HashMap<String, Box> boxesById;
    private final HashMap<Color, ArrayList<Box>> boxesByColor;
    private static final HashMap<Coordinate, Goal> goalsByCoordinate = new HashMap<>(16, 1.0f);

    public final State parent;
    private final int g; // Depth/cost
    public final Action[] jointAction;
    private int hash = -1;


    public State(Cell[][] cells) {
        this.cells = cells;
        this.agentsByName = new HashMap<>(Main.MAX_NUM_AGENTS, 1.0f);
        //this.boxesById = new HashMap<>(Main.MAX_NUM_ROWS / 5);
        this.boxesByColor = new HashMap<>(Main.MAX_NUM_COLOR, 1.0f);

        this.parent = null;
        this.g = 0;
        this.jointAction = null;
    }


    public State(State s) {
        Cell[][] newCells = new Cell[s.cells.length][];

        for (int i = 0; i < s.cells.length; i++) {
            newCells[i] = new Cell[s.cells[i].length];
            for (int j = 0; j < s.cells[i].length; j++) {
                newCells[i][j] = new Cell(s.cells[i][j]);
            }
        }
        this.cells = newCells;

        HashMap<Character, Agent> newAgentsByName = new HashMap<>(s.agentsByName.size(), 1.0f);
        for (Agent agent : s.agentsByName.values()) {
            newAgentsByName.put(agent.getNameId(), new Agent(agent));
        }
        this.agentsByName = newAgentsByName;


        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(s.boxesByColor.size(), 1.0f);
        s.boxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box: boxes) {
                newBoxes.add(new Box(box));
            }
            newBoxesByColor.put(key, newBoxes);
        });
        this.boxesByColor = newBoxesByColor;


/*        HashMap<Coordinate, Goal> newGoalsByCoordinate = new HashMap<>(s.goalsByCoordinate.size());
        s.goalsByCoordinate.forEach((key, goal) -> {
            newGoalsByCoordinate.put(key, new Goal(goal));
        });
        this.goalsByCoordinate = newGoalsByCoordinate;*/

        this.parent = s.parent;
        this.g = s.g;

        if (s.jointAction != null) {
            this.jointAction = Arrays.copyOf(s.jointAction, s.jointAction.length);

        } else {
            this.jointAction = null;
        }

    }

    /*---------------------------- Setter methods -------------------------------*/

    boolean isValidCoords(int row, int col) {
        if (row >= 0 && row < Main.numRows && col >= 0 && col < Main.numCols) {
            return true;
        }
        return false;
    }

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

    public void addBox(Box box) {
        // add to boxesByColor
        this.boxesByColor.computeIfAbsent(box.color(), k -> new ArrayList<>()).add(box);

        // add box to corresponding cell
        cells[box.row()][box.col()].setBox(box);
        hashUpdateNeeded();
    }

    public void addAgent(Agent agent) {
        this.agentsByName.put(agent.getNameId(), agent);
        this.cells[agent.row()][agent.col()].setAgent(agent);
        hashUpdateNeeded();
    }

    public void addWall(int row, int col) {
        this.cells[row][col].setWall();
        hashUpdateNeeded();
    }

    private void hashUpdateNeeded() {
        if (hash != -1) {
            hash = -1;
        }
    }


    public void addGoal(Goal goal) {
        State.goalsByCoordinate.put(goal.coords(), goal);
        // Marks the cell as an agent-goal cell
        cells[goal.coords().row()][goal.coords().col()].setGoal(goal);
        hashUpdateNeeded();
    }



    /*---------------------------- Getter methods ------------------------------*/
    public Cell[][] getCells() {
        return cells;
    }

    public HashMap<Character, Agent> getAgentsByName() {
        return agentsByName;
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
            return  cells[agentDestRow][agentDestCol].isFree();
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
            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            Box box = cells[boxCurrRow][boxCurrCol].getBox();
            if (box == null || box.color() != agent.color()) {
                return false;
            }

            boxDestRow = agentCurrRow;
            boxDestCol = agentCurrCol;
            Cell boxDestCell = cells[boxDestRow][boxDestCol];
            OccupierType type = boxDestCell.getOccupierType();
            if (type == OccupierType.box || type == OccupierType.wall) {
                // This should not be true as box's destination cell is agent's current cell.
                return false;
            }
            /* Reference equality check. This is just to that box's destination cell is currently occupied by
            the given agent.,*/
            return boxDestCell.getAgent() == agent;
        }


        // Unreachable:
        return false;
    }

    public ArrayList<Box> getBoxesByColor(Color color) {
        return boxesByColor.get(color);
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
                    str.append(cell.getAgent().getNameId());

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
                    return false ;
                };
                if (c1.isGoalCell() != c2.isGoalCell()) {
                    return false;
                };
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
