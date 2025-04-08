import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


public class State {
    private Cell[][] cells;
    private HashMap<Character, Agent> agentsByName;
    //private HashMap<String, Box> boxesById;
    private HashMap<Color, ArrayList<Box>> boxesByColor;
    private HashMap<Coordinate, Goal> goalsByCoordinate;

    public final State parent;
    private final int g; // Depth/cost
    public final Action[] jointAction;


    public State(Cell[][] cells) {
        this.cells = cells;
        this.agentsByName = new HashMap<>(Main.MAX_NUM_AGENTS);
        //this.boxesById = new HashMap<>(Main.MAX_NUM_ROWS / 5);
        this.boxesByColor = new HashMap<>(Main.MAX_NUM_COLOR);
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

        HashMap<Character, Agent> newAgentsByName = new HashMap<>();
        for (Agent agent : s.agentsByName.values()) {
            newAgentsByName.put(agent.getNameId(), new Agent(agent));
        }
        this.agentsByName = newAgentsByName;


        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(s.boxesByColor.size());
        s.boxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box: boxes) {
                newBoxes.add(new Box(box));
            }
            newBoxesByColor.put(key, newBoxes);
        });
        this.boxesByColor = newBoxesByColor;


        HashMap<Coordinate, Goal> newGoalsByCoordinate = new HashMap<>(s.goalsByCoordinate.size());
        s.goalsByCoordinate.forEach((key, goal) -> {
            newGoalsByCoordinate.put(key, new Goal(goal));
        });
        this.goalsByCoordinate = newGoalsByCoordinate;

        this.parent = s.parent;
        this.g = s.g;

        if (s.jointAction != null) {
            this.jointAction = Arrays.copyOf(s.jointAction, s.jointAction.length);

        } else {
            this.jointAction = null;
        }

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

/*        switch (action.type) {

            case Move:
                return  cells[agentDestRow][agentDestCol].isFree();

            case Push:
                boxCurrRow = agentDestRow;
                boxCurrCol = agentDestCol;
                Box box = cells[boxCurrRow][boxCurrCol].getBox();
                if (box == null || box.color() != agent.color()) {
                    return false;
                }
                boxDestRow = boxCurrRow + action.boxRowDelta;
                boxDestCol = boxCurrCol + action.boxColDelta;
                return cells[boxDestRow][boxDestCol].isFree();

            case Pull:

        }*/

        // Unreachable:
        return false;
    }

    boolean isValidCoords(int row, int col) {
        if (row >= 0 && row < Main.numRows && col >= 0 && col < Main.numCols) {
            return true;
        }
        return false;
    }

    public void updateAgentCell(Agent agent, Cell destCell) {
        cells[agent.row()][agent.col()].removeAgent();
        destCell.setAgent(agent);
    }

    public void updateBoxCell(Box box, Cell destCell) {
        cells[box.row()][box.col()].removeBox();
        destCell.setBox(box);
    }

    public void addBox(Box box) {
        // add to boxesByColor
        this.boxesByColor.computeIfAbsent(box.color(), k -> new ArrayList<>()).add(box);

        // add box to corresponding cell
        cells[box.row()][box.col()].setBox(box);
    }

    public void addAgent(Agent agent) {
        this.agentsByName.put(agent.getNameId(), agent);
        this.cells[agent.row()][agent.col()].setAgent(agent);
    }

    public void addWall(int row, int col) {
        //System.out.println(row + "," + col);
        this.cells[row][col].setWall();
    }



    public void addGoal(Goal goal) {
        if (goalsByCoordinate == null) {
            goalsByCoordinate = new HashMap<>();
        }
        goalsByCoordinate.put(goal.coords(), goal);
        // Marks the cell as an agent-goal cell
        cells[goal.coords().row()][goal.coords().col()].setGoal(goal);
    }



    /*----------------------- Getter methods ----------------------------*/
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
                    Goal goal = goalsByCoordinate.get(cell.coords());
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
}
