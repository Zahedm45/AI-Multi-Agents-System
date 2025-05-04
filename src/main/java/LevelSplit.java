import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.*;

public class LevelSplit {
    int initAgentSize;
    final State __initState;
    State updatedState;
    StaticValueKeeper updatedStaticVal;
    Cell[] initCells;
    StaticValueKeeper initStaticVal;
    ArrayList<Goal> completedGoals = new ArrayList<>();
    IntOpenHashSet completedGoalSet = new IntOpenHashSet(State.goals.length);




    public LevelSplit(State initState) {
        this.__initState = initState;
        this.updatedState = initState;
        initAgentSize = initState.agentPos.length;
        this.initCells = State.cells;
        initStaticVal = new StaticValueKeeper();
        this.updatedStaticVal = new StaticValueKeeper();

    }



    public Action[][] search() {

        List<int[]> subLevels = Util.getSubLevelSizes();
        int sizeCounter = 0;
        for (int[] levelSize : subLevels) {
            sizeCounter++;
            boolean isLast = sizeCounter == subLevels.size();
            solveCurLevel(levelSize, sizeCounter, isLast);
            break;
        }

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        //return curState.extractPlan();
        return null;
    }

    State solveCurLevel(int[] levelSize, int sizeCounter, boolean isLast) {


        BoxByColorAndName obj1 = State.boxesByColorAndName(updatedState, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(updatedState, State.agents);
        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(updatedState, State.boxes, State.agents, State.goals);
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
            return updatedState;
        }



        Cell[] newCells = Util.duplicateCellsWithoutGoals(initCells);
        setWallsForCompletedGoals(newCells, completedGoals);

        setWallsForAllAB(updatedState, newCells);
        removeWallsForCurABG(curAgents, curBoxes, curGoals, newCells);
        //Util.printCell(newCells, curAgents, curBoxes);
        State curState = new State(curAgents, curBoxes, curGoals, newCells);



        curState.printState("Current level(" + sizeCounter + ") to be solve.");
/*        Frontier frontier = new FrontierBestFirst(new HeuristicAStarForLS(updatedState));
        State solvedState = GraphSearch.searchForLS(updatedState, frontier);

        if (solvedState == null) {
            String str = "Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol) +
                    " cannot be solved for now!";
            Print.warn(str);
            return null;
        }

        Print.succeeded("Solved level: " + sizeCounter);
        solvedState.printState("");
        completedGoals.addAll(curGoals);

        for (Goal gwp : curGoals) {
            completedGoalSet.add(gwp.flatIdx);
        }


        // Create new state so that agents and boxes can retrived
        return solvedState;*/
        return null;
    }


    private void setWallsForCompletedGoals(Cell[] cells, ArrayList<Goal> completedGoals) {
        for (Goal goal: completedGoals) {
            cells[goal.flatIdx].setWall();
        }
    }

    private void setWallsForAllAB(State state, Cell[] cells) {
        int[] agentPos = state.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            cells[flatIdx].setWall();
        }

        int[] boxPos = state.boxPos;
        for (int i = 0; i < boxPos.length; i++) {
            cells[boxPos[i]].setWall();
        }
    }


    private void removeWallsForCurABG(TreeSet<AgentWithPos> curAgents,
                                      ArrayList<BoxWithPos> curBoxes,
                                      ArrayList<Goal> curGoals,
                                      Cell[] cells
                                      ) {

        for (AgentWithPos awp: curAgents) {
            cells[awp.flatIdx].removeWall();
        }

        for (BoxWithPos bwp : curBoxes) {
            cells[bwp.flatIdx].removeWall();
        }

        for (Goal goal: curGoals) {
            cells[goal.flatIdx].removeWall();
        }
    }

    /**
     * Set lock for all agents, boxes, ang goals. Goals are marked as not needed to be solved.
     */
  /*  private void lockAllABG(State state) {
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

    private void unlockCurABG(TreeSet<AgentWithPos> curAgents, ArrayList<BoxWithPos> curBoxes, ArrayList<Goal> curGoals) {

        for (AgentWithPos a: curAgents) {
            if (!solvedGoalSet.contains(a.flatIdx)) {
                a.agent.isLocked = false;
            }

        }

        for (BoxWithPos b : curBoxes) {
            if (!solvedGoalSet.contains(b.flatIdx)) {
                b.box.isLocked = false;
            }

        }

        for (Goal g : curGoals) {
            g.isLocked = false;
        }

    }
*/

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
