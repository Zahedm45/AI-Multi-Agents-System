import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.*;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class LevelSplit {
    int initAgentSize;
    final State __initState;             // should only be used for extracting plan
    StaticValueKeeper __initStaticVal; // should only be used for extracting plan

    private final GoalWrapper completedGoals = new GoalWrapper();
    private final IntOpenHashSet removedItems = new IntOpenHashSet();
    private final GoalWrapper allGoals = new GoalWrapper();
    ArrayList<Action[]> jointActions = new ArrayList<>(200);

    final double NUM_OF_AGENT_PER_BOX_IN_REGION = 3.0;
    final int numBoxesPerGoal = 2;

    CleanLevel cleanLevel;
    State stateAfterCleanup;
    StaticValueKeeper staticValAfterCleanup;

    EnumMap<Color, HashSet<AgentWithPos>> convertToHashSetEnumMap(EnumMap<Color, TreeSet<AgentWithPos>> treeSetEnumMap) {
        EnumMap<Color, HashSet<AgentWithPos>> hashSetEnumMap = new EnumMap<>(Color.class);
        for (Color color : treeSetEnumMap.keySet()) {
            hashSetEnumMap.put(color, new HashSet<>(treeSetEnumMap.get(color)));
        }
        return hashSetEnumMap;
    }


    public LevelSplit(State initState) {
        this.__initState = initState;
        initAgentSize = initState.agentPos.length;
        __initStaticVal = new StaticValueKeeper();

        cleanLevel = new CleanLevel();
        //stateAfterCleanup = cleanLevel.replaceBoxesWithoutAgentsWithWalls(initState);
        stateAfterCleanup = __initState;
        staticValAfterCleanup = new StaticValueKeeper();

        allGoals.addAllIfAbsent(State.goals);

    }



    public Action[][] search() {
        State curState = stateAfterCleanup;

        if (Main.levelName.equals("thegate")) {
            List<int[]> subLevels = Util.getSubLevelSizes(8, 8);
            int sizeCounter = 0;
            for (int[] levelSize : subLevels) {
                sizeCounter++;
                boolean isLast = sizeCounter == subLevels.size();
                curState = solveCurLevel(levelSize, curState, sizeCounter, isLast);
                if (State.goals.length == 0) break;
            }

        } else {

            List<int[]> subLevels = Util.getSubLevelSizes(6, 6);
            int sizeCounter = 0;
            for (int[] levelSize : subLevels) {
                sizeCounter++;
                boolean isLast = sizeCounter == subLevels.size();
                curState = solveCurLevel(levelSize, curState, sizeCounter, isLast);
                if (State.goals.length == 0) break;
            }


            if (State.goals.length >= 6)
                subLevels = Util.getSubLevelSizes(10, 10);
            for (int[] levelSize : subLevels) {
                sizeCounter++;
                boolean isLast = sizeCounter == subLevels.size();
                curState = solveCurLevel(levelSize, curState, sizeCounter, isLast);
                if (State.goals.length == 0) break;
            }

        }


        if (State.goals.length > 0) {
            //Main.distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
            curState.printState("State to be solve in search method: ");
            State.RNG.setSeed(1);
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] plan = GraphSearch.search(curState, frontier);
            if (plan == null) {
                Assert.warn("Couldn't solve");
                return null;
            }
            //State solvedSubState = applyPlan(curState, plan, State.agents);
            addPlan(curState, plan, State.agents);
            Print.succeeded("Solve state in search method: ");
            //solvedSubState.printState("");
        }

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        return extractPlan();
    }

    

    State lastGivenState = null;
    BoxByColorAndName obj1;
    Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName;
    EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor;
    EnumMap<Color, HashSet<AgentWithPos>> agentsByColor;
    AgentsAndBoxesWithoutGoal obj2;
    Char2ObjectOpenHashMap<AgentWithPos> agentByName;
    Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal;
    HashSet<AgentWithPos> agentsWithoutGoal;
    Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx;
    Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx;
    HashSet<AgentWithPos> agentsWithPos;
    ArrayList<BoxWithPos> boxesWithPos;
    StaticValueKeeper givenStaticVal;
    Heuristic givenHeuristic;

    


    private State solveCurLevel(int[] levelSize, State givenState, int sizeCounter, boolean isLast) {
        givenState.printState("Given State. Level: " + sizeCounter);

        // completedGoals.clear();
        // removedItems.clear();
        // allGoals.clear();

        if (lastGivenState != givenState) {

            State ss = null;

            if (State.goals.length > 0) {
                ss = CleanLevel.setWallsForUnrequitedObjs(givenState, State.cells, staticValAfterCleanup, completedGoals, removedItems);

            }
            State.RNG.setSeed(1);
            if (ss != null && ss != givenState) {
                allGoals.addAllIfAbsent(State.goals);
                givenState = ss;
            }

            obj1 = State.boxesByColorAndName(givenState, State.boxes);
            boxesByName = obj1.boxesByName;
            boxesByColor = obj1.boxesByColor;
            agentsByColor = convertToHashSetEnumMap(State.agentsByColor(givenState, State.agents));
            // agentsByColor = State.agentsByColor(givenState, State.agents);
            obj2 = State.boxesWithoutGoal(givenState, State.boxes, State.agents, State.goals);
            agentByName = obj2.agentByName;
            boxesWithoutGoal = obj2.boxesWithoutGoal;

            
            agentsWithoutGoal = new HashSet<>(obj2.agentsWithoutGoal);
            agentsByFlatIdx = obj2.agentsByFlatIdx;
            boxesByFlatIdx = obj2.boxesByFlatIdx;
            agentsWithPos = new HashSet<>(obj2.agentWithPos);
            boxesWithPos = obj2.boxWithPos;
            givenStaticVal = new StaticValueKeeper();


        }



        Heuristic givenHeuristic = new HeuristicAStar(givenState);
        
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


        if (goalsInRegion.goals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal.");
            State.setStaticValues(givenStaticVal);
            return givenState;
        }

        // TODO
        //if (isLast) curGoals.addAll(goalsToBeSolved);

        Cell[] dupCells = Util.duplicateCellsWithoutGoals(givenStaticVal.cells);
        setWallsForCompletedGoals(dupCells, completedGoals.goals);


        IntOpenHashSet posSet = givenState.getAgentBoxPosSet();
        GoalWrapper nonPathBlockingGoals = new GoalWrapper();
        // Filters goals that do not block paths
        for (Goal goal : goalsInRegion.goals) {
            if (CleanLevel.isBlockingPath(goal.flatIdx, dupCells)) continue;
            //if (CleanLevel.isBlockingPath2(goal.flatIdx, dupCells, posSet)) continue;
            nonPathBlockingGoals.add(goal);
            dupCells[goal.flatIdx].setWall();
        }
        // TODO Remember to unset walls for current goals. No need since method removeWallsForCurABG does anyway.


        //ArrayList<Goal> curGoals = new ArrayList<>();
        GoalWrapper curGoals = new GoalWrapper();
/*        setWallsForAllAB(givenState, dupCells);
        removeWallsForCurABG(curAgents, curBoxes, goalsInRegion, dupCells);
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);*/

        Cell[] dupCells2 = Util.duplicateCellsWithoutGoals(givenStaticVal.cells);
        setWallsForAllAB(givenState, dupCells2);
        removeWallsForCurABG(curAgents, curBoxes, curGoals, dupCells2);
        //Util.printCell(dupCells2, new TreeSet<>(), new ArrayList<>());
        //Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(dupCells, Main.numRows, Main.numCols);
        IntOpenHashSet assignedBoxesForGoals = new IntOpenHashSet();

        // Adds only the goals that have no dependencies.
        for (Goal goal : nonPathBlockingGoals.goals) {
            removeWallsForCurABG(curAgents, curBoxes, curGoals, dupCells2);

            switch (goal.type) {

                case box -> {
                    ArrayList<BoxWithPos> boxesOfGoal = boxesByName.get(goal.name);
                    if (boxesOfGoal == null || boxesOfGoal.isEmpty()) {
                        Assert.fail("There is a box-goal, but no box. Goal: " + goal);
                    }
                    HashSet<AgentWithPos> agents = agentsByColor.get(boxesOfGoal.get(0).box.color);
                    if (agents == null || agents.isEmpty()) continue;

                    // Find the shortest box
                    Int2ObjectSortedMap<BoxWithPos> boxesOfGoalByDist =
                            findAllBoxesByDistance(goal, boxesOfGoal, assignedBoxesForGoals,
                                    givenHeuristic.distances, agentsByColor, dupCells2);
                    if (boxesOfGoalByDist.isEmpty()) {
                        // There is no box, or not reachable from the goal cell.
                        continue;
                    }

                    List<AgentWithPos> ranAgentList = new ArrayList<>(agents);
                    Collections.shuffle(ranAgentList);

                    ArrayList<AgentWithPos> agentsToAdd = new ArrayList<>(agents.size());
                    ArrayList<BoxWithPos> boxesToAdd = new ArrayList<>(boxesOfGoalByDist.size());
                    int counter = 0;
                    BitSet set = new BitSet();
                    for (BoxWithPos bestB : boxesOfGoalByDist.values()) {
                        if (bestB == null) {
                            Assert.fail("No box found for goal: " + goal);
                        }

                        for (AgentWithPos awp: ranAgentList) {
                            if (set.get(awp.agent.number)) continue;
                            if (!isReachable2(dupCells2, awp.flatIdx, bestB.flatIdx)) continue;
                            agentsToAdd.add(awp);
                            boxesToAdd.add(bestB);
                            counter++;
                            set.set(awp.agent.number);
                            break;
                        }

                        if (counter >= numBoxesPerGoal) break;
                    }


                    if (!agents.isEmpty() && !boxesToAdd.isEmpty()) {
                        curGoals.add(goal);
                        counter = 0;
                        for (BoxWithPos bwp: boxesToAdd) {
                            if (counter == 0) {
                                curBoxes.add(bwp, true);
                                assignedBoxesForGoals.add(bwp.box.hash);
                            }
                            else curBoxes.add(bwp, false);
                            counter++;
                        }

                        for (AgentWithPos awp : agentsToAdd) {
                            curAgents.add(awp, false);
                        }


                    }

          /*          List<AgentWithPos> agentsToAdd = getRandomAgents(agents, 2);
                    for (AgentWithPos awp :agentsToAdd) curAgents.add(awp, false);*/

                }

                case agent -> {

                    AgentWithPos awp = agentByName.get(goal.name);
                    if (!isReachable(dupCells2, goal.flatIdx, awp.flatIdx)) continue;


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


/*                        int goalReachableAgentCount = 0;
                        int unsolvedGoal = 0;
                        TreeSet<AgentWithPos> allAgents = agentsByColor.get(awp.agent.color); // All agents of the same color

                        for (int i = 0; i < goals.length; i++) {
                            Goal goal1 = goals[i];



                            if (goal1.flatIdx == goal.flatIdx) continue;
                            if (curGoals.contains(goal1)) continue;
                            unsolvedGoal++;

                            for (AgentWithPos a: allAgents) {

                                if (curAgents.isGoingToGoalCell.get(a.agent.number)) continue;
                                if (a.agent.number == awp.agent.number) continue;
                                if (isReachable(dupCells2, goal1.flatIdx, a.flatIdx)) {
                                    goalReachableAgentCount++;
                                    break;
                                }
                            }
                        }

                        if (goalReachableAgentCount == unsolvedGoal) {
                            curAgents.add(awp, true);
                            curGoals.add(goal);
                        }*/
                        int totalNumAgents = agentsByColor.get(awp.agent.color).size();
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

        // Check if filtering out goals causes any blocking
        if (curGoals.goals.size() < nonPathBlockingGoals.goals.size()) {
            Cell[] dupCells3 = Util.duplicateCellsWithoutGoals(givenStaticVal.cells);
            setWallsForCompletedGoals(dupCells3, curGoals.goals);
            GoalWrapper finalGoalList = new GoalWrapper();
            for (Goal goal : curGoals.goals) {
                boolean isBlocking = false;
                dupCells3[goal.flatIdx].removeWall();
                if (CleanLevel.isBlockingPath(goal.flatIdx, dupCells3)) isBlocking = true;
                dupCells3[goal.flatIdx].setWall();
                if (!isBlocking) finalGoalList.add(goal);
            }
            curGoals = finalGoalList;
        }

        // TODO for each box in region, there must be at least one agent of the same color
        if (curGoals.goals.isEmpty()) {
            Print.succeeded("Level " + sizeCounter + " has no goal. " + Arrays.toString(levelSize));
            State.setStaticValues(givenStaticVal);
            return givenState;
        }

        addAgentsForBoxesInRegion(curBoxes, curAgents, curGoals, dupCells2, agentsByColor);

        Cell[] newCells = Util.duplicateCellsWithoutGoals(State.cells);
        setWallsForAllAB(givenState, newCells);
        removeWallsForCurABG(curAgents, curBoxes, curGoals, newCells);
        State stateToSolve = new State(curAgents.agents, curBoxes.boxes, curGoals.goals, newCells);

        stateToSolve.printState("Current level(" + sizeCounter + ") to be solved. Goals in this state: " + State.goals.length + ",  "+ Arrays.toString(levelSize));
        Frontier frontier = new FrontierBestFirst(givenHeuristic);
        //Action[][] currPlan = GraphSearch.search(stateToSolve, frontier);
        //SearchResult searchResult = GraphSearch.searchForLS(stateToSolve, frontier, 5000);
        State solvedState = GraphSearch.searchForLS2(stateToSolve, frontier, 50000);
        if (solvedState == null) {
            String str = "Unsolvable Level: " +
                    Util.levelStr(startRow, startCol, endRow, endCol);
            Print.warn(str);
            State.setStaticValues(givenStaticVal);
            givenState.printState("Sending back given state");
            return givenState;
            //Assert.fail("Failed");
        }


        Action[][] currPlan = solvedState.extractPlan();
        addPlan(stateToSolve, currPlan, State.agents);
        //Print.succeeded("Solved level: " + sizeCounter);
        solvedState.printState("Solved level: " + sizeCounter);

        completedGoals.addIfCompleted(curGoals, solvedState);

        // TODO creating new instances is overdoing. Instead create a contructor in State that matches.
        // Takes the leftover agents from the solved state
        TreeSet<AgentWithPos> agentList = new TreeSet<>();
        int[] agentPos = solvedState.agentPos;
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
        int[] newBoxPos = solvedState.boxPos;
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

        //Assert.fail("TODO: cells of staticValAfterCleanup cannot be used as some boxes are replaced by walls in cleanup");

        //newCells = Util.duplicateCellsWithoutGoals(staticValAfterCleanup.cells);
        newCells = Util.duplicateCellsWithoutGoals(givenStaticVal.cells);
        ArrayList<Goal> goalList = new ArrayList<>(givenStaticVal.goals.length);

        //Goal[] oldGoals = initStaticVal.goals;
        for (Goal goal: allGoals.goals) {
            if (completedGoals.contains(goal)) {
                newCells[goal.flatIdx].removeGoal();
                newCells[goal.flatIdx].setWall();

            } else goalList.add(goal);
        }



        State newState = new State(agentList, boxList, goalList, newCells);
        newState.printState("Updated State");

        return newState;
    }


    private List<AgentWithPos> getRandomAgents(TreeSet<AgentWithPos> agents, int numberOfAgents) {
        List<AgentWithPos> agentList = new ArrayList<>(agents);
        Random rand = new Random();
        List<AgentWithPos> agentsToReturn = new ArrayList<>();

        if (agentList.isEmpty()) {
            throw new IllegalArgumentException("No agents available");
        }

        // If number requested exceeds the available agents, just return all agents in random order
        numberOfAgents = Math.min(numberOfAgents, agentList.size());

        // Shuffle the list to randomize order
        Collections.shuffle(agentList, rand);

        // Pick the first 'numberOfAgents' agents
        for (int i = 0; i < numberOfAgents; i++) {
            agentsToReturn.add(agentList.get(i));
        }

        return agentsToReturn;
    }


    private void addAgentsForBoxesInRegion(BoxWrapper curBoxes, AgentWrapper curAgents,
                                           GoalWrapper curGoals, Cell[] cells, EnumMap<Color, HashSet<AgentWithPos>> agentsByColor) {



        for (Color color : curBoxes.colors) {
            if (curAgents.colors.contains(color)) continue;

            HashSet<AgentWithPos> agentsOfThisColor = agentsByColor.get(color);
            if (agentsOfThisColor == null || agentsOfThisColor.isEmpty()) continue;

            boolean added = false;
            outer:
            for (AgentWithPos awp : agentsOfThisColor) {
                for (Goal goal : curGoals.goals) {
                    if (isReachable(cells, goal.flatIdx, awp.flatIdx)) {
                        curAgents.add(awp, false);
                        added = true;
                        break outer;
                    }
                }
            }

            if (!added) {
                Print.warn("No reachable agent found for color: " + color);
            }
        }





        /*for (Color color: curBoxes.colors) {
            if (curAgents.colors.contains(color)) continue;
            TreeSet<AgentWithPos> agentsOfThisColor = agentsByColor.get(color);
            if (agentsOfThisColor == null || agentsOfThisColor.isEmpty()) continue;

            middleLoop:
            for (AgentWithPos awp: agentsOfThisColor) {
                for (Goal goal: curGoals.goals) {
                    if (isReachable(cells, goal.flatIdx, awp.flatIdx)) {
                        curAgents.add(awp, false);
                        break middleLoop;
                    }
                }
            }
        }*/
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
            Int2ObjectMap<Int2IntMap> distances,
            EnumMap<Color, HashSet<AgentWithPos>> agentsByColor, Cell[] cells) {

        Int2ObjectSortedMap<BoxWithPos> map = new Int2ObjectAVLTreeMap<>();

        //Int2ObjectSortedMap<BoxAgent> map = new Int2ObjectAVLTreeMap<>();

        Int2IntMap outerDist = distances.get(goal.flatIdx);

        for (BoxWithPos bwp : boxes) {
            if (completedGoals.containsFlatIdx(bwp.flatIdx) ||
                    assignedBoxesForGoalsSet.contains(bwp.box.hash)) continue;

            HashSet<AgentWithPos> agents = agentsByColor.get(bwp.box.color);
            if (agents == null || agents.isEmpty()) continue;
            // Checks if the box can reach to the goal cell.
            if (!isReachable(cells, goal.flatIdx, bwp.flatIdx)) continue;

            int dist = outerDist.get(bwp.flatIdx);

            // If multiple boxes have the same distance, we need to avoid overwriting.
            while (map.containsKey(dist)) {
                dist++;  // Tiny trick to ensure uniqueness
            }

            map.put(dist, bwp);
        }

        return map;  // Keys are distances, values are boxes, ordered by distance
    }


    // static boolean isReachable(Cell[] cells, int goalFlatIdx, int agentOrBoxFlatIdx) {
    //     boolean isReachable = false;
    //     Cell boxCell = cells[agentOrBoxFlatIdx];
    //     Goal boxCellGoal = boxCell.goal();
    //     boolean isWall = boxCell.isWall();
    //     boxCell.removeGoal();
    //     boxCell.removeWall();
    //     if (FindBlocker.isReachable(goalFlatIdx, agentOrBoxFlatIdx, cells)) isReachable = true;
    //     boxCell.setGoal(boxCellGoal);
    //     boxCell.setWall(isWall);
    //     return isReachable;
    // }

    static boolean isReachable(Cell[] cells, int goalFlatIdx, int agentOrBoxFlatIdx) {
        Cell cell = cells[agentOrBoxFlatIdx];
        boolean originalWall = cell.isWall();
        Goal originalGoal = cell.goal();
        cell.setWall(false);
        cell.removeGoal();
        boolean isReachable = FindBlocker.isReachable(goalFlatIdx, agentOrBoxFlatIdx, cells);
        cell.setWall(originalWall);
        cell.setGoal(originalGoal);
    
        return isReachable;
    }


    // static boolean isReachable2(Cell[] cells, int srcFlatIdx, int destFlatIdx) {
    //     boolean isReachable = false;
    //     Cell srcCell = cells[srcFlatIdx];
    //     Goal srcGoal = srcCell.goal();
    //     boolean srcWall = srcCell.isWall();

    //     Cell destCell = cells[destFlatIdx];
    //     Goal destGoal = destCell.goal();
    //     boolean destWall = destCell.isWall();

    //     srcCell.removeGoal();
    //     srcCell.removeWall();
    //     destCell.removeGoal();
    //     destCell.removeWall();
    //     if (FindBlocker.isReachable(srcFlatIdx, destFlatIdx, cells)) isReachable = true;

    //     srcCell.setGoal(srcGoal);
    //     srcCell.setWall(srcWall);

    //     destCell.setGoal(destGoal);
    //     destCell.setWall(destWall);

    //     return isReachable;
    // }

    static boolean isReachable2(Cell[] cells, int srcFlatIdx, int destFlatIdx) {
        Cell srcCell = cells[srcFlatIdx];
        Cell destCell = cells[destFlatIdx];
    
        boolean srcOriginalWall = srcCell.isWall();
        Goal srcOriginalGoal = srcCell.goal();
        boolean destOriginalWall = destCell.isWall();
        Goal destOriginalGoal = destCell.goal();
    
        srcCell.setWall(false);
        srcCell.removeGoal();
        destCell.setWall(false);
        destCell.removeGoal();
    
        boolean isReachable = FindBlocker.isReachable(srcFlatIdx, destFlatIdx, cells);

        srcCell.setWall(srcOriginalWall);
        srcCell.setGoal(srcOriginalGoal);
        destCell.setWall(destOriginalWall);
        destCell.setGoal(destOriginalGoal);
    
        return isReachable;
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


    Action[][] extractPlan() {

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
        State.setStaticValues(__initStaticVal);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        //solvedFinalState = finalState;
        return plan;
    }


    private void setWallsForCompletedGoals(Cell[] cells, ArrayList<Goal> completedGoals) {
        for (Goal goal : completedGoals) {
            if (cells[goal.flatIdx].isWall()){
                //Print.warn("");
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



    private boolean doesBoxesHaveGoal(ArrayList<BoxWithPos> boxes, Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal) {
        for (BoxWithPos bwp : boxes) {
            if (!boxesWithoutGoal.containsKey(bwp.box.hash)) return true;
        }
        return false;
    }



}
