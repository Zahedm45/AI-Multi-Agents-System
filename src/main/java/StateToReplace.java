import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.*;


public class StateToReplace {
    static Cell[][] cells;
    private Agent[] agents;
    // Boxes must be in same order as in it's parent
    private Box[] boxes;
    public final StateToReplace parent;
    private final int g; // Depth/cost
    public final ApplicableAction[] jointAction;
    private int hash = -1;


    // Static values
    private static HashMap<Coordinate, Goal> goalsByCoordinate = null;
    // TODO goalsByName cannot be used as there might be multiple goals with the same name.
    private static HashMap<Character, ArrayList<Goal>> goalsByName = null;
    private static  HashMap<Color, ArrayList<Goal>> goalsByColor = null;
    private static Goal[] agentGoals;
    private static Goal[] boxGoals;
    private static Goal[] goals;

    static StateToReplace currentWorld;
    private static final Random RNG = new Random(1);



    public StateToReplace(Cell[][] cells, TreeSet<Agent> agents, ArrayList<Box> boxes,
                          ArrayList<Coordinate> walls, ArrayList<Goal> goals) {
        this(cells, agents, boxes, walls);
        StateToReplace.addGoals(this, goals);
    }


    /***
     * No new instances will be create.
     * Remember to add goals separately (in cells and static variables) and reset hash if needed.
     * @param cells
     * @param agents
     * @param boxes
     * @param walls
     */
    public StateToReplace(Cell[][] cells, TreeSet<Agent> agents, ArrayList<Box> boxes, ArrayList<Coordinate> walls) {
        StateToReplace.cells = cells;

        // Adds agents
        this.agents = new Agent[agents.size()];
        int i = 0;
        for (Agent agent : agents) {
            this.agents[i] = agent;
            StateToReplace.cells[agent.row()][agent.col()].setAgent(agent);
            i++;
        }

        // Adds boxes
        this.boxes = new Box[boxes.size()];
        i = 0;
        for (Box box : boxes) {
            this.boxes[i] = box;
            cells[box.row()][box.col()].setBox(box);
            i++;
        }


        // Walls
        for (Coordinate cord : walls) {
            cells[cord.row()][cord.col()].setWall();
        }

        this.parent = null;
        this.g = 0;
        this.jointAction = null;
    }



    /***
     * This is for generating a new state which is the result of applying the joint-actions.
     * @param parent
     * @param jointAction
     */
    public StateToReplace(StateToReplace parent, ApplicableAction[] jointAction) {
        Cell[][] cells = StateToReplace.cells;
        for (int row = 0; row < cells.length; row++) {
            for (int col = 0; col < cells[row].length; col++) {
                cells[row][col].removeAgentAndBox();
            }
        }

        Agent[] parentAgents = parent.agents;
        Agent[] newAgents = new Agent[parent.agents.length];
        for (int i = 0; i < parentAgents.length; i++) {
            Agent agent = new Agent(parentAgents[i]);
            newAgents[i] = agent;
            cells[agent.row()][agent.col()].setAgent(agent);
        }
        this.agents = newAgents;


        Box[] parentBoxes = parent.boxes;
        Box[] boxes = new Box[parentBoxes.length];
        for (int i = 0; i < parentBoxes.length; i++) {
            Box box = new Box(parentBoxes[i]);
            boxes[i] = box;
            cells[box.row()][box.col()].setBox(box);
        }
        this.boxes = boxes;

        StateToReplace.cells = cells;




/*        Cell[][] parentCells = parent.cells;
        Cell[][] newCells = new Cell[parentCells.length][];

        for (int i = 0; i < parentCells.length; i++) {
            Cell[] parentRow = parentCells[i];
            Cell[] newRow = new Cell[parentRow.length];
            newCells[i] = newRow;

            for (int j = 0; j < parentRow.length; j++) {
                Cell parentCell = parentRow[j];
                Cell cell = new Cell(parentCell.coords());
                if (parentCell.isWall()) {
                    cell.setWall();

                } else if (parentCell.isGoalCell()) {
                    cell.setGoal(parentCell.goalType());
                }
                newRow[j] = cell;
            }
        }

        this.cells = newCells;*/

/*        Agent[] parentAgents = parent.agents;
        Agent[] newAgents = new Agent[parent.agents.length];
        for (int i = 0; i < parentAgents.length; i++) {
            Agent agent = new Agent(parentAgents[i]);
            newAgents[i] = agent;
            this.cells[agent.row()][agent.col()].setAgent(agent);
        }
        this.agents = newAgents;*/


/*
        Box[] parentBoxes = parent.boxes;
        Box[] boxes = new Box[parentBoxes.length];
        for (int i = 0; i < parentBoxes.length; i++) {
            Box box = new Box(parentBoxes[i]);
            boxes[i] = box;
            this.cells[box.row()][box.col()].setBox(box);
        }
        this.boxes = boxes;
*/


        if (Main.DEBUG) {
            for (int i = 0; i < parent.agents.length; i++) {
                if (parent.agents[i] == null) {
                    throw new IllegalStateException("Agent " + i + " is missing from new state.");
                }
            }
        }


        // Set own parameters
        this.parent = parent;
        this.jointAction = Arrays.copyOf(jointAction, jointAction.length);
        this.g = parent.g + 1;

        // Apply each action
        for (int i = 0; i < this.jointAction.length; i++) {
            ApplicableAction appAction = this.jointAction[i];
            Action action = appAction.action;
            if (action.type == ActionType.NoOp) continue;
            Agent agent = this.agents[i];
            Cell destCell = StateToReplace.cells[appAction.destCoords.row()][appAction.destCoords.col()];
            if (action.type == ActionType.Move) {
                updateAgentCell(agent, destCell);
                continue;
            }

            if (action.type == ActionType.Push) {
                int boxCurrRow = agent.row() + action.agentRowDelta;
                int boxCurrCol = agent.col() + action.agentColDelta;
                Cell boxCurrCell = cells[boxCurrRow][boxCurrCol];
                Box box = boxCurrCell.getBox();
                if (box == null && Main.DEBUG) {
                    this.printState("Statr constactor");
                    System.err.format("Joint action " + Arrays.toString(jointAction));
                    Assert.fail("Box is null");
                }
                push(agent, boxCurrCell, box, destCell);
                continue;
            }

            if (action.type == ActionType.Pull) {
                int boxCurrRow = agent.row() - action.boxRowDelta;
                int boxCurrCol = agent.col() - action.boxColDelta;
                Box box = cells[boxCurrRow][boxCurrCol].getBox();
                Cell agentCurrCell = cells[agent.row()][agent.col()];
                pull(agent, destCell, box, agentCurrCell);
            }
        }

        if (Main.DEBUG) TestHelper2.checkDataSync(this);

    }

    /***
     * This is mainly for deep-copy used in Util
     * @param cells
     * @param agents
     * @param boxes
     * @param parent
     * @param g
     * @param jointAction
     * @param hash
     */
    public StateToReplace(Cell[][] cells, Agent[] agents, Box[] boxes,
                          StateToReplace parent, int g, ApplicableAction[] jointAction, int hash)
    {
        StateToReplace.cells = cells;
        this.agents = agents;
        this.boxes = boxes;
        this.parent = parent;
        this.g = g;
        this.jointAction = jointAction;
        this.hash = hash;
    }

    /*---------------------------- Modifier methods -------------------------------*/

    public void updateAgentCell(Agent agent, Cell destCell) {
        if (destCell.getAgent() != null) {
            System.err.format("G val "+ this.g + "\n");
            this.parent.printState("updateAgentCell");
            Assert.fail("There is already an agent(" + destCell.getAgent().number() +  ") at " + destCell.coords() + ". New agent: " + agent.number());
        }
        if (Main.DEBUG) TestHelper2.checkDataSync(this);
        StateToReplace.cells[agent.row()][agent.col()].removeAgent(agent);
        destCell.setAgent(agent);
        hash = -1;
        if (Main.DEBUG) TestHelper2.checkDataSync(this);
    }

    public void updateBoxCell(Box box, Cell destCell) {
        if (destCell.getBox() != null) {
            this.printState("updateBoxCell");
            Assert.warn(this.g + "");
            Assert.fail("There is already a box at " + destCell.coords());
        }
        if (Main.DEBUG) TestHelper2.checkDataSync(this);
        StateToReplace.cells[box.row()][box.col()].removeBox(box);
        destCell.setBox(box);
        hash = -1;
        if (Main.DEBUG) TestHelper2.checkDataSync(this);
    }


    public void push(Agent agent, Cell agentDestCell, Box box, Cell boxDestCell) {
        if (box == null) {
            this.parent.printState("Update Box Cell");
        }
        updateBoxCell(box, boxDestCell);
        updateAgentCell(agent, agentDestCell);
    }

    public void pull(Agent agent, Cell agentDestCell, Box box, Cell boxDestCell) {
        if (box == null) {
            this.parent.printState("Update Box Cell");
        }
        updateAgentCell(agent, agentDestCell);
        updateBoxCell(box, boxDestCell);
    }

    private void hashUpdateNeeded() {
        if (hash != -1) {
            hash = -1;
        }
    }



    /*---------------------------- Getter methods ------------------------------*/
    public Cell[][] cells() {
        return StateToReplace.cells;
    }

    public Agent[] agents() {
        return this.agents;
    }

    public ArrayList<Agent> agents(Color color) {
        ArrayList<Agent> agentsToReturn = new ArrayList<>(agents.length);
        for (int i = 0; i < agents.length; i++) {
            if (agents[i].color() == color) {
                agentsToReturn.add(agents[i]);
            }
        }
        return agentsToReturn;
    }

    public Agent agent(int agentNum) {
        for (int i = 0; i < agents.length; i++) {
            if (agents[i].number() == agentNum) {
                return agents[i];
            }
        }
        //return this.agents[agentNum];
        if (Main.DEBUG) Assert.fail("Agent not found for number " + agentNum);
        return null;
    }


    boolean isValidCoords(int row, int col) {
        if (row >= 0 && row < Main.numRows && col >= 0 && col < Main.numCols) {
            return true;
        }
        return false;
    }

    public ArrayList<StateToReplace> getExpandedStates() {
        int numOfAgents = this.agents.length;
        Action[] allActions = Action.values();
        int numActions = allActions.length;

        // Determine list of applicable actions for each individual agent.
        ApplicableAction[][] applicableActions = new ApplicableAction[numOfAgents][];

        for (int i = 0; i < numOfAgents; i++) {
            ArrayList<ApplicableAction> agentActions = new ArrayList<>(numActions);
            Agent agent = agents[i];
            for (Action action: allActions) {
                ApplicableAction applicableAction = isApplicable(agent, action);
                if (applicableAction != null) {
                    agentActions.add(applicableAction);
                }
            }
            applicableActions[i] = agentActions.toArray(new ApplicableAction[0]);
        }

        // Iterate over joint actions, check conflict and generate child states.
        ApplicableAction[] jointAction = new ApplicableAction[numOfAgents];
        int[] actionsPermutation = new int[numOfAgents];
        ArrayList<StateToReplace> expandedStateToReplaces = new ArrayList<>(16);
        while (true) {
            for (int i = 0; i < numOfAgents; ++i) {
                jointAction[i] = applicableActions[i][actionsPermutation[i]];
            }

            if (!this.isConflicting(jointAction)) {
                expandedStateToReplaces.add(new StateToReplace(this, jointAction));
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

        // TODO consider avoiding the shuffling.
        Collections.shuffle(expandedStateToReplaces, StateToReplace.RNG);
        return expandedStateToReplaces;
    }

    private boolean isConflicting(ApplicableAction[] jointAction) {

        for (int i = 0; i < jointAction.length; i++) {
            ApplicableAction action1 = jointAction[i];
            if (action1.action.type == ActionType.NoOp) continue;

            for (int j = i +1; j < jointAction.length; j++) {
                ApplicableAction action2 = jointAction[j];
                if (action2.action.type == ActionType.NoOp) continue;

                if (action1.action.type == ActionType.Move && action2.action.type == ActionType.Move) {
                    if (action1.destCoords == action2.destCoords) {
                        return true;
                    }
                    continue;
                }

                if (action1.srcBoxCoords == action2.srcBoxCoords ||
                        action1.srcBoxCoords == action2.destCoords ||
                        action1.destCoords == action2.srcBoxCoords ||
                        action1.destCoords == action2.destCoords
                ) return true;

            }
        }
        return false;
    }



    public ApplicableAction isApplicable(Agent agent, Action action) {
        int agentCurrRow = agent.row();
        int agentCurrCol = agent.col();
        int agentDestRow, agentDestCol;

        int boxCurrRow, boxCurrCol;
        int boxDestRow, boxDestCol;

        if (action.type == ActionType.NoOp) {
            if (StateToReplace.isConflictingInSubGoalStates(agentCurrRow, agentCurrCol, agent)) {
                return null;
            }
            return new ApplicableAction(action, agent.coords(), agent.coords());
        }

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;

        if (action.type == ActionType.Move) {
            if (StateToReplace.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                return null;
            }


            Cell destCell = StateToReplace.cells[agentDestRow][agentDestCol];
            if (destCell.isFree()) {
                return new ApplicableAction(action, destCell.coords(), destCell.coords());
            }
            return null;
        }

        if (action.type == ActionType.Push) {
            boxCurrRow = agentDestRow;
            boxCurrCol = agentDestCol;
            // TODO If all level are not bordered by walls, we need to check for out of bound.
            Box box = StateToReplace.cells[boxCurrRow][boxCurrCol].getBox();
            if (box == null || box.color() != agent.color()) {
                return null;
            }
            boxDestRow = boxCurrRow + action.boxRowDelta;
            boxDestCol = boxCurrCol + action.boxColDelta;

            if (StateToReplace.isConflictingInSubGoalStates(boxDestRow, boxDestCol, box)) {
                return null;
            }

            Cell destCell = StateToReplace.cells[boxDestRow][boxDestCol];
            if (destCell.isFree()) {
                return new ApplicableAction(action, destCell.coords(), box.coords());
            }
            return null;
        }

        if (action.type == ActionType.Pull) {

            // TODO all levels contain borders of walls?

            Cell destCell = StateToReplace.cells[agentDestRow][agentDestCol];
            if (!destCell.isFree()) {
                return null;
            }

            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            Box box = StateToReplace.cells[boxCurrRow][boxCurrCol].getBox();


            // Checks if a box exists
            if (box != null) {
                if (box.color() == agent.color()) {
                    if (StateToReplace.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                        return null;
                    }
                    return new ApplicableAction(action, destCell.coords(), box.coords());
                }
            }
        }
        return null;
    }


    public Color getBoxColor(Goal goal) {
        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i].name() == goal.name()) return boxes[i].color();
        }
        return null;
    }


    public ArrayList<Box> getBoxes(Color color) {
        ArrayList<Box> boxesToReturn = new ArrayList<>(boxes.length);
        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i].color() == color) boxesToReturn.add(boxes[i]);
        }
        return boxesToReturn;
    }

    // TODO Probably add another hashmap to store boxes name wise.
    public ArrayList<Box> getBoxes(char name) {
       ArrayList<Box> boxesToReturn = new ArrayList<>();
        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i].name() == name) boxesToReturn.add(boxes[i]);
        }
        return boxesToReturn;
    }


    /**
     * This should not be used as there might be multiple boxes with the same color and name.
     * @param color
     * @param name
     * @return
     */
    public ArrayList<Box> getBoxes(Color color, char name) {
        ArrayList<Box> boxesToReturn = new ArrayList<>();
        for (int i = 0; i < boxes.length; i++) {
            if (boxes[i].color() == color && boxes[i].name() == name) {
                boxesToReturn.add(boxes[i]);
            }
        }
        return boxesToReturn;
    }

    public EnumMap<Color, ArrayList<Box>> colorWiseBoxes() {
        EnumMap<Color, ArrayList<Box>> boxMap = new EnumMap<>(Color.class);
        Box[] boxes = this.boxes;
        for (int i = 0; i < boxes.length; i++) {
            Box box = boxes[i];
            boxMap.computeIfAbsent(box.color(), k -> new ArrayList<>(8)).add(new Box(box));
        }
        return boxMap;
    }

    public boolean isGoalState(){
        // TODO Find a way to pre-compute the number of completed goal
        // TODO Need to test this method
        int counter = 0;
        for (Goal goal: StateToReplace.goalsByCoordinate.values()) {

            if (goal.type() == GoalType.box) {
                Box box = StateToReplace.cells[goal.coords().row()][goal.coords().col()].getBox();
                if (box == null) continue;

                if (box.name() == goal.name()) {
                    counter++;
                }

            } else if (goal.type() == GoalType.agent) {
                Agent agent = StateToReplace.cells[goal.coords().row()][goal.coords().col()].getAgent();
                if (agent == null) continue;

                if (agent.getNumberChar() == goal.name()) {
                    counter++;
                }
            }
        }

        return counter == StateToReplace.goalsByCoordinate.size();
    }


    public ApplicableAction[][] extractPlan() {
        ApplicableAction[][] plan = new ApplicableAction[this.g][];
        StateToReplace stateToReplace = this;
        while (stateToReplace.jointAction != null) {
            plan[stateToReplace.g - 1] = stateToReplace.jointAction;
            stateToReplace = stateToReplace.parent;
        }
        return plan;
    }


    public Box[] boxes() {
        return this.boxes;
    }


    public void printState(String msg) {
        StringBuilder str = new StringBuilder();
        str.append("\n");
        str.append(msg + "\n  ");

        for (int i = 0; i < StateToReplace.cells[0].length; i++) {
            str.append(i % 10); // gets only the last digit of i
        }
        str.append("\n");

        for (int row = 0; row < StateToReplace.cells.length; row++) {
            str.append(row % 10 + " ");

            for (int col = 0; col < StateToReplace.cells[row].length; col++) {
                Cell cell = StateToReplace.cells[row][col];

                if (cell.isGoalCell() && cell.isFree()) {
                    Goal goal = StateToReplace.goalsByCoordinate.get(cell.coords());
                    str.append("\033[33m" + goal.name() + "\033[0m");
                }

                if (cell.isFree() && !cell.isGoalCell()) {
                    str.append(" ");

                } else if (cell.getAgent() != null) {
                    Agent agent = cell.getAgent();
                    if (agent.coords() != cell.coords()) {
                        Assert.fail("Cell contains agent, but agent's coords doesn't refer to this cell.");
                    }
                    str.append(agent.number());

                } else if (cell.getBox() != null) {
                    Box box = cell.getBox();
                    if (box.coords() != cell.coords()) {
                        Assert.fail("Cell contains box, but box's coords doesn't refer to this cell.");
                    }

                    boolean found = false;
                    for (int i = 0; i < boxes.length; i++) {
                        if (boxes[i] == box) {
                            str.append(box.name());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        Assert.fail("Box exits in cell, but doesn't in variable boxes.");
                    }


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

    public int g() {
        return g;
    }


    @Override
    public int hashCode() {

        if (this.hash != -1) {
            return this.hash;
        }

        long hashValue = 0L;

        for (Agent agent : agents) {
            if (agent != null) {
                hashValue ^= ZobristHash.agentHash[agent.number()][agent.row()][agent.col()];
            }
        }


        for (Box b : boxes) {
            hashValue ^= ZobristHash.rndForBox(b.name(), b.row(), b.col());
        }

        /* ───────── collapse 64-bit to 32-bit ───────── */
        this.hash = (int) (hashValue ^ (hashValue >>> 32));
        return this.hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        StateToReplace other = (StateToReplace) obj;

        if (this.hashCode() != other.hashCode())
            return false;

        /* ---------- agents ---------- */
        if (this.agents.length != other.agents.length) return false;

        for (int i = 0; i < this.agents.length; i++) {
            Agent a1 = this.agents[i];
            Agent a2 = other.agents[i];
            if (a1.number() != a2.number() || a1.coords() != a2.coords()) {
                return false;
            }
        }

        /* ---------- boxes ---------- */
        if (this.boxes.length != other.boxes.length) return false;

        for (int i = 0; i < this.boxes.length; i++) {
            Box b1 = this.boxes[i];
            Box b2 = other.boxes[i];

            /* same letter AND same location */
            if (b1.name() != b2.name() || b1.coords() != b2.coords()) {
                return false;
            }
        }
        return true;
    }



/*
    private void updateAgentCellOnCurrentWorldState(Agent agent, Cell destCell) {
        cells[agent.row()][agent.col()].removeAgent(agent);
        destCell.setAgentToOnlyCurrentWorldState(agent);
    }

    private void updateBoxCellOnCurrentWorldState(Box box, Cell destCell) {
        cells[box.row()][box.col()].removeBox(box);
        destCell.setBoxToOnlyCurrentWorldState(box);
    }
*/

/*    private void addBoxOnCurrentWorldState(Box box) {
        Cell destCell = cells[box.row()][box.col()];
        if (Main.DEBUG) checkIfDestFree(destCell, box.color());
        destCell.setBox(box);

        boxesByColor.computeIfAbsent(box.color(), k -> new ArrayList<>()).add(box);
    }*/

    void addAgentsAndBoxesInCurrentWorldState(Agent[] newAgents, Box[] newBoxes) {
        for (int i = 0; i < newAgents.length; i++) {
            Agent agent = newAgents[i];
            Cell destCell = StateToReplace.cells[agent.row()][agent.col()];
            if (Main.DEBUG) checkIfDestFree(destCell, agent.color());
            destCell.setAgentToOnlyCurrentWorldState(agent);

        }

        TreeSet<Agent> agentSet = new TreeSet<>(Arrays.asList(newAgents));
        if (this.agents != null) {
            for (Agent agent : this.agents) {
                if (!agentSet.add(agent)) {
                    Assert.warn("Duplicate from old agents: " + agent);
                    StateToReplace.cells[agent.row()][agent.col()].removeAgentWithHashNumCheck(agent);
                }
            }
        }
        this.agents = agentSet.toArray(new Agent[0]);

        if (newBoxes == null || newBoxes.length == 0) return;

        int newLen = this.boxes.length + newBoxes.length;
        Box[] boxes = new Box[newLen];
        int i = 0;
        while (i < this.boxes.length) {
            boxes[i] = this.boxes[i];
            i++;
        }

        while (i < newLen) {
            Box box = newBoxes[i - this.boxes.length];
            Cell destCell = StateToReplace.cells[box.row()][box.col()];
            if (Main.DEBUG) checkIfDestFree(destCell, box.color());
            destCell.setBox(box);
            boxes[i] = box;
            i++;
        }

        this.boxes = boxes;
    }

    private void checkIfDestFree(Cell destCell, Color color) {
        if (!destCell.isFree()) {
            Box b = destCell.getBox();
            if (b != null && b.color() != color) Assert.fail("There is a box of different color");
            Agent a = destCell.getAgent();
            if(a != null && a.color() != color) Assert.fail("There is an agent of different color");
        }
    }


    void removeAgentsAndBoxesFromCurrentWorldState(Agent[] agentsToRemove, Box[] boxesToRemove) {
        StateToReplace stateToReplace = StateToReplace.currentWorld;
        Cell[][] cells = stateToReplace.cells();
        Agent[] agents2 = stateToReplace.agents;
        IntSet set = new IntOpenHashSet();

        for (int i = 0; i < agentsToRemove.length; i++) {
            set.add(agentsToRemove[i].number());
        }

        TreeSet<Agent> agentToStayList = new TreeSet<>();
        for (int i = 0; i < agents2.length; i++) {
            Agent agent = agents2[i];
            if (set.contains(agent.number())) {
                // TODO remove will not allow if they are not the same reference
                cells[agent.row()][agent.col()].removeAgentWithHashNumCheck(agent);
            } else {
                agentToStayList.add(agent);
            }
        }

        StateToReplace.currentWorld.agents = agentToStayList.toArray(new Agent[0]);

        // Boxes
        IntSet boxIdsToRemove = new IntOpenHashSet();
        for (int i = 0; i < boxesToRemove.length; i++) {
            boxIdsToRemove.add(boxesToRemove[i].hash);
        }

        int counter = 0;
        for (int i = 0; i < this.boxes.length; i++) {
            Box box = this.boxes[i];
            if (boxIdsToRemove.contains(box.hash)) {
                cells[box.row()][box.col()].removeBoxWithHashCheck(box);
                this.boxes[i] = null;
                counter++;
            }
        }

        Box[] boxes = new Box[this.boxes.length - counter];
        counter = 0;
        for (int i = 0; i < this.boxes.length; i++) {
            Box box = this.boxes[i];
            if (box != null) {
                boxes[counter] = box;
                counter++;
            }
        }
        this.boxes = boxes;
    }



    /*  -------------------------------------------- Static Methods ---------------------------------------------- */

    public static void addGoals(StateToReplace stateToReplace, Goal[] goals) {
        StateToReplace.addGoals(stateToReplace, new ArrayList<>(Arrays.asList(goals)));
    }

    public static void addGoals(StateToReplace stateToReplace, ArrayList<Goal> goalsToAdd) {
        int goalLen = goalsToAdd.size();
        Cell[][] cells = stateToReplace.cells();
        Goal[] goals = new Goal[goalLen];
        HashMap<Coordinate, Goal> goalsByCoordinate = new HashMap<>(goalLen, 1.0f);
        HashMap<Character, ArrayList<Goal>> goalsByName = new HashMap<>(goalLen, 1.0f);
        ArrayList<Goal> agentGoalsList = new ArrayList<>(goalLen);
        ArrayList<Goal> boxGoalsList = new ArrayList<>(goalLen);
        HashMap<Color, ArrayList<Goal>> goalsByColorToAdd = new HashMap<>(goalLen, 1.0f);

        int i = 0;
        for (Goal goal : goalsToAdd) {
            goals[i] = goal;
            i++;
            goalsByCoordinate.put(goal.coords(), goal);
            goalsByName.computeIfAbsent(goal.name(), k -> new ArrayList<>()).add(goal);

            if (goal.type() == GoalType.agent) {
                agentGoalsList.add(goal);
                Agent agent = stateToReplace.agent(Util.charToInt(goal.name()));
                if (Main.DEBUG && agent == null) Assert.fail("Agent is null for goal: " + goal);
                goalsByColorToAdd.computeIfAbsent(agent.color(), k -> new ArrayList<>()).add(goal);

            } else if (goal.type() == GoalType.box) {
                boxGoalsList.add(goal);
                Color color = stateToReplace.getBoxColor(goal);
                if (Main.DEBUG && color == null) Assert.fail("There is a box-goal without box. Goal: " + goal);
                goalsByColorToAdd.computeIfAbsent(color, k -> new ArrayList<>()).add(goal);

            } else  {
                Assert.fail("Goal type not recognized!");
            }

            // Marks the cell as an agent-goal cell
            cells[goal.coords().row()][goal.coords().col()].setGoal(goal.type());
        }

        Goal[] agentGoals = agentGoalsList.toArray(new Goal[0]);
        Goal[] boxGoals = boxGoalsList.toArray(new Goal[0]);

        StateToReplace.goals = goals;
        StateToReplace.goalsByCoordinate = goalsByCoordinate;
        StateToReplace.goalsByName = goalsByName;
        StateToReplace.agentGoals = agentGoals;
        StateToReplace.boxGoals = boxGoals;
        StateToReplace.goalsByColor = goalsByColorToAdd;

        // A simple test
        if (Main.DEBUG) TestHelper2.addGoalsMethodTest(stateToReplace);
    }

    public static ArrayList<Goal> goals(Color color) {
        return StateToReplace.goalsByColor.get(color);
    }
    public static HashMap<Color, ArrayList<Goal>> goalsByColor() {
        return StateToReplace.goalsByColor;
    }


    public static Goal[] goals() {
        return StateToReplace.goals;
    }

    public static Goal[] agentGoals() {
        return StateToReplace.agentGoals;
    }

    public static Goal[] boxGoals() {
        return StateToReplace.boxGoals;
    }


    public static HashMap<Coordinate, Goal> goalsByCoords() {
        return StateToReplace.goalsByCoordinate;
    }

    public static Goal getGoal(Coordinate coords) {
        return StateToReplace.goalsByCoordinate.get(coords);
    }

    public static HashMap<Character, ArrayList<Goal>> goalsByName() {
        return StateToReplace.goalsByName;
    }

    public static ArrayList<Goal> getGoals(char name) {
        return StateToReplace.goalsByName.get(name);
    }

    public static boolean isConflictingInSubGoalStates(int row, int col, Agent agent) {
        if (StateToReplace.currentWorld == null) return false;
        Cell cell = StateToReplace.currentWorld.cells[row][col];
        if (!cell.isFree() && !cell.isItMe(agent)) {
            return true;
        }
        return false;
    }


    public static boolean isConflictingInSubGoalStates(int row, int col, Box box) {
        if (StateToReplace.currentWorld == null) return false;
        Cell cell = StateToReplace.currentWorld.cells[row][col];
        if (!cell.isFree() && !cell.isItMe(box)) {
            return true;
        }
        return false;
    }

    static void addStaticValues(StaticValKeeper valKeeper, StateToReplace stateToReplace) {
        ArrayList<Goal> goals = new ArrayList<>(Arrays.asList(valKeeper.goals));
        StateToReplace.addGoals(stateToReplace, goals);
    }




    /*static void updateCurrentWorld(State newInfo) {
        State state = State.currentWorld;
        Cell[][] cells = state.getCells();
        Agent[] agents = state.agents;

        Int2ObjectOpenHashMap<Agent> agentMap = new Int2ObjectOpenHashMap<>();
        for (Agent oldAgent : agents) {
            agentMap.put(oldAgent.number(), oldAgent);
        }

        // Update agents
        for (Agent newAgent : newInfo.agents) {
            Agent oldAgent = agentMap.get(newAgent.number());
            if (oldAgent != null) {
                state.updateAgentCellOnCurrentWorldState(oldAgent, cells[newAgent.row()][newAgent.col()]);
            }
        }


        // Update boxes
        newInfo.boxesByColor.forEach((color, newBoxes) -> {
            ArrayList<Box> oldBoxes = state.boxesByColor.get(color);
            if (oldBoxes == null) return;

            Int2ObjectOpenHashMap<Box> oldBoxMap = new Int2ObjectOpenHashMap<>();
            for (Box oldBox : oldBoxes) {
                oldBoxMap.put(oldBox.hashCode(), oldBox);
            }

            for (Box newBox : newBoxes) {
                Box oldBox = oldBoxMap.get(newBox.hashCode());
                if (oldBox != null) {
                    state.updateBoxCellOnCurrentWorldState(oldBox, cells[newBox.row()][newBox.col()]);
                }
            }
        });
    }*/
}



class StaticValKeeper {
    final HashMap<Coordinate, Goal> goalsByCoordinate;
    final HashMap<Character, ArrayList<Goal>> goalsByName;
    final HashMap<Color, ArrayList<Goal>> goalsByColor;
    final Goal[] agentGoals;
    final Goal[] boxGoals;
    final Goal[] goals;

    public StaticValKeeper(HashMap<Coordinate, Goal> goalsByCoordinate, HashMap<Character, ArrayList<Goal>> goalsByName,
                           HashMap<Color, ArrayList<Goal>> goalsByColor, Goal[] agentGoals, Goal[] boxGoals, Goal[] goals) {

        this.goalsByCoordinate = goalsByCoordinate;
        this.goalsByName = goalsByName;
        this.goalsByColor = goalsByColor;
        this.agentGoals = agentGoals;
        this.boxGoals = boxGoals;
        this.goals = goals;
    }

    public StaticValKeeper() {
        this.goalsByCoordinate = StateToReplace.goalsByCoords();
        this.goalsByName = StateToReplace.goalsByName();
        this.goalsByColor = StateToReplace.goalsByColor();
        this.agentGoals = StateToReplace.agentGoals();
        this.boxGoals = StateToReplace.boxGoals();
        this.goals = StateToReplace.goals();
    }
}