import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.*;

import java.util.*;

public class LevelSplit {
    int initAgentSize;
    final State __initState;
    //State updatedState;
    State solvedFinalState;
    StaticValueKeeper updatedStaticVal;
    //Cell[] initCells;
    StaticValueKeeper initStaticVal;
    //ArrayList<Goal> completedGoals = new ArrayList<>();
    GoalWrapper completedGoals = new GoalWrapper();
    ArrayList<AgentWithPos> removedAgents = new ArrayList<>();
    ArrayList<BoxWithPos> removedBoxes = new ArrayList<>();

    ArrayList<Goal> goalsToBeSolved = new ArrayList<>();
    //IntOpenHashSet completedGoalFlatIdxSet = new IntOpenHashSet(State.goals.length);
    ArrayList<Action[]> jointActions = new ArrayList<>(200);
    //ArrayList<Goal> initGoals;

    final double NUM_OF_AGENT_PER_BOX_IN_REGION = 3.0;


    public LevelSplit(State initState) {
        this.__initState = initState;
        //this.updatedState = initState;
        initAgentSize = initState.agentPos.length;
        //this.initCells = State.cells;
        initStaticVal = new StaticValueKeeper();
        this.updatedStaticVal = new StaticValueKeeper();
/*        this.initGoals = new ArrayList<>(State.goals.length);
        Collections.addAll(this.initGoals, State.goals);*/
        //this.distance = Main.distances;
    }


    public Action[][] search() {
        State curState = __initState;
        List<int[]> subLevels = Util.getSubLevelSizes(6, 6);
        int sizeCounter = 0;

        while (State.goals.length > 8) {
            for (int[] levelSize : subLevels) {
                sizeCounter++;
                boolean isLast = sizeCounter == subLevels.size();
                curState = solveCurLevel(levelSize, curState, sizeCounter, isLast);
            }
        }


/*
        for (int[] levelSize : subLevels) {
            sizeCounter++;
            boolean isLast = sizeCounter == subLevels.size();
            curState = solveCurLevel(levelSize, curState, sizeCounter, isLast);
        }
*/

        if (State.goals.length > 0) {
            //Main.distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
            curState.printState("State to be solve in search method: ");
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] plan = GraphSearch.search(curState, frontier);
            if (plan == null) Assert.fail("Couldn't solve");
            //State solvedSubState = applyPlan(curState, plan, State.agents);
            addPlan(curState, plan, State.agents);
            Print.succeeded("Solve state in search method: ");
            //solvedSubState.printState("");
        }

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        return extractPlan(initStaticVal);
    }

    private State solveCurLevel(int[] levelSize, State givenState, int sizeCounter, boolean isLast) {

        BoxByColorAndName obj1 = State.boxesByColorAndName(givenState, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(givenState, State.agents);
        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(givenState, State.boxes, State.agents, State.goals);
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx = obj2.agentsByFlatIdx;
        Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx = obj2.boxesByFlatIdx;
        Goal[] goals = State.goals;
        TreeSet<AgentWithPos> agentsWithPos = obj2.agentWithPos;
        ArrayList<BoxWithPos> boxesWithPos = obj2.boxWithPos;
        StaticValueKeeper givenStaticVal = new StaticValueKeeper();
        Heuristic givenHeuristic = new HeuristicAStar(givenState);

        givenState.printState("Given State. Level: " + sizeCounter);





        int startRow = State.startRow = levelSize[0];
        int startCol = State.startCol = levelSize[1];
        int endRow = State.endRow = levelSize[2];
        int endCol = State.endCol = levelSize[3];

        // Adds goals, and their boxes and agents, and all agents and boxes in the region
        AgentWrapper curAgents = new AgentWrapper();
        BoxWrapper curBoxes = new BoxWrapper();
        GoalWrapper goalsInRegion = new GoalWrapper();

        for (int row = startRow; row <= endRow; row++) {
            for (int col = startCol; col <= endCol; col++) {
                int flatIdx = Util.flattenedIdx(row, col);
                Cell cell = State.cells[flatIdx];
                Goal goal = cell.goal();
                if (goal != null) {
                    goalsInRegion.add(goal);
                }

                // Adds all agents and boxes in current region.
                AgentWithPos agentWithPos = agentsByFlatIdx.get(flatIdx);
                if (agentWithPos != null) {
                    curAgents.add(agentWithPos, false);
                } else {
                    BoxWithPos boxWithPos = boxesByFlatIdx.get(flatIdx);
                    if (boxWithPos != null) {
                        curBoxes.add(boxWithPos, false);
                    }
                }
            }
        }


        // TODO
        //if (isLast) curGoals.addAll(goalsToBeSolved);

        Cell[] dupCells = Util.duplicateCellsWithoutGoals(givenStaticVal.cells);
        setWallsForCompletedGoals(dupCells, completedGoals.goals);
        //ArrayList<Goal> nonPathBlockingGoals = new ArrayList<>(gaolsInRegion.size());
        GoalWrapper nonPathBlockingGoals = new GoalWrapper();

        // Filters goals that do not block paths
        for (Goal goal : goalsInRegion.goals) {
            if (isBlockingPath(goal.flatIdx, dupCells)) continue;
            nonPathBlockingGoals.add(goal);
            dupCells[goal.flatIdx].setWall();
        }
        // TODO Remember to unset walls for current goals. No need since method removeWallsForCurABG does anyway.


        //ArrayList<Goal> curGoals = new ArrayList<>();
        GoalWrapper curGoals = new GoalWrapper();
/*        setWallsForAllAB(givenState, dupCells);
        removeWallsForCurABG(curAgents, curBoxes, goalsInRegion, dupCells);
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);*/

        IntOpenHashSet assignedBoxesForGoals = new IntOpenHashSet();
        // Adds only the goals that have no dependencies.
        for (Goal goal : nonPathBlockingGoals.goals) {

            switch (goal.type) {

                case box -> {
                    ArrayList<BoxWithPos> boxes = boxesByName.get(goal.name);

                    // Find the shortest box
                    Int2ObjectSortedMap<BoxWithPos> allBoxesByDist =
                            findAllBoxesByDistance(goal, boxes, assignedBoxesForGoals, givenHeuristic.distances);

                    for (BoxWithPos bestBox : allBoxesByDist.values()) {
                        if (bestBox == null) {
                            Assert.fail("No box found for goal: " + goal);
                        }
                        assignedBoxesForGoals.add(bestBox.box.hash);
                        curBoxes.add(bestBox, true);
                        curGoals.add(goal);
                        // Finds the agents for current box (bestBox)
                        AgentWithPos bestAgent = findAgentForBox(agentsByColor, bestBox, curAgents,
                                curBoxes, givenHeuristic.distances);
                        if (bestAgent != null) {
                            curAgents.add(bestAgent, false);
                            break;
                        }
                    }
                }

                case agent -> {

                    AgentWithPos awp = agentByName.get(goal.name);
                    ArrayList<BoxWithPos> boxesOfAgent = boxesByColor.get(awp.agent.color);
                    // Add only the goal of agent which has no boxes.
                    if (boxesOfAgent == null || boxesOfAgent.isEmpty()) {
                        // This agent has no boxes so it go to it's goal.
                        // This doesn't really matter as TreeSet discards the duplicate.
                        curAgents.add(awp, true);
                        curGoals.add(goal);


                    } else {
                        // Agent has boxes

                        int totalNumBoxes = boxesOfAgent.size();  // number of boxes of the agent's color
                        int numUnAssignedBoxes = totalNumBoxes - curBoxes.numAssignedBoxes(awp.agent.color);
                        if (numUnAssignedBoxes <= 0) {
                            curGoals.add(goal);
                            curAgents.add(awp, true);
                            continue;
                        }

                        int totalNumAgents = agentsByColor.get(awp.agent.color).size(); // All agents of the same color

                        // Number of agents that are not going to their goal cells. Note: There are unassigned boxes
                        int numUnAssignedAgents = totalNumAgents - curAgents.numAssignedAgent(awp.agent.color);
                        if (numUnAssignedAgents == 0) continue;
                        if (numUnAssignedAgents == 1) continue;

                        double boxesPerAgentUnAssigned = (double) numUnAssignedBoxes / (numUnAssignedAgents - 1);
                        if (boxesPerAgentUnAssigned < 4.0) {
                            curAgents.add(awp, true);
                            curGoals.add(goal);
                        }
                    }
                }
            }

        }

        // TODO for each box in region, there must be at least one agent of the same color

        if (curGoals.goals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal to be solved.");
            return givenState;
        }

        Cell[] newCells = Util.duplicateCellsWithoutGoals(State.cells);
        setWallsForAllAB(givenState, newCells);
        //Util.printCell(newCells, new TreeSet<>(), new ArrayList<>());
        removeWallsForCurABG(curAgents, curBoxes, curGoals, newCells);
        //Util.printCell(newCells, new TreeSet<>(), new ArrayList<>());
        State stateToSolve = new State(curAgents.agents, curBoxes.boxes, curGoals.goals, newCells);

        stateToSolve.printState("Current level(" + sizeCounter + ") to be solve.");
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(stateToSolve));
        //Action[][] currPlan = GraphSearch.search(stateToSolve, frontier);

        SearchResult searchResult = GraphSearch.searchForLS(stateToSolve, frontier, 5000);
/*        if (!searchResult.isGoalState) {
            // Not fully solved, but some goals might be solved
        }*/
        Action[][] currPlan = searchResult.plan;

        if (currPlan == null) {
            String str = "Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol) +
                    " cannot be solved for now!";
            Print.warn(str);
            return null;
        }

        //State solvedSubState = applyPlan(stateToSolve, currPlan, State.agents);
        addPlan(stateToSolve, currPlan, State.agents);
        State solvedSubState = searchResult.state;
        Print.succeeded("Solved level: " + sizeCounter);
        solvedSubState.printState("");
        //updateAgentsBoxesPos(solvedSubSte);

        completedGoals.addIfCompleted(curGoals, solvedSubState);


        // Takes the leftover agents from the solved state
        TreeSet<AgentWithPos> agentList = new TreeSet<>();
        int[] agentPos = solvedSubState.agentPos;
        Agent[] agents = State.agents;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            if (!completedGoals.containsFlatIdx(flatIdx)) {
                agentList.add(new AgentWithPos(agents[i], flatIdx));
            }
        }

        // Takes the agents that did not participate in solved state
        for (AgentWithPos awp : agentByName.values()) {
            if (!curAgents.contains(awp)) {
                agentList.add(awp);
            }
        }

        // Takes the leftover boxes from the solved state
        ArrayList<BoxWithPos> boxList = new ArrayList<>();
        int[] newBoxPos = solvedSubState.boxPos;
        Box[] boxes = State.boxes;
        for (int i = 0; i < newBoxPos.length; i++) {
            int flatIdx = newBoxPos[i];
            if (!completedGoals.containsFlatIdx(flatIdx)) {
                BoxWithPos bwp = new BoxWithPos(boxes[i], flatIdx);
                boxList.add(bwp);
            }
        }
        // Takes the boxes that did not participate in solved state
        for (BoxWithPos bwp : boxesByFlatIdx.values()) {
            if (!curBoxes.contains(bwp)) {
                boxList.add(bwp);
            }
        }


        newCells = Util.duplicateCellsWithoutGoals(initStaticVal.cells);
        ArrayList<Goal> goalList = new ArrayList<>(givenStaticVal.goals.length);

        Goal[] oldGoals = initStaticVal.goals;
        for (int i = 0; i < oldGoals.length; i++) {
            Goal goal = oldGoals[i];
            if (completedGoals.contains(goal)) {
                newCells[goal.flatIdx].removeGoal();
                newCells[goal.flatIdx].setWall();

            } else goalList.add(goal);
        }


        State newState = new State(agentList, boxList, goalList, newCells);
        newState.printState("Updated State");

        return newState;
    }




    private AgentWithPos findAgentForBox(EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor,
                                         BoxWithPos bwp, AgentWrapper curAgents, BoxWrapper curBoxes,
                                         Int2ObjectMap<Int2IntMap> distances) {

        // Finds the agents for current box (bestBox)
        TreeSet<AgentWithPos> agents = agentsByColor.get(bwp.box.color);
        if (agents == null) {
            //Assert.fail("No agents for box: " + bwp);
            Print.warn("No agents for box: " + bwp);
            return null;
        }
        ArrayList<AgentWithPos> val1 = curAgents.agentsByColor.get(bwp.box.color);
        ArrayList<BoxWithPos> val2 = curBoxes.boxesByColor.get(bwp.box.color);
        double numBoxesPerAgentInside;
        if (val1 == null || val2 == null) {
            numBoxesPerAgentInside = NUM_OF_AGENT_PER_BOX_IN_REGION + 1;
            Print.print("Either no agents or no boxes inside the region?");
        } else {
            int numAgentsOfBoxColor = val1.size();
            int numBoxesOfBoxColor = val2.size();
            numBoxesPerAgentInside = (double) numBoxesOfBoxColor / numAgentsOfBoxColor;
        }

        if (numBoxesPerAgentInside > NUM_OF_AGENT_PER_BOX_IN_REGION) {
            Int2IntMap outerDist = distances.get(bwp.flatIdx);
            AgentWithPos bestAgent = null;
            int bestDist = Integer.MAX_VALUE;
            for (AgentWithPos awp : agents) {
                if (curAgents.contains(awp)) continue;
                int dist = outerDist.get(awp.flatIdx);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestAgent = awp;
                }
            }

            if (bestAgent == null) {
                Print.warn("No agents outside the region found for box: " + bwp);
            }

            return bestAgent;
        }
        // No best agent found outside of the region
        return null;
    }


    private BoxWithPos findBestBox(Goal goal, ArrayList<BoxWithPos> boxes,
                                   IntOpenHashSet assignedBoxesForGoalsSet, Int2ObjectMap<Int2IntMap> distances) {


        Int2ObjectSortedMap<BoxWithPos> map = new Int2ObjectAVLTreeMap<>();
        int shortestDist = Integer.MAX_VALUE;
        BoxWithPos bestBox = null;
        Int2IntMap outerDist = distances.get(goal.flatIdx);

        for (BoxWithPos bwp : boxes) {
            if (completedGoals.containsFlatIdx(bwp.flatIdx) ||
                    assignedBoxesForGoalsSet.contains(bwp.box.hash)) continue;
            int dist = outerDist.get(bwp.flatIdx);
            if (dist < shortestDist) {
                shortestDist = dist;
                bestBox = bwp;
            }

        }
        return bestBox;
    }


    private Int2ObjectSortedMap<BoxWithPos> findAllBoxesByDistance(
            Goal goal,
            ArrayList<BoxWithPos> boxes,
            IntOpenHashSet assignedBoxesForGoalsSet,
            Int2ObjectMap<Int2IntMap> distances
    ) {

        Int2ObjectSortedMap<BoxWithPos> map = new Int2ObjectAVLTreeMap<>();
        Int2IntMap outerDist = distances.get(goal.flatIdx);

        for (BoxWithPos bwp : boxes) {
            if (completedGoals.containsFlatIdx(bwp.flatIdx) ||
                    assignedBoxesForGoalsSet.contains(bwp.box.hash)) continue;

            int dist = outerDist.get(bwp.flatIdx);

            // If multiple boxes have the same distance, we need to avoid overwriting.
            while (map.containsKey(dist)) {
                dist++;  // Tiny trick to ensure uniqueness
            }

            map.put(dist, bwp);
        }

        return map;  // Keys are distances, values are boxes, ordered by distance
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


    State addPlan(State state, Action[][] plan, Agent[] agents) {

        for (int i = 0; i < plan.length; i++) {
            Action[] currPlane = plan[i];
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

        solvedFinalState = finalState;
        return plan;
    }


    private void setWallsForCompletedGoals(Cell[] cells, ArrayList<Goal> completedGoals) {
        for (Goal goal : completedGoals) {
            if (cells[goal.flatIdx].isWall()){
                Print.warn("");
            }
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


    private void removeWallsForCurABG(AgentWrapper curAgents,
                                      BoxWrapper curBoxes,
                                      GoalWrapper curGoals,
                                      Cell[] cells
    ) {

        for (AgentWithPos awp : curAgents.agents) {
            cells[awp.flatIdx].removeWall();
        }

        for (BoxWithPos bwp : curBoxes.boxes) {
            cells[bwp.flatIdx].removeWall();
        }

        for (Goal goal : curGoals.goals) {
            cells[goal.flatIdx].removeWall();
        }
    }


    /* true  ⇢ removing flatIdx would disconnect neighbours
   false ⇢ neighbours remain in one component           */
    boolean isBlockingPath(int flatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;
        // collect walkable neighbours (4‑way)
        int[] nbr = new int[4];
        int n = 0;
        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int[] rc = Util.unflattenedIdx(flatIdx);
        for (int[] d : DIR) {
            int r = rc[0] + d[0], c = rc[1] + d[1];
            if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
            int idx = Util.flattenedIdx(r, c);
            if (!cells[idx].isWall()) nbr[n++] = idx;
        }
        if (n < 2) return false;        // 0 or 1 neighbour -> can’t split

        // flood‑fill from first neighbour without crossing flatIdx
        boolean[] seen = new boolean[cells.length];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(nbr[0]);
        seen[nbr[0]] = true;

        // Only the connected floor‑region that can be reached from the first neighbour nbr[0] without stepping on the candidate square is explored
        while (!q.isEmpty()) {
            int cur = q.poll();
            int[] rcCur = Util.unflattenedIdx(cur);
            for (int[] d : DIR) {
                int r = rcCur[0] + d[0], c = rcCur[1] + d[1];
                if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
                int nxt = Util.flattenedIdx(r, c);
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


    private boolean doesBoxesHaveGoal(ArrayList<BoxWithPos> boxes, Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal) {
        for (BoxWithPos bwp : boxes) {
            if (!boxesWithoutGoal.containsKey(bwp.box.hash)) return true;
        }
        return false;
    }


    /**
     * Returns a fresh State in which every goal in <done> has become a wall,
     * and the corresponding agent / box has disappeared.
     */
    private State freezeCompleted(State solved, GoalWrapper done) {

        Cell[] cells = Util.duplicateCellsWithoutGoals(State.cells);

        /* mark finished goals as walls and remember their index  */
        IntOpenHashSet frozen = new IntOpenHashSet(done.goals.size());
        for (Goal g : done.goals) {
            cells[g.flatIdx].setWall();      // turn into permanent obstacle
            cells[g.flatIdx].removeGoal();   // strip goal mark
            frozen.add(g.flatIdx);
        }

        /* copy surviving agents -------------------------------- */
        TreeSet<AgentWithPos> agents = new TreeSet<>();
        for (int i = 0; i < solved.agentPos.length; i++) {
            int idx = solved.agentPos[i];
            if (!frozen.contains(idx))           // reached its goal ⇒ skip
                agents.add(new AgentWithPos(State.agents[i], idx));
        }

        /* copy surviving boxes --------------------------------- */
        ArrayList<BoxWithPos> boxes = new ArrayList<>();
        for (int i = 0; i < solved.boxPos.length; i++) {
            int idx = solved.boxPos[i];
            if (!frozen.contains(idx))
                boxes.add(new BoxWithPos(State.boxes[i], idx));
        }

        /* copy unsolved goals ---------------------------------- */
        ArrayList<Goal> goals = new ArrayList<>();
        for (Goal g : State.goals)
            if (!frozen.contains(g.flatIdx)) goals.add(g);

        return new State(agents, boxes, goals, cells);
    }



    int findNearestNonBlockingPosition(int startFlatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;

        boolean[] visited = new boolean[cells.length];
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(startFlatIdx);
        visited[startFlatIdx] = true;

        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!queue.isEmpty()) {
            int curFlatIdx = queue.poll();

            if (!cells[curFlatIdx].isWall() && cells[curFlatIdx].goal() == null) {
                if (!isBlockingPath(curFlatIdx, cells)) {
                    return curFlatIdx; // Found a good spot!
                }
            }

            int[] rc = Util.unflattenedIdx(curFlatIdx);
            for (int[] d : DIR) {
                int r = rc[0] + d[0], c = rc[1] + d[1];
                if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;

                int nextIdx = Util.flattenedIdx(r, c);
                if (!visited[nextIdx] && !cells[nextIdx].isWall()) {
                    visited[nextIdx] = true;
                    queue.add(nextIdx);
                }
            }
        }

        return -1; // No suitable position found.
    }

}
