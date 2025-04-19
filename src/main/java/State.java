import java.util.*;


public class State {
    private final Cell[][] cells;
    private final Agent[] agents;
    private final HashMap<Color, ArrayList<Box>> boxesByColor;
    static final HashMap<Coordinate, Goal> goalsByCoordinate = new HashMap<>(16, 1.0f);

    public final State parent;
    private final int g; // Depth/cost
    public final Action[] jointAction;
    private int hash = -1;
    private static final Random RNG = new Random(1);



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

    public State(State parent, Action[] jointAction) {
        Cell[][] pCells = parent.cells;
        Cell[][] newCells = new Cell[pCells.length][];

        for (int i = 0; i < pCells.length; i++) {
            newCells[i] = new Cell[pCells[i].length];
            for (int j = 0; j < pCells[i].length; j++) {
                newCells[i][j] = new Cell(pCells[i][j]);
            }
        }
        this.cells = newCells;

        Agent[] pAgents = parent.agents;
        Agent[] newAgents = new Agent[pAgents.length];
        for (int i = 0; i < pAgents.length; i++) {
            newAgents[i] = new Agent(pAgents[i]);
        }
        this.agents = newAgents;

        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(parent.boxesByColor.size(), 1.0f);
        parent.boxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box : boxes) {
                newBoxes.add(new Box(box));
            }
            newBoxesByColor.put(key, newBoxes);
        });
        this.boxesByColor = newBoxesByColor;


        // Set own parameters
        this.parent = parent;
        this.jointAction = Arrays.copyOf(jointAction, jointAction.length);
        this.g = parent.g + 1;

        // Apply each action
        for (int i = 0; i < this.agents.length; ++i) {
            Action action = jointAction[i];

            // TODO
            switch (action.type) {
                case NoOp:
                    break;
                case Move:

            }
        }

    }

    public State(Cell[][] cells, Agent[] agents, HashMap<Color, ArrayList<Box>> boxesByColor,
                 State parent, int g, Action[] jointAction, int hash)
    {
        this.cells = cells;
        this.agents = agents;
        this.boxesByColor = boxesByColor;
        this.parent = parent;
        this.g = g;
        this.jointAction = jointAction;
        this.hash = hash;
    }

    /*---------------------------- Modifier methods -------------------------------*/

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

    public ArrayList<State> getExtendedStates() {
        int numOfAgents = this.agents.length;
        Action[] allActions = Action.values();
        int numActions = allActions.length;

        // Determine list of applicable actions for each individual agent.
        Action[][] applicableActions = new Action[numOfAgents][];

        for (int i = 0; i < numOfAgents; i++) {
            ArrayList<Action> agentActions = new ArrayList<>(numActions);
            Agent agent = agents[i];
            for (Action action: allActions) {
                if (isApplicable(agent, action)) {
                    agentActions.add(action);
                }
            }
            applicableActions[i] = agentActions.toArray(new Action[0]);
        }



        // Iterate over joint actions, check conflict and generate child states.
        Action[] jointAction = new Action[numOfAgents];
        int[] actionsPermutation = new int[numOfAgents];
        ArrayList<State> expandedStates = new ArrayList<>(16);
        while (true) {
            for (int agentNum = 0; agentNum < numOfAgents; ++agentNum) {
                jointAction[agentNum] = applicableActions[agentNum][actionsPermutation[agentNum]];
            }

            if (!this.isConflicting(jointAction)) {
                expandedStates.add(new State(this, jointAction));
            }

            // Advance permutation
            boolean done = false;
            for (int agent = 0; agent < numOfAgents; ++agent) {
                if (actionsPermutation[agent] < applicableActions[agent].length - 1) {
                    ++actionsPermutation[agent];
                    break;
                } else {
                    actionsPermutation[agent] = 0;
                    if (agent == numOfAgents - 1) {
                        done = true;
                    }
                }
            }

            // Last permutation?
            if (done) {
                break;
            }
        }

        // TODO consider avoiding the shuffle.
        Collections.shuffle(expandedStates, State.RNG);
        return expandedStates;
    }

    private boolean isConflicting(Action[] jointAction) {
        int numAgents = agents.length;

        int[] destinationRows = new int[numAgents]; // row of new cell to become occupied by action
        int[] destinationCols = new int[numAgents]; // column of new cell to become occupied by action
        int[] boxRows = new int[numAgents]; // current row of box moved by action
        int[] boxCols = new int[numAgents]; // current column of box moved by action

        // Collect cells to be occupied and boxes to be moved
        for (int i = 0; i < numAgents; ++i) {
            Action action = jointAction[i];
            Agent agent = agents[i];
            int agentRow = agent.row();
            int agentCol = agent.col();
            int boxRow;
            int boxCol;

            switch (action.type) {
                case NoOp:
                    break;

                case Move:
                    destinationRows[i] = agentRow + action.agentRowDelta;
                    destinationCols[i] = agentCol + action.agentColDelta;
                    boxRows[i] = agentRow; // Distinct dummy value
                    boxCols[i] = agentCol; // Distinct dummy value
                    break;
            }
        }


        for (int a1 = 0; a1 < numAgents; ++a1) {
            if (jointAction[a1] == Action.NoOp) {
                continue;
            }

            for (int a2 = a1 + 1; a2 < numAgents; ++a2) {
                if (jointAction[a2] == Action.NoOp) {
                    continue;
                }

                // Moving into same cell?
                if (destinationRows[a1] == destinationRows[a2] && destinationCols[a1] == destinationCols[a2]) {
                    return true;
                }
            }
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

            // TODO all levels contain borders of walls?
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

    public int getG() {
        return g;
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
