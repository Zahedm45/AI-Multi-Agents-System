import java.util.ArrayList;
import java.util.HashMap;


public class State {
    private Cell[][] cells;
    private HashMap<Character, Agent> agents;
    private HashMap<String, Box> boxesById;
    private HashMap<Character, ArrayList<Box>> boxesByColor;
    private HashMap<String, AgentGoal> agentGoalsById;
    private HashMap<String, BoxGoal> boxGoalsById;



/*    public State(Cell[][] cells, HashMap<Character, Agent> agents, HashMap<String, Box> boxes) {
        this.cells = cells;
        this.agents = agents;
        //this.boxesById = boxes;
        // TODO add boxes to both hashmap
        this.boxesByColor = new HashMap<>(Utils.MAX_NUM_COLOR);
    }*/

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
        cells[box.getPos().getRow()][box.getPos().getCol()].setBox(box);
    }

    public void addAgent(Agent newAgent) {
        this.agents.put(newAgent.getName(), newAgent);
        this.cells[newAgent.getPos().getRow()][newAgent.getPos().getCol()].setAgent(newAgent);
    }

    public void addWall(int row, int col) {
        //System.out.println(row + "," + col);
        this.cells[row][col].setWall(true);
    }


    public void addAgentGoal(AgentGoal val) {
        if (agentGoalsById == null) {
            agentGoalsById = new HashMap<>();
        }
        agentGoalsById.put(val.getId(), val);
        // Marks the cell as an agent-goal cell
        cells[val.getPos().getRow()][val.getPos().getCol()].setAgentGoal();
    }

    public void addBoxGoal(BoxGoal val) {
        if (boxGoalsById == null) {
            boxGoalsById = new HashMap<>();
        }
        boxGoalsById.put(val.getId(), val);
        // Marks the cell as a box-goal cell
        cells[val.getPos().getRow()][val.getPos().getCol()].setBoxGoal();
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
                    if (cell.isAgentGoalCell()) {
                        AgentGoal agentGoal = agentGoalsById.get(Position.posAsStr(row, col));
                        str.append("\033[33m" + agentGoal.getName() + "\033[0m");
                    }
                    else if (cell.isBoxGoalCell()) {
                        BoxGoal boxGoal = boxGoalsById.get(Position.posAsStr(row, col));
                        str.append("\033[33m" + boxGoal.getName() + "\033[0m");
                    }
                    else throw new RuntimeException("It should not execute");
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
