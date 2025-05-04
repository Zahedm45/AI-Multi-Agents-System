import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.*;

public class LevelSplit {
    int initAgentSize;
    State initState;
    //State curState;
    Cell[] initCells;
    StaticValueKeeper initStaticVal;
    ArrayList<Action[]> jointActions = new ArrayList<>(200);
    ArrayList<Goal> solvedGoals = new ArrayList<>();
    //ArrayList<Goal> pathBlockingGoals;



    BoxByColorAndName obj1;
    Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName;
    EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor;
    EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor;
    AgentsAndBoxesWithoutGoal obj2;
    Char2ObjectOpenHashMap<AgentWithPos> agentByName;
    ArrayList<BoxWithPos> boxesWithoutGoal;
    TreeSet<AgentWithPos> agentsWithoutGoal;
    Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx;
    Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx;
    Goal[] goals;


    public LevelSplit(State initState) {
        this.initState = initState;
        initAgentSize = initState.agentPos.length;
        this.initCells = State.cells;
        initStaticVal = new StaticValueKeeper();
        //this.pathBlockingGoals = new ArrayList<>(State.goals.length / 4);



    }



    public Action[][] search() {


        Cell[] cellsWithoutGoals = Util.duplicateCellsWithoutGoals(State.cells);
        State curState = initState;

        setLockForAllAgentsAndBoxes(curState);

        List<int[]> subLevels = Util.getSubLevelSizes();
        int sizeCounter = 0;
        for (int[] levelSize : subLevels) {
            sizeCounter++;
            boolean isLast = sizeCounter == subLevels.size();
            curState = solveCurLevel(levelSize, curState, sizeCounter, cellsWithoutGoals, isLast);

        }

        return extractPlan(initStaticVal);
    }

    State solveCurLevel(int[] levelSize, State state, int sizeCounter, Cell[] cells, boolean isLast) {



        obj1 = State.boxesByColorAndName(initState, State.boxes);
        boxesByName = obj1.boxesByName;
        boxesByColor = obj1.boxesByColor;
        agentsByColor = State.agentsByColor(initState, State.agents);
        obj2 = State.boxesWithoutGoal(initState, State.boxes, State.agents, State.goals);
        agentByName = obj2.agentByName;
        ArrayList<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        agentsWithoutGoal = obj2.agentsWithoutGoal;
        agentsByFlatIdx = obj2.agentsByFlatIdx;
        boxesByFlatIdx = obj2.boxesByFlatIdx;
        goals = State.goals;



        int startRow = State.startRow = levelSize[0];
        int startCol = State.startCol = levelSize[1];
        int endRow = State.endRow = levelSize[2];
        int endCol = State.endCol = levelSize[3];

        // Current goals, and their boxes and agents, to be solved in this sub-level
        TreeSet<AgentWithPos> curAgents = new TreeSet<>();
        ArrayList<BoxWithPos> curBoxes = new ArrayList<>();
        ArrayList<Goal> curGoals = new ArrayList<>();
        for (int row = startRow; row <= endRow; row++) {
            for (int col = startCol; col <= endCol; col++) {
                int flatIdx = Util.flattenedIdx(row, col);
                Cell cell = initCells[flatIdx];
                Goal goal = cell.goal();
                if (goal != null) {
                    curGoals.add(goal);
                }

                AgentWithPos agentWithPos = agentsByFlatIdx.get(flatIdx);
                if (agentWithPos != null) curAgents.add(agentWithPos);
                else {
                    BoxWithPos boxWithPos = boxesByFlatIdx.get(flatIdx);
                    if (boxWithPos != null) {
                        curBoxes.add(boxWithPos);
                    }
                }
            }
        }


        for (Goal goal: curGoals) {
            if (goal.type == GoalType.agent) {
                AgentWithPos aWithPos = agentByName.get(goal.name);
                ArrayList<BoxWithPos> agentBoxes = boxesByColor.get(aWithPos.agent.color);
                if (agentBoxes == null || agentBoxes.isEmpty()) {
                    // This agent has no boxes so it go to it's goal.
                    curAgents.add(aWithPos);
                }
            }

            if (goal.type == GoalType.box) {
                // TODO
                Assert.fail("");
            }
        }


        if (curGoals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal to be solved.");
            return state;
        }


        unlockAgentBoxesAndGoals(curAgents, curBoxes, curGoals);

        //State curState = new State(curAgents, curBoxes, curGoals, cells);
        state.printState("Current level(" + sizeCounter + ") to be solve.");
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(state));
        Action[][] currPlan = GraphSearch.search(state, frontier);
        if (currPlan == null) {
            String str = "Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol) +
                    " cannot be solved for now!";
            Print.warn(str);
            return null;
        }

        State solvedState = applyPlan(state, currPlan, State.agents);
        Print.succeeded("Solved level: " + sizeCounter);
        solvedState.printState("");
        solvedGoals.addAll(curGoals);

        IntOpenHashSet goalPosSet = new IntOpenHashSet(curGoals.size());
        for (Goal g: curGoals) {
            g.isLocked = true;
            goalPosSet.add(g.flatIdx);
        }

        int[] agentPos = solvedState.agentPos;
        Agent[] agents = State.agents;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            if (goalPosSet.contains(flatIdx)) {
                agents[i].isLocked = true;
            }

        }

        int[] boxPos = solvedState.boxPos;
        Box[] boxes = State.boxes;
        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            if (goalPosSet.contains(flatIdx)) {
                boxes[i].isLocked = true;
            }
        }

        return state;
    }



    /**
     * Sets walls on the cells of the given agents, boxes, and goals.
     */
    private void setWalls2(Cell[] cells, int[] agentPos, int[] boxPos, ArrayList<Goal> goals) {
/*        for (int i = 0; i < agentPos.length; i++) {
            cells[agentPos[i]].setWall();
        }

        for (int i = 0; i < boxPos.length; i++) {
            cells[boxPos[i]].setWall();
        }*/

        for (Goal g: goals) {
            cells[g.flatIdx].setWall();
        }
    }



    /**
     * Removes the walls for the given agents and boxes.
     */
    private void removeWalls(TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, Cell[] cells) {

        for (AgentWithPos a: agents) {
            cells[a.flatIdx].removeWall();
        }

        for (BoxWithPos b: boxes) {
            cells[b.flatIdx].removeWall();
        }
    }

    private void removeGoals(Goal[] goals, Cell[] cells) {
        for (int i = 0; i < goals.length; i++) {
            cells[goals[i].flatIdx].removeGoal();
        }
    }




    private void setWalls(Cell[] cells, int[] agentPos, int[] boxPos) {
        for (int i = 0; i < agentPos.length; i++) {
            cells[agentPos[i]].setWall();
        }

        for (int i = 0; i < boxPos.length; i++) {
            cells[boxPos[i]].setWall();
        }
    }


    /**
     * Set lock for all agents, boxes, ang goals. Goals are marked as not needed to be solved.
     */
    private void setLockForAllAgentsAndBoxes(State state) {
        Agent[] agents = State.agents;
        for (int i = 0; i < agents.length; i++) {
            agents[i].isLocked = true;
        }

        Box[] boxes = State.boxes;
        for (int i = 0; i < boxes.length; i++) {
            boxes[i].isLocked = true;
        }

        Goal[] goals = State.goals;
        for (int i = 0; i < goals.length; i++) {
            goals[i].isLocked = true;
        }
    }


    private void unlockAgentBoxesAndGoals(TreeSet<AgentWithPos> curAgents, ArrayList<BoxWithPos> curBoxes, ArrayList<Goal> curGoals) {
        for (AgentWithPos a: curAgents) {
            a.agent.isLocked = false;
        }

        for (BoxWithPos b : curBoxes) {
            b.box.isLocked = false;
        }

        for (Goal g : curGoals) {
            g.isLocked = false;
        }

    }



    private void unlockCurAgentsAndBoxes(TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, Cell[] cells) {

        for (AgentWithPos a: agents) {
            cells[a.flatIdx].removeWall();
        }

        for (BoxWithPos b: boxes) {
            cells[b.flatIdx].removeWall();
        }
    }


    private State applyPlan(State state, Action[][] plan, Agent[] agents) {

        for (int i = 0; i < plan.length; i++) {
            Action[] currPlane = plan[i];
            state = new State(state, currPlane);

            // Add to jointActions
            Action[] joinActionToAdd = new Action[initAgentSize];

            for (int j = 0; j < currPlane.length; j++) {
                int agentNum = agents[j].number;
                joinActionToAdd[agentNum] = currPlane[j];
            }

            jointActions.add(joinActionToAdd);
        }

        return state;
    }




    private Action[][] extractPlan(StaticValueKeeper initValues) {
        Action[][] plan = new Action[jointActions.size()][];

        for (int i = 0; i < jointActions.size(); i++) {
            Action[] jointAction = jointActions.get(i);
            for (int j = 0; j < initAgentSize; j++) {
                if (jointAction[j] == null) {
                    jointAction[j] = Action.NoOp;
                }
            }
            plan[i] = jointAction;
        }

        State finalState = initState;
        State.setStaticValues(initValues);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        initState = finalState;
        return plan;
    }


    public boolean isBlockingPath(int row, int col, Cell[] cells) {
        int wallCount = 0;

        boolean up = false, down = false, left = false, right = false;

        if (row > 0) {
            int flatIdx = Util.flattenedIdx(row - 1, col);
            up = cells[flatIdx].isWall();
        }
        if (row < Main.numRows - 1) {
            int flatIdx = Util.flattenedIdx(row + 1, col);
            down = cells[flatIdx].isWall();
        }
        if (col > 0) {
            int flatIdx = Util.flattenedIdx(row, col - 1);
            left = cells[flatIdx].isWall();
        }
        if (col < Main.numCols - 1) {
            int flatIdx = Util.flattenedIdx(row, col + 1);
            right = cells[flatIdx].isWall();
        }

        if (up) wallCount++;
        if (down) wallCount++;
        if (left) wallCount++;
        if (right) wallCount++;

        if (wallCount >= 3) return false;

        // Diagonals
        if (up && right && row > 0 && col < Main.numCols - 1) {
            int flatIdx = Util.flattenedIdx(row - 1, col + 1);
            if (cells[flatIdx].isWall()) return true;
        }

        if (up && left && row > 0 && col > 0) {
            int flatIdx = Util.flattenedIdx(row - 1, col - 1);
            if (cells[flatIdx].isWall()) return true;
        }

        if (down && right && row < Main.numRows - 1 && col < Main.numCols - 1) {
            int flatIdx = Util.flattenedIdx(row + 1, col + 1);
            if (cells[flatIdx].isWall()) return true;
        }

        if ((up && down) || (left && right)) return true;

        return false;
    }





  /*  public boolean isBlockingPath(int row, int col, Cell[] cells) {
        //if (row == 0 && col == 0) return false;
        int wallCount = 0;

        int flatIdx = Util.flattenedIdx(row - 1, col);
        boolean up = cells[flatIdx].isWall();

        flatIdx = Util.flattenedIdx(row + 1, col);
        boolean down = cells[flatIdx].isWall();

        flatIdx = Util.flattenedIdx(row, col - 1);
        boolean left = cells[flatIdx].isWall();

        flatIdx = Util.flattenedIdx(row, col + 1);
        boolean right = cells[flatIdx].isWall();

        if (up) wallCount++;
        if (down) wallCount++;
        if (left) wallCount++;
        if (right) wallCount++;

        // If 3 or more sides are walls, it's not blocking — it's just enclosed
        if (wallCount >= 3) return false;

        if (up && right) {
            // check is diagonal to down left cell free
            flatIdx = Util.flattenedIdx(row + 1, col - 1);
            if (cells[flatIdx].isWall()) return true;
        }

        if (up && left) {
            flatIdx = Util.flattenedIdx(row + 1, col + 1);
            if (cells[flatIdx].isWall()) return true;
        }

        if (down && right) {
            // check is diagonal to down left cell free
            flatIdx = Util.flattenedIdx(row + 1, col - 1);
            if (cells[flatIdx].isWall()) return true;
        }



        // Blockage occurs when walls are directly opposite
        if ((up && down) || (left && right)) return true;

        return false;
    }
*/
}
