import java.util.ArrayList;
import java.util.HashMap;


public class State {
    private Cell[][] cells;
    private HashMap<Character, Agent> agents;
    private HashMap<String, Box> boxesById;
    private HashMap<Character, ArrayList<Box>> boxesByColor;

    private HashMap<Coordinate, Goal> goalsByCoordinate;



    public State(Cell[][] cells) {
        this.cells = cells;
        this.agents = new HashMap<>(Main.MAX_NUM_AGENTS);
        this.boxesById = new HashMap<>(Main.MAX_NUM_ROWS / 5);
        this.boxesByColor = new HashMap<>(Main.MAX_NUM_COLOR);
    }


    public void addBox(Box box) {
        this.boxesById.put(box.getId(), box);
        // add to boxesByColor
        char colChar = Color.toChar(box.getColor());
        this.boxesByColor.computeIfAbsent(colChar, k -> new ArrayList<>()).add(box);
        cells[box.getCoords().row()][box.getCoords().col()].setBox(box);
    }

    public void addAgent(Agent newAgent) {
        this.agents.put(newAgent.getName(), newAgent);
        this.cells[newAgent.getCoords().row()][newAgent.getCoords().col()].setAgent(newAgent);
    }

    public void addWall(int row, int col) {
        //System.out.println(row + "," + col);
        this.cells[row][col].setWall(true);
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
                    str.append(cell.getAgent().getName());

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
