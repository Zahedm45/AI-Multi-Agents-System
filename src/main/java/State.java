import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.*;


public class State {
    private final Cell[][] cells;
    private Agent[] agents;
    // TODO consider using array maybe.
    private HashMap<Color, ArrayList<Box>> boxesByColor;
    public final State parent;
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

    //static ArrayList<State> solvedSubGoalStates = new ArrayList<>(0);
    static State currentWorld;

    private static final Random RNG = new Random(1);



    public State(Cell[][] cells, TreeSet<Agent> agents, ArrayList<Box> boxes,
                 ArrayList<Coordinate> walls, ArrayList<Goal> goals) {
        this(cells, agents, boxes, walls);
        State.addGoals(this, goals);
        //ZobristHash.init(this);
    }


    /***
     * No new instances will be create.
     * Remember to add goals separately (in cells and static variables) and reset hash if needed.
     * @param cells
     * @param agents
     * @param boxes
     * @param walls
     */
    public State(Cell[][] cells, TreeSet<Agent> agents, ArrayList<Box> boxes, ArrayList<Coordinate> walls) {
        this.cells = cells;

        // Adds agents
        this.agents = new Agent[agents.size()];
        int i = 0;
        for (Agent agent : agents) {
            this.agents[i] = agent;
            i++;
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

        this.parent = null;
        this.g = 0;
        this.jointAction = null;
    }



    /***
     * This is for generating a new state which is the result of applying the joint-actions.
     * @param parent
     * @param jointAction
     */
    public State(State parent, ApplicableAction[] jointAction) {
        Cell[][] pCells = parent.cells;
        Cell[][] newCells = new Cell[pCells.length][];
        Agent[] newAgents = new Agent[parent.agents.length];

        for (int i = 0; i < pCells.length; i++) {
            newCells[i] = new Cell[pCells[i].length];
            for (int j = 0; j < pCells[i].length; j++) {
                newCells[i][j] = new Cell(pCells[i][j]);
                Cell newCell = newCells[i][j];
                Agent agent = newCell.getAgent();
                if (agent != null) {
                    for (int k = 0; k < parent.agents.length; k++) {
                        if (parent.agents[k].number() == agent.number()) {
                            newAgents[k] = agent;
                        }
                    }

                }
            }
        }
        this.cells = newCells;


        if (Main.DEBUG) {
            for (int i = 0; i < parent.agents.length; i++) {
                if (parent.agents[i] == null) {
                    throw new IllegalStateException("Agent " + i + " is missing from new state.");
                }
            }
        }


        this.agents = newAgents;

        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(parent.boxesByColor.size(), 1.0f);
        parent.boxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box : boxes) {
                Box newBox = this.cells[box.row()][box.col()].getBox();
                if (newBox == null) {
                    Assert.fail("Cell does not have box");
                }
                newBoxes.add(newBox);
            }
            newBoxesByColor.put(key, newBoxes);
        });
        this.boxesByColor = newBoxesByColor;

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
            Cell destCell = this.cells[appAction.destCoords.row()][appAction.destCoords.col()];
            if (action.type == ActionType.Move) {
                updateAgentCell(agent, destCell);
                continue;
            }

            if (action.type == ActionType.Push) {
                int boxCurrRow = agent.row() + action.agentRowDelta;
                int boxCurrCol = agent.col() + action.agentColDelta;
                Cell boxCurrCell = this.cells[boxCurrRow][boxCurrCol];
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
                Box box = this.cells[boxCurrRow][boxCurrCol].getBox();
                Cell agentCurrCell = this.cells[agent.row()][agent.col()];
                pull(agent, destCell, box, agentCurrCell);
            }
        }

        //ZobristHash.init(this);
        if (Main.DEBUG) TestHelper2.checkDataSync(this);

    }

    /***
     * This is mainly for deep-copy
     * @param cells
     * @param agents
     * @param boxesByColor
     * @param parent
     * @param g
     * @param jointAction
     * @param hash
     */
    public State(Cell[][] cells, Agent[] agents, HashMap<Color, ArrayList<Box>> boxesByColor,
                 State parent, int g, ApplicableAction[] jointAction, int hash)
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
        if (destCell.getAgent() != null) {
            System.err.format("G val "+ this.g + "\n");
            this.parent.printState("updateAgentCell");
            Assert.fail("There is already an agent(" + destCell.getAgent().number() +  ") at " + destCell.coords() + ". New agent: " + agent.number());
        }
        if (Main.DEBUG) TestHelper2.checkDataSync(this);
        cells[agent.row()][agent.col()].removeAgent(agent);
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
        cells[box.row()][box.col()].removeBox(box);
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
    public Cell[][] getCells() {
        return cells;
    }

    public Agent[] getAgents() {
        return this.agents;
    }

    public ArrayList<Agent> getAgents(Color color) {
        ArrayList<Agent> agentsToReturn = new ArrayList<>(agents.length);
        for (int i = 0; i < agents.length; i++) {
            if (agents[i].color() == color) {
                agentsToReturn.add(agents[i]);
            }
        }
        return agentsToReturn;
    }

    public Agent getAgent(int agentNum) {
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

    public ArrayList<State> getExpandedStates() {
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
        ArrayList<State> expandedStates = new ArrayList<>(16);
        while (true) {
            for (int i = 0; i < numOfAgents; ++i) {
                jointAction[i] = applicableActions[i][actionsPermutation[i]];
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

        // TODO consider avoiding the shuffling.
        Collections.shuffle(expandedStates, State.RNG);
        return expandedStates;
    }
/*
    private boolean isConflicting(ApplicableAction[] jointAction) {
        int agentLen = agents.length;
*//*        Set<Coordinate> boxSources = new HashSet<>(agentLen);
        Set<Coordinate> boxDests   = new HashSet<>(agentLen);
        Set<Coordinate> agentDests = new HashSet<>(agentLen);*//*
        Set<Coordinate> map = new HashSet<>(agentLen);


        for (int i = 0; i < agentLen; i++) {
            Action action = jointAction[i].action;
            if (action.type == ActionType.NoOp) continue;

            ActionWrapper actionWrapper = ActionWrapper.getActionWrapper(agents[i], action, cells);
            if (!map.add(actionWrapper.agentDest)) return true;

            if (action.type == ActionType.Push || action.type == ActionType.Pull) {
                if (!map.add(actionWrapper.boxSrc)) return true;
                if (!map.add(actionWrapper.boxDest)) return true;
            }
        }

        return false;
    }*/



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



/*                if ((action1.action.type == ActionType.Pull || action1.action.type == ActionType.Push) &&
                        (action2.action.type == ActionType.Pull || action2.action.type == ActionType.Push)) {
                    if (action1.srcBoxCoords == action2.srcBoxCoords) {
                        return true;
                    }
                }*/

/*                if (action1.action.type == ActionType.Pull ||
                        action1.action.type == ActionType.Push ||
                        action2.action.type == ActionType.Pull ||
                        action2.action.type == ActionType.Push) {

                    if (action1.srcBoxCoords == action2.srcBoxCoords ||
                            action1.srcBoxCoords == action2.destCoords
                    ) {
                        return true;
                    }
                }*/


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
            if (State.isConflictingInSubGoalStates(agentCurrRow, agentCurrCol, agent)) {
                return null;
            }
            return new ApplicableAction(action, agent.coords(), agent.coords());
        }

        agentDestRow = agentCurrRow + action.agentRowDelta;
        agentDestCol = agentCurrCol + action.agentColDelta;

        if (action.type == ActionType.Move) {
            if (State.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                return null;
            }


            Cell destCell = cells[agentDestRow][agentDestCol];
            if (destCell.isFree()) {
                return new ApplicableAction(action, destCell.coords(), destCell.coords());
            }
            return null;
        }

        if (action.type == ActionType.Push) {
            boxCurrRow = agentDestRow;
            boxCurrCol = agentDestCol;
            // TODO If all level are not bordered by walls, we need to check for out of bound.
            Box box = cells[boxCurrRow][boxCurrCol].getBox();
            if (box == null || box.color() != agent.color()) {
                return null;
            }
            boxDestRow = boxCurrRow + action.boxRowDelta;
            boxDestCol = boxCurrCol + action.boxColDelta;

/*            if (State.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent) ||
                    State.isConflictingInSubGoalStates(boxDestRow, boxDestCol, box)
            ) {
                return null;
            }*/

            if (State.isConflictingInSubGoalStates(boxDestRow, boxDestCol, box)) {
                return null;
            }

            Cell destCell = cells[boxDestRow][boxDestCol];
            if (destCell.isFree()) {
                return new ApplicableAction(action, destCell.coords(), box.coords());
            }
            return null;
        }

        if (action.type == ActionType.Pull) {

            // TODO all levels contain borders of walls?

            Cell destCell = cells[agentDestRow][agentDestCol];
            if (!destCell.isFree()) {
                return null;
            }

            boxCurrRow = agentCurrRow - action.boxRowDelta;
            boxCurrCol = agentCurrCol - action.boxColDelta;
            Box box = cells[boxCurrRow][boxCurrCol].getBox();


            // Checks if a box exists
            if (box != null) {
                if (box.color() == agent.color()) {
/*                    if (State.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent) ||
                            State.isConflictingInSubGoalStates(agentCurrRow, agentCurrCol, box)
                    ) {
                        return null;
                    }*/
                    if (State.isConflictingInSubGoalStates(agentDestRow, agentDestCol, agent)) {
                        return null;
                    }

                    return new ApplicableAction(action, destCell.coords(), box.coords());
                }
            }

        }

        // Unreachable:
        return null;
    }


    public Color getBoxColor(Goal goal) {
        for (ArrayList<Box> boxes: boxesByColor.values()) {
            for (Box box: boxes) {
                if (box.name() == goal.name()) return box.color();
            }
        }
        return null;
    }


    public ArrayList<Box> getBoxes(Color color) {
        return boxesByColor.get(color);
    }

    // TODO Probably add another hashmap to store boxes name wise.
    public ArrayList<Box> getBoxes(char name) {
       ArrayList<Box> boxes = new ArrayList<>();

        for (ArrayList<Box> currBoxes: boxesByColor.values()) {
            for (Box currBox : currBoxes) {
                if (currBox.name() == name) {
                    boxes.add(currBox);
                }
            }
        }
        if (boxes.size() == 0) return null;
        return boxes;
    }



    public ArrayList<Box> getBoxes(Color color, char name) {
        ArrayList<Box> boxes = boxesByColor.get(color);
        if (boxes != null) {
            ArrayList<Box> results = new ArrayList<>();
            for (Box box : boxes) {
                if (box.name() == name) {
                    results.add(box);
                }
            }
            return results;
        }
        return null; // color not found or no box with matching name
    }

    public boolean isGoalState(){
        // TODO Find a way to pre-compute the number of completed goal
        // TODO Need to test this method
        int counter = 0;
        for (Goal goal: State.goalsByCoordinate.values()) {

            if (goal.type() == GoalType.box) {
                Box box = cells[goal.coords().row()][goal.coords().col()].getBox();
                if (box == null) continue;

                if (box.name() == goal.name()) {
                    counter++;
                }

            } else if (goal.type() == GoalType.agent) {
                Agent agent = cells[goal.coords().row()][goal.coords().col()].getAgent();
                if (agent == null) continue;

                if (agent.getNumberChar() == goal.name()) {
                    counter++;
                }
            }
        }

        return counter == State.goalsByCoordinate.size();
    }


    public ApplicableAction[][] extractPlan() {
        ApplicableAction[][] plan = new ApplicableAction[this.g][];
        State state = this;
        while (state.jointAction != null) {
            plan[state.g - 1] = state.jointAction;
            state = state.parent;
        }
        return plan;
    }


    public HashMap<Color, ArrayList<Box>> getAllBoxesByColor() {
        return boxesByColor;
    }


    public void printState(String msg) {
        StringBuilder str = new StringBuilder();
        str.append("\n");
        str.append(msg + "\n  ");

        for (int i = 0; i < cells[0].length; i++) {
            str.append(i % 10); // gets only the last digit of i
        }
        str.append("\n");

        for (int row = 0; row < cells.length; row++) {
            str.append(row % 10 + " ");

            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];

                if (cell.isGoalCell() && cell.isFree()) {
                    Goal goal = State.goalsByCoordinate.get(cell.coords());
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
                    for (Box currBox: boxesByColor.get(box.color())) {
                        if (currBox == box) {
                            str.append(box.name());
                            found = true;
                        }
                    }
                    if (!found) {
                        Assert.fail("Box exits in cell, but doesn't in variable BoxesByColor.");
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

/*    @Override
    public int hashCode() {
        if (this.hash != -1) {
            return this.hash;
        }

        this.hash = updateHash();
        return this.hash;
    }*/

    @Override
    public int hashCode() {
        if (this.hash != -1) {
            return this.hash;
        }

        long hashVal = 0L;

        for (Agent agent : agents) {
            if (agent != null) {
                hashVal ^= ZobristHash.agentHash[agent.number()][agent.row()][agent.col()];
            }
        }

        for (ArrayList<Box> boxList : boxesByColor.values()) {
            for (Box box : boxList) {
                int idx = ZobristHash.boxCharToIndex.get(box.name());
                hashVal ^= ZobristHash.boxHash[idx][box.row()][box.col()];
            }
        }

        this.hash = (int)(hashVal ^ (hashVal >>> 32)); // Collapse to 32-bit
        return this.hash;
    }


/*    @Override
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

                if (c1.isGoalCell() != c2.isGoalCell()) {
                    return false;
                }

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
    }*/

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        State other = (State) obj;

        if (this.hashCode() != other.hashCode())   // different Z-hash ⇒ not equal
            return false;

        /*------------- If len of agents are not the same -----------------*/
        if (this.agents.length != other.agents.length) return false;

        for (int i = 0; i < agents.length; ++i) {
            Agent a1 = this.agents[i];
            Agent a2 = other.agents[i];
            if (a1.number() != a2.number() || a1.coords() != a2.coords()){
                return false;
            }
        }

        /*------------------ boxes --------------------------*/
        if (this.boxesByColor.size() != other.boxesByColor.size()) return false;

        for (Map.Entry<Color, ArrayList<Box>> e : this.boxesByColor.entrySet()) {
            ArrayList<Box> list1 = e.getValue();
            ArrayList<Box> list2 = other.boxesByColor.get(e.getKey());
            if (list2 == null || list1.size() != list2.size()) return false;

            for (int k = 0; k < list1.size(); ++k) {
                Box b1 = list1.get(k);
                Box b2 = list2.get(k);
                if (b1.name() != b2.name() || b1.coords()  != b2.coords()) {
                    return false;
                }
            }
        }

        return true;
    }


    private void updateAgentCellOnCurrentWorldState(Agent agent, Cell destCell) {
        cells[agent.row()][agent.col()].removeAgent(agent);
        destCell.setAgentToOnlyCurrentWorldState(agent);
    }

    private void updateBoxCellOnCurrentWorldState(Box box, Cell destCell) {
        cells[box.row()][box.col()].removeBox(box);
        destCell.setBoxToOnlyCurrentWorldState(box);
    }

    private void addBoxOnCurrentWorldState(Box box) {
        Cell destCell = cells[box.row()][box.col()];
        if (Main.DEBUG && !destCell.isFree()) {
            Box b = destCell.getBox();
            if (b != null && b.color() != box.color()) Assert.fail("There is a box of different color");
            Agent a = destCell.getAgent();
            if(a != null && a.color() != box.color()) Assert.fail("There is an agent of different color");
        }
        destCell.setBox(box);
        boxesByColor.computeIfAbsent(box.color(), k -> new ArrayList<>()).add(box);
    }

    void addAgentsAndBoxesFromCurrentWorldState(
            Agent[] newAgents, HashMap<Color, ArrayList<Box>> newBoxesByColor
    ) {

        for (ArrayList<Box> boxes : newBoxesByColor.values()) {
            for (Box box: boxes) {
                State.currentWorld.addBoxOnCurrentWorldState(box);
            }
        }

        if (newAgents.length == 0) return;

        for (int i = 0; i < newAgents.length; i++) {
            Agent agent = newAgents[i];
            Cell destCell = cells[agent.row()][agent.col()];
            if (Main.DEBUG && !destCell.isFree()) {
                Box b = destCell.getBox();
                if (b != null && b.color() != agent.color()) Assert.fail("There is a box of different color");
                Agent a = destCell.getAgent();
                if(a != null && a.color() != agent.color()) Assert.fail("There is an agent of different color");
            }
            destCell.setAgentToOnlyCurrentWorldState(agent);

        }

        TreeSet<Agent> agentSet = new TreeSet<>(Arrays.asList(newAgents));
        if (this.agents != null) {
            for (Agent agent : this.agents) {
                if (!agentSet.add(agent)) {
                    Assert.warn("Duplicate from old agents: " + agent);
                    cells[agent.row()][agent.col()].removeAgentWithHashNumCheck(agent);
                }
            }
        }

        this.agents = agentSet.toArray(new Agent[0]);
    }



    /*  -------------------------------------------- Static Methods ---------------------------------------------- */

    public static void addGoals(State state, Goal[] goals) {
        State.addGoals(state, new ArrayList<>(Arrays.asList(goals)));
    }

    public static void addGoals(State state, ArrayList<Goal> goalsToAdd) {
        int goalLen = goalsToAdd.size();
        Cell[][] cells = state.getCells();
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
                Agent agent = state.getAgent(Util.charToInt(goal.name()));
                if (Main.DEBUG && agent == null) Assert.fail("Agent is null for goal: " + goal);
                goalsByColorToAdd.computeIfAbsent(agent.color(), k -> new ArrayList<>()).add(goal);

            } else if (goal.type() == GoalType.box) {
                boxGoalsList.add(goal);
                Color color = state.getBoxColor(goal);
                if (Main.DEBUG && color == null) Assert.fail("There is a box-goal without box. Goal: " + goal);
                goalsByColorToAdd.computeIfAbsent(color, k -> new ArrayList<>()).add(goal);

            } else  {
                Assert.fail("Goal type not recognized!");
            }

            // Marks the cell as an agent-goal cell
            cells[goal.coords().row()][goal.coords().col()].setGoal(goal);
        }

        Goal[] agentGoals = agentGoalsList.toArray(new Goal[0]);
        Goal[] boxGoals = boxGoalsList.toArray(new Goal[0]);

        State.goals = goals;
        State.goalsByCoordinate = goalsByCoordinate;
        State.goalsByName = goalsByName;
        State.agentGoals = agentGoals;
        State.boxGoals = boxGoals;
        State.goalsByColor = goalsByColorToAdd;

        // A simple test
        if (Main.DEBUG) TestHelper2.addGoalsMethodTest(state);
    }

    public static ArrayList<Goal> goals(Color color) {
        return State.goalsByColor.get(color);
    }
    public static HashMap<Color, ArrayList<Goal>> goalsByColor() {
        return State.goalsByColor;
    }


    public static Goal[] goals() {
        return State.goals;
    }

    public static Goal[] agentGoals() {
        return State.agentGoals;
    }

    public static Goal[] boxGoals() {
        return State.boxGoals;
    }


    public static HashMap<Coordinate, Goal> goalsByCoords() {
        return State.goalsByCoordinate;
    }

    public static Goal getGoal(Coordinate coords) {
        return State.goalsByCoordinate.get(coords);
    }

    public static HashMap<Character, ArrayList<Goal>> goalsByName() {
        return State.goalsByName;
    }

    public static ArrayList<Goal> getGoals(char name) {
        return State.goalsByName.get(name);
    }

/*    public static void initializeSets(Cell[][] cells) {
        int size = 100;
        IntOpenHashSet[][] sets = new IntOpenHashSet[cells.length][];
        for (int row = 0; row < cells.length; row++) {
            sets[row] = new IntOpenHashSet[cells[row].length];
            for (int col = 0; col < cells[row].length; col++) {
                sets[row][col] = new IntOpenHashSet(size);
            }
        }
        State.sets = sets;
    }*/

    public static boolean isConflictingInSubGoalStates(int row, int col, Agent agent) {
        if (State.currentWorld == null) return false;
        Cell cell = State.currentWorld.cells[row][col];
        if (!cell.isFree() && !cell.isItMe(agent)) {
            return true;
        }
        return false;
    }


    public static boolean isConflictingInSubGoalStates(int row, int col, Box box) {
        if (State.currentWorld == null) return false;
        Cell cell = State.currentWorld.cells[row][col];
        if (!cell.isFree() && !cell.isItMe(box)) {
            return true;
        }
        return false;
    }

    static void addStaticValues(StaticValKeeper valKeeper, State state) {
/*        State.goalsByCoordinate = valKeeper.goalsByCoordinate;
        State.goalsByName = valKeeper.goalsByName;
        State.goalsByColor = valKeeper.goalsByColor;
        State.agentGoals = valKeeper.agentGoals;
        State.boxGoals = valKeeper.boxGoals;
        State.goals = valKeeper.goals;*/

        ArrayList<Goal> goals = new ArrayList<>(Arrays.asList(valKeeper.goals));
        State.addGoals(state, goals);
    }

    static void removeAgentsAndBoxesFromCurrentWorldState(TreeSet<Agent> agents, ArrayList<Box> boxes) {
        State state = State.currentWorld;
        Cell[][] cells = state.getCells();
        Agent[] agents2 = state.agents;
        IntSet set = new IntOpenHashSet();
        for (Agent curr: agents) {
            set.add(curr.number());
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

        State.currentWorld.agents = agentToStayList.toArray(new Agent[0]);

        // Boxes
        IntSet boxIdsToRemove = new IntOpenHashSet();
        for (Box box: boxes) {
            boxIdsToRemove.add(box.hashCode());
        }

        state.boxesByColor.forEach((color, boxList) -> {
            Iterator<Box> iterator = boxList.iterator();
            while (iterator.hasNext()) {
                Box box = iterator.next();
                if (boxIdsToRemove.contains(box.hashCode())) {
                    // TODO remove will not allow if they are not the same reference
                    cells[box.row()][box.col()].removeBoxWithHashCheck(box);
                    iterator.remove();
                }
            }
        });
    }


    static void updateCurrentWorld(State newInfo) {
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
    }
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
        this.goalsByCoordinate = State.goalsByCoords();
        this.goalsByName = State.goalsByName();
        this.goalsByColor = State.goalsByColor();
        this.agentGoals = State.agentGoals();
        this.boxGoals = State.boxGoals();
        this.goals = State.goals();
    }
}