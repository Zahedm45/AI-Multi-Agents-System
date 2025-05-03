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
    ArrayList<Goal> pathBlockingGoals;

    public LevelSplit(State initState) {
        this.initState = initState;
        initAgentSize = initState.agentPos.length;
        this.initCells = State.cells;
        initStaticVal = new StaticValueKeeper();
        this.pathBlockingGoals = new ArrayList<>(State.goals.length / 4);

    }



    public Action[][] search() {


        Cell[] cellsWithoutGoals = Util.duplicateCellsWithoutGoals(State.cells);
        State curState = initState;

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

        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);
        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        ArrayList<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx = obj2.agentsByFlatIdx;
        Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx = obj2.boxesByFlatIdx;

        Goal[] goals = State.goals;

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
                    if (isBlockingPath(row, col, cells)) {
                        pathBlockingGoals.add(goal);

                    } else curGoals.add(goal);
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

        if (isLast) curGoals.addAll(pathBlockingGoals);

        for (Goal goal: curGoals) {
            if (goal.type == GoalType.agent) {
                AgentWithPos aWithPos = agentByName.get(goal.name);
                ArrayList<BoxWithPos> agentBoxes = boxesByColor.get(aWithPos.agent.color);
                if (agentBoxes == null || agentBoxes.isEmpty()) {
                    // This agent has no boxes so it go to it's goal.
                    curAgents.add(aWithPos);
                }
            }
        }


        if (curGoals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal to be solved.");
            return state;
        }
        // Set walls for all players and boxes
        setWalls(cells, state.agentPos, state.boxPos);
        removeGoals(goals, cells);  // removes all goals
        // Removes walls for the current players
        removeWalls(curAgents, curBoxes, cells);
        setGoals(curGoals, cells);
        //Util.printCell(cellsWithoutGoals, curAgents, curBoxes);

        State curState = new State(curAgents, curBoxes, curGoals, cells);
        curState.printState("Current level(" + sizeCounter + ") to be solve.");
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
        Action[][] currPlan = GraphSearch.search(curState, frontier);
        if (currPlan == null) {
            String str = "Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol) +
                    " cannot be solved for now!";
            Print.warn(str);
            return null;
        }

        State solvedState = applyPlan(curState, currPlan, State.agents);
        Print.succeeded("Solved level: " + sizeCounter);
        solvedState.printState("");
        solvedGoals.addAll(curGoals);

        //BitSet goalPosSet = new BitSet(curGoals.size());
        IntOpenHashSet goalPosSet = new IntOpenHashSet(curGoals.size());
        for (Goal g: curGoals) {
            Cell cell = cells[g.flatIdx];
            cell.setWall();
            goalPosSet.add(g.flatIdx);
        }

        TreeSet<AgentWithPos> newAgentList = new TreeSet<>();

        int[] agentPos = solvedState.agentPos;
        Agent[] agents = State.agents;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            if (goalPosSet.contains(flatIdx)) continue;
            AgentWithPos a = new AgentWithPos(agents[i], flatIdx);
            newAgentList.add(a);
        }

        for (AgentWithPos a : agentByName.values()) {
            newAgentList.add(a);
        }


        ArrayList<BoxWithPos> newBoxList = new ArrayList<>();
        //BitSet bSet = new BitSet(curBoxes.size());

        IntOpenHashSet bSet = new IntOpenHashSet(curBoxes.size());
        int[] boxPos = solvedState.boxPos;
        Box[] boxes = State.boxes;
        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            if (goalPosSet.contains(flatIdx)) continue;
            Box box = boxes[i];
            bSet.add(box.hash);
            BoxWithPos b = new BoxWithPos(box, flatIdx);
            newBoxList.add(b);
        }

        for (ArrayList<BoxWithPos> blist : boxesByColor.values()) {
            for (BoxWithPos b : blist) {
                if (bSet.contains(b.box.hash)) continue;
                newBoxList.add(b);
            }
        }

        ArrayList<Goal> newGoalList = new ArrayList<>();
        for (int i = 0; i < goals.length; i++) {
            Goal g = goals[i];
            if (goalPosSet.contains(g.flatIdx)) continue;
            newGoalList.add(g);
        }

        // State curState = new State(curAgents, curBoxes, curGoals, cells);
        return new State(newAgentList, newBoxList, newGoalList, cells);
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

    private void setGoals(ArrayList<Goal> goals, Cell[] cells) {
        for (Goal g: goals) {
            cells[g.flatIdx].setGoal(g);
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
