import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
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
    ArrayList<Goal> goalsToBeSolved = new ArrayList<>();
    IntOpenHashSet completedGoalFlatIdxSet = new IntOpenHashSet(State.goals.length);
    ArrayList<Action[]> jointActions = new ArrayList<>(200);
    ArrayList<Goal> initGoals;
    Int2ObjectMap<Int2IntMap> distance;




    public LevelSplit(State initState) {
        this.__initState = initState;
        this.updatedState = initState;
        initAgentSize = initState.agentPos.length;
        this.initCells = State.cells;
        initStaticVal = new StaticValueKeeper();
        this.updatedStaticVal = new StaticValueKeeper();
        this.initGoals = new ArrayList<>(State.goals.length);
        Collections.addAll(this.initGoals, State.goals);
        this.distance = Main.distances;
    }



    public Action[][] search() {

        List<int[]> subLevels = Util.getSubLevelSizes(2, 2);
        int sizeCounter = 0;
        for (int[] levelSize : subLevels) {
            sizeCounter++;
            boolean isLast = sizeCounter == subLevels.size();
            solveCurLevel(levelSize, sizeCounter, isLast);
        }

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        return extractPlan(initStaticVal);
    }

    private boolean solveCurLevel(int[] levelSize, int sizeCounter, boolean isLast) {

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
        TreeSet<AgentWithPos> agentsWithPos = obj2.agentWithPos;
        TreeSet<BoxWithPos> boxesWithPos = obj2.boxWithPos;

        BitSet assignedAgents = new BitSet();
        IntOpenHashSet assignedBoxes = new IntOpenHashSet();
        //int[] regionIds = RegionLabelling.labelRegions(cells, Main.numRows, Main.numCols);


        int startRow = State.startRow = levelSize[0];
        int startCol = State.startCol = levelSize[1];
        int endRow = State.endRow = levelSize[2];
        int endCol = State.endCol = levelSize[3];

        // Current goals, and their boxes and agents, to be solved in this sub-level
        TreeSet<AgentWithPos> curAgents = new TreeSet<>();
        TreeSet<BoxWithPos> curBoxes = new TreeSet<>();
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

        if (isLast) curGoals.addAll(goalsToBeSolved);

        ArrayList<Goal> goalsToRemove = new ArrayList<>(curGoals.size());
        for (Goal goal: curGoals) {
            if (goal.type == GoalType.agent) {
                AgentWithPos aWithPos = agentByName.get(goal.name);
                ArrayList<BoxWithPos> agentBoxes = boxesByColor.get(aWithPos.agent.color);
                if (agentBoxes == null || agentBoxes.isEmpty() || isLast) {
                    // This agent has no boxes so it go to it's goal.
                    curAgents.add(aWithPos);
                } else {
                    goalsToBeSolved.add(goal);
                    goalsToRemove.add(goal);
                }
            }

            if (goal.type == GoalType.box) {
                ArrayList<BoxWithPos> boxes = boxesByName.get(goal.name);

                //List<BoxWithPos> bs = new ArrayList<>();

                int shortestDist = Integer.MAX_VALUE;
                BoxWithPos bestBox = null;
                Int2IntMap outerDist = distance.get(goal.flatIdx);
                for (BoxWithPos bwp: boxes) {
                    if (completedGoalFlatIdxSet.contains(bwp.flatIdx) || bwp.isAssigned) continue;
                    int dist = outerDist.get(bwp.flatIdx);
                    if (dist < shortestDist) {
                        shortestDist = dist;
                        bestBox = bwp;
                    }

                }

                if (bestBox == null) {
                    Assert.fail("No box found for goal: " + goal);
                }

                bestBox.isAssigned = true;
                curBoxes.add(bestBox);
                TreeSet<AgentWithPos> agents = agentsByColor.get(bestBox.box.color);
                if (agents != null) {
                    // TODO add only a few agents
                    for (AgentWithPos a : agents) {
                        if (completedGoalFlatIdxSet.contains(a.flatIdx)) continue;
                        curAgents.add(a);
                    }
                }
            }
        }

        curGoals.removeAll(goalsToRemove);

        if (curGoals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal to be solved.");
            return true;
        }



        Cell[] newCells = Util.duplicateCellsWithoutGoals(initCells);
        setWallsForCompletedGoals(newCells, completedGoals);

        setWallsForAllAB(updatedState, newCells);
        removeWallsForCurABG(curAgents, curBoxes, curGoals, newCells);
        //Util.printCell(newCells, curAgents, curBoxes);
        State curState = new State(curAgents, curBoxes, curGoals, newCells);

        curState.printState("Current level(" + sizeCounter + ") to be solve.");
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
        Action[][] currPlan = GraphSearch.search(curState, frontier);

        if (currPlan == null) {
            String str = "Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol) +
                    " cannot be solved for now!";
            Print.warn(str);

            goalsToBeSolved.addAll(curGoals);
            newCells = Util.duplicateCellsWithoutGoals(initCells);
            updatedState = new State(agentsWithPos, boxesWithPos, initGoals, newCells);
            return false;
        }

        // Completed goals
        completedGoals.addAll(curGoals);
        for (Goal gwp : curGoals) {
            completedGoalFlatIdxSet.add(gwp.flatIdx);
        }
        State solvedSubSte = applyPlan(curState, currPlan, State.agents);
        Print.succeeded("Solved level: " + sizeCounter);
        solvedSubSte.printState("");
        updateAgentsBoxesPos(solvedSubSte);

        //updatedStaticVal = new StaticValueKeeper();

        // Updates current agents positions
        TreeSet<AgentWithPos> agentList = new TreeSet<>();
        int[] agentPos = solvedSubSte.agentPos;
        Agent[] agents = State.agents;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            AgentWithPos awp = new AgentWithPos(agents[i], flatIdx);
            agentList.add(awp);
        }
        agentList.addAll(agentByName.values());

        // Updates current boxes positions.
        TreeSet<BoxWithPos> boxList = new TreeSet<>();
        IntOpenHashSet set = new IntOpenHashSet(curBoxes.size());
        int[] newBoxPos = solvedSubSte.boxPos;
        Box[] boxes = State.boxes;
        for (int i = 0; i < newBoxPos.length; i++) {
            int flatIdx = newBoxPos[i];
            BoxWithPos bwp = new BoxWithPos(boxes[i], flatIdx);
            boxList.add(bwp);
            set.add(bwp.box.hash);
        }

        for (BoxWithPos bwp: boxesByFlatIdx.values()) {
            if (!set.contains(bwp.box.hash)) {
                boxList.add(bwp);
            }
        }

        newCells = Util.duplicateCellsWithoutGoals(initCells);
        updatedState = new State(agentList, boxList, initGoals, newCells);
        updatedState.printState("Updated State");
        return true;
    }


    void updateAgentsBoxesPos(State solvedSubSte) {

    }

    State applyPlan(State state, Action[][] plan, Agent[] agents) {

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




    Action[][] extractPlan(StaticValueKeeper initValues) {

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

        State finalState = __initState;
        State.setStaticValues(initValues);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        updatedState = finalState;
        return plan;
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
                                      TreeSet<BoxWithPos> curBoxes,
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



    public boolean isBlockingPath(int row, int col, Cell[] cells, IntOpenHashSet curGoalsSet) {
        int wallCount = 0;

        boolean up = false, down = false, left = false, right = false;

        if (row > 0) {
            int flatIdx = Util.flattenedIdx(row - 1, col);
            if (cells[flatIdx].isWall() || curGoalsSet.contains(flatIdx)) up = true;
        }
        if (row < Main.numRows - 1) {
            int flatIdx = Util.flattenedIdx(row + 1, col);
            if (cells[flatIdx].isWall() || curGoalsSet.contains(flatIdx)) down = true;
        }

        if (col > 0) {
            int flatIdx = Util.flattenedIdx(row, col - 1);
            if (cells[flatIdx].isWall() || curGoalsSet.contains(flatIdx)) left = true;
        }

        if (col < Main.numCols - 1) {
            int flatIdx = Util.flattenedIdx(row, col + 1);
            if (cells[flatIdx].isWall() || curGoalsSet.contains(flatIdx)) right = true;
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



    /*  True  ⇢ removing (row,col) would split the walkable component.    */
    /*  False ⇢ safe to mark it as a wall.                                */

    boolean isArticulationMain(int flatIdx, int[] regionIds, Cell[] cells, int numRows, int numCols) {
        int[] rowCol = Util.unflattenedIdx(flatIdx);
        int row = rowCol[0];
        int col = rowCol[1];

        if (cells[flatIdx].isWall())
            return false;

        IntOpenHashSet neighbourRegions = new IntOpenHashSet(4);
        final int[][] dir = {{-1,0},{1,0},{0,-1},{0,1}};

        for (int[] d : dir) {
            int nr = row + d[0], nc = col + d[1];
            if (nr < 0 || nr >= numRows || nc < 0 || nc >= numCols) continue;

            int nIdx = Util.flattenedIdx(nr, nc);
            if (!cells[nIdx].isWall()) {
                neighbourRegions.add(regionIds[nIdx]);
                if (neighbourRegions.size() > 1) return true;
            }
        }
        return false;
    }


    /* true  ⇢ removing flatIdx would disconnect neighbours
   false ⇢ neighbours remain in one component           */
    boolean isBlockingPath(int flatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;
        // collect walkable neighbours (4‑way)
        int[] nbr = new int[4];
        int n = 0;
        final int[][] DIR = {{-1,0},{1,0},{0,-1},{0,1}};
        int[] rc = Util.unflattenedIdx(flatIdx);
        for (int[] d : DIR) {
            int r = rc[0] + d[0], c = rc[1] + d[1];
            if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
            int idx = Util.flattenedIdx(r,c);
            if (!cells[idx].isWall()) nbr[n++] = idx;
        }
        if (n < 2) return false;        // 0 or 1 neighbour ⇒ can’t split

        // flood‑fill from first neighbour without crossing flatIdx
        boolean[] seen = new boolean[cells.length];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(nbr[0]); seen[nbr[0]] = true;

        // Only the connected floor‑region that can be reached from the first neighbour nbr[0] without stepping on the candidate square is explored
        while (!q.isEmpty()) {
            int cur = q.poll();
            int[] rcCur = Util.unflattenedIdx(cur);
            for (int[] d : DIR) {
                int r = rcCur[0] + d[0], c = rcCur[1] + d[1];
                if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
                int nxt = Util.flattenedIdx(r,c);
                if (nxt == flatIdx || cells[nxt].isWall() || seen[nxt]) continue;
                seen[nxt] = true;
                q.add(nxt);
            }
        }

        // if any other neighbour was not reached, we split the component
        for (int i = 1; i < n; i++)
            if (!seen[nbr[i]]) return true;

        return false;
    }


}
