import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class CleanLevel {
    static int CORNER_BONUS = 10;




    /*public State replaceBoxesWithoutAgentsWithWalls(State state) {

        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = State.boxesByColor(state, State.boxes);

        Cell[] newCells = Util.makeDuplicateCell(State.cells);
        ArrayList<BoxWithPos> newBoxList = new ArrayList<>(state.boxPos.length);

        IntOpenHashSet goalToRemove = new IntOpenHashSet(State.goals.length);

        for (ArrayList<BoxWithPos> boxes : boxesByColor.values()) {
            if (boxes.isEmpty()) continue;
            TreeSet<AgentWithPos> agents = agentsByColor.get(boxes.get(0).box.color);

            if (agents == null || agents.isEmpty()) {
                for (BoxWithPos bwp : boxes) {
                    int flatIdx = bwp.flatIdx;
                    Cell cell = newCells[flatIdx];
                    if (cell.isGoal()) {
                        Assert.equals(cell.goal().name, bwp.box.name);
                        goalToRemove.add(flatIdx);

                    } else {
                        newCells[flatIdx].setWall();
                    }

                }

            } else newBoxList.addAll(boxes);

        }


        ArrayList<Goal> newGoalList = new ArrayList<>(State.goals.length);
        Goal[] goals = State.goals;
        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            if (!goalToRemove.contains(goal.flatIdx)) {
                newGoalList.add(goal);

            } else {
                newCells[goal.flatIdx].removeGoal();
                newCells[goal.flatIdx].setWall();
            }
        }


        TreeSet<AgentWithPos> agents = State.agentsWithPos(state.agentPos, State.agents);
        return new State(agents, newBoxList, newGoalList, newCells);

    }*/

/*
    public static State setWallsForUnrequitedObjs(State state, Cell[] cells,
                                                  StaticValueKeeper initStaticVal,
                                                  GoalWrapper completedGoals
    ) {
        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);

        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);


        for (AgentWithPos awp : agentsWithoutGoal) {
            ArrayList<BoxWithPos> boxes = boxesByColor.get(awp.agent.color);
            if (boxes == null || boxes.isEmpty()) {
                agentsWithoutGoalAndBoxes.add(awp);
            }
        }

        if (boxesWithoutGoal.isEmpty() && agentsWithoutGoalAndBoxes.isEmpty()) return state;

        Cell[] dupCells = Util.makeDuplicateCell(cells);
        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {
            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, dupCells);
            if (bestPos == -1) continue;

            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }
            Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
            newGoalList.add(newGoal);
            dupCells[bestPos].setWall();
            if (Main.DEBUG) {
                Print.print("Made goal: " + awp);
            }
        }


        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            TreeSet<AgentWithPos> val = agentsByColor.get(bwp.box.color);
            if (val == null || val.isEmpty()) continue;
            int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
            if (bestPos == -1) continue;
            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }

            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
            newGoalList.add(newG);
            dupCells[bestPos].setWall();
            if (Main.DEBUG) {
                Print.print("Made goal: " + bwp);
                if (bwp.box.name == 'G') {
                    Print.succeeded("Here");
                }

            }
        }



        Cell[] newCells = Util.duplicateCellsWithoutGoals(initStaticVal.cells);
        for (int flatIdx : completedGoals.flatIdxSet) {
            Cell cell = newCells[flatIdx];
            cell.removeGoal();
            cell.setWall();
        }

        //Cell[] newCells = Util.duplicateCellsWithoutGoals(cells);
        return new State(obj2.agentWithPos, obj2.boxWithPos, newGoalList, newCells);
    }
*/




    public static State setWallsForUnrequitedObjs(State state, Cell[] cells,
                                                  StaticValueKeeper initStaticVal,
                                                  GoalWrapper completedGoals,
                                                  IntOpenHashSet removedItems) {
        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);


        Cell[] dupCells = Util.makeDuplicateCell(cells);

        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);

        for (AgentWithPos awp1 : agentsWithoutGoal) {
            ArrayList<BoxWithPos> boxes = boxesByColor.get(awp1.agent.color);
            if (boxes == null || boxes.isEmpty()) {
                agentsWithoutGoalAndBoxes.add(awp1);

            } else {
                TreeSet<AgentWithPos> agentsOfSameColor = agentsByColor.get(awp1.agent.color);
                if (agentsOfSameColor.size() >= 3) {

                    for (AgentWithPos awp2 :agentsOfSameColor) {
                        if (awp2.agent.number == awp1.agent.number) continue;
                        if (LevelSplit.isReachable2(dupCells, awp1.flatIdx, awp2.flatIdx)) {
                            agentsWithoutGoalAndBoxes.add(awp1);
                            break;
                        }
                    }


                }
            }
        }


        if (boxesWithoutGoal.isEmpty() && agentsWithoutGoalAndBoxes.isEmpty()) return state;

    // Above, just finds the the agents that have no goals and boxes.

        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);

    // Find appropriate positions for agents without boxes and goal, and turn them positions into goals.
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {

            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, dupCells);
            if (bestPos == -1) continue;

            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }

            Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
            newGoalList.add(newGoal);
            dupCells[bestPos].setGoal(newGoal);
        }


    //  Handle boxes that have no goals.

        ObjectOpenHashSet<BoxWithPos> boxesToRemove = new ObjectOpenHashSet<>(boxesWithoutGoal.size());
        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            TreeSet<AgentWithPos> agentsOfBoxColor = agentsByColor.get(bwp.box.color);
            Cell cell = dupCells[bwp.flatIdx];

            if (agentsOfBoxColor == null || agentsOfBoxColor.isEmpty()) {
                boxesToRemove.add(bwp);
                cell.setWall();
                // A box without any agents of its color should never be on a goal cell.
                if (Main.DEBUG) Assert.equals(cell.isGoal(), false);
                continue;
            }

            // TODO is this box reachable for agents?
            // TODO Can a agent reach to boxes without goal thats been turned into goals?

    // Case 1: box's cell is a goal cell.
        // -if box on it's goal cell, set a wall on it and remove the box from the box list.
        // -if box is others goal cell -> if it is reachable, find a position and make it a goal cell, otherwise don't do anything.
            Goal goal = cell.goal();
            if (goal != null) {
                if (goal.name == bwp.box.name) {
                    completedGoals.add(goal);
                    boxesToRemove.add(bwp);
                    cell.removeGoal();
                    cell.setWall();
                    continue;
                } else {
                    for (AgentWithPos awp : agentsOfBoxColor) {
                        if (LevelSplit.isReachable2(dupCells, bwp.flatIdx, awp.flatIdx)) {
                            int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
                            if (bestPos == -1) continue;
                            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
                            newGoalList.add(newG);
                            break;
                        }
                    }
                }
                continue;
            }


    // Case 2: box's cell is not a goal cell
        // -if an agent can reach to it, find a appropriate pos and make it a gaol cell for the box.
        // -if no agent can reach to it, they are just walls, so replace them with walls and remove them from box list.
            boolean isReachable = false;
            for (AgentWithPos awp : agentsOfBoxColor) {
                isReachable = LevelSplit.isReachable2(dupCells, bwp.flatIdx, awp.flatIdx);
                if (isReachable) {
                    int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
                    if (bestPos == -1) continue;
                    if (Main.DEBUG) {
                        Assert.equals(dupCells[bestPos].isWall(), false);
                        Assert.equals(dupCells[bestPos].isGoal(), false);
                    }

                    Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
                    newGoalList.add(newG);
                    break;
                }
            }


            if (!isReachable) {
                if (!isBlockingPath(bwp.flatIdx, cells)) {
                    boxesToRemove.add(bwp);
                    cell.setWall();
                }
            }

        }

        ArrayList<BoxWithPos> newBoxList = new ArrayList<>(obj2.boxWithPos.size());
        for (BoxWithPos bwp: obj2.boxWithPos) {
            if (!boxesToRemove.contains(bwp)) {
                newBoxList.add(bwp);
            }
        }


        //Cell[] newCells = Util.duplicateCellsWithoutGoals(initStaticVal.cells);
        for (int flatIdx : completedGoals.flatIdxSet) {
            //Cell cell = newCells[flatIdx];
            Cell cell = dupCells[flatIdx];
            cell.removeGoal();
            cell.setWall();
        }

        return new State(obj2.agentWithPos, newBoxList, newGoalList, dupCells);
    }

/*
    public static State setWallsForUnrequitedObjs(State state, Cell[] cells,
                                                  StaticValueKeeper initStaticVal,
                                                  GoalWrapper completedGoals
    ) {
        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);
        Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx = obj2.boxesByFlatIdx;


        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);


        for (AgentWithPos awp : agentsWithoutGoal) {
            ArrayList<BoxWithPos> boxes = boxesByColor.get(awp.agent.color);
            if (boxes == null || boxes.isEmpty()) {
                agentsWithoutGoalAndBoxes.add(awp);
            }
        }

        if (boxesWithoutGoal.isEmpty() && agentsWithoutGoalAndBoxes.isEmpty()) return state;

        // Agents
        Cell[] dupCells = Util.makeDuplicateCell(cells);
        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {
            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, dupCells);
            if (bestPos == -1) continue;

            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }
            Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
            newGoalList.add(newGoal);
            dupCells[bestPos].setWall();
            if (Main.DEBUG) {
                Print.print("Made goal: " + awp);
            }
        }


        // Boxes
        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            TreeSet<AgentWithPos> val = agentsByColor.get(bwp.box.color);
            if (val == null || val.isEmpty()) continue;
            TreeSet<AgentWithPos> agents = agentsByColor.get(bwp.box.color);
            if (agents == null || agents.isEmpty()) continue;

            for (AgentWithPos awp : agents) {
                if (LevelSplit.isReachable2(cells, bwp.flatIdx, awp.flatIdx)) {
                    int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
                    if (bestPos == -1) continue;
                    Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
                    newGoalList.add(newG);
                    dupCells[bestPos].setWall();

                    if (Main.DEBUG) {
                        Print.print("Made goal: " + bwp);
                        Assert.equals(dupCells[bestPos].isWall(), false);
                        Assert.equals(dupCells[bestPos].isGoal(), false);
                    }
                    break;
                }
            }

        }


        // This for boxes that cannot be reached to it's goal but an agent can reach to box.
        ArrayList<BoxWithPos> blockedBoxes = new ArrayList<>();
        Goal[] boxGoals = State.boxGoals;
        for (int i = 0; i < boxGoals.length; i++) {
            Goal goal = boxGoals[i];
            ArrayList<BoxWithPos> boxes = boxesByName.get(goal.name);
            for (BoxWithPos bwp: boxes) {
                if (LevelSplit.isReachable(cells, goal.flatIdx, bwp.flatIdx)) continue;
                TreeSet<AgentWithPos> agents = agentsByColor.get(bwp.box.color);
                if (agents == null || agents.isEmpty()) continue;

                for (AgentWithPos awp : agents) {
                    if (LevelSplit.isReachable2(dupCells, bwp.flatIdx, awp.flatIdx )) {
                        blockedBoxes.add(bwp);
                        break;
                    }
                }
            }
        }


        for (BoxWithPos bwp: blockedBoxes) {
            int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
            if (bestPos == -1) continue;
            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
            newGoalList.add(newG);
            dupCells[bestPos].setWall();
        }




        Cell[] newCells = Util.duplicateCellsWithoutGoals(initStaticVal.cells);
        for (int flatIdx : completedGoals.flatIdxSet) {
            Cell cell = newCells[flatIdx];
            cell.removeGoal();
            cell.setWall();
        }



        //Cell[] newCells = Util.duplicateCellsWithoutGoals(cells);
        return new State(obj2.agentWithPos, obj2.boxWithPos, newGoalList, newCells);
    }
*/


    static int findNearestNonBlockingPosition(int startFlatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;

        boolean[] visited = new boolean[cells.length];
        PriorityQueue<Integer> queue = new PriorityQueue<>(Comparator.comparingInt(
                idx -> computeSearchPriority(idx, startFlatIdx, cells)
        ));

        queue.add(startFlatIdx);
        visited[startFlatIdx] = true;

        int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        int bestIdx = -1;
        int bestScore = Integer.MAX_VALUE;

        while (!queue.isEmpty()) {
            int curFlatIdx = queue.poll();

            if (!cells[curFlatIdx].isWall() && cells[curFlatIdx].goal() == null) {
                if (!isBlockingPath(curFlatIdx, cells)) {
                    int score = computeSearchPriority(curFlatIdx, startFlatIdx, cells);
                    if (score < bestScore) {
                        bestScore = score;
                        bestIdx = curFlatIdx;
                    }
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

        return bestIdx; // Return the best scoring valid position.
    }


    static int computeSearchPriority(int idx, int startIdx, Cell[] cells) {
        int[] rcStart = Util.unflattenedIdx(startIdx);
        int[] rcCur = Util.unflattenedIdx(idx);

        int distFromStart = Math.abs(rcStart[0] - rcCur[0]) + Math.abs(rcStart[1] - rcCur[1]);
        int wallDist = computeDistanceToNearestWall(rcCur[0], rcCur[1], cells);

        int wallAdjacency = countAdjacentWalls(rcCur[0], rcCur[1], cells);
        int cornerBonus = (wallAdjacency >= 2) ? - CORNER_BONUS : 0;

        return distFromStart + wallDist * 2 + cornerBonus;
    }


    static int countAdjacentWalls(int r, int c, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;
        int count = 0;
        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : DIR) {
            int nr = r + d[0], nc = c + d[1];
            if (nr < 0 || nr >= numRows || nc < 0 || nc >= numCols) {
                count++;
            } else {
                int neighborIdx = Util.flattenedIdx(nr, nc);
                if (cells[neighborIdx].isWall()) count++;
            }
        }
        return count;
    }


    static int computeDistanceToNearestWall(int r, int c, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;

        int minDist = Integer.MAX_VALUE;

        for (int rr = 0; rr < numRows; rr++) {
            for (int cc = 0; cc < numCols; cc++) {
                int idx = Util.flattenedIdx(rr, cc);
                if (cells[idx].isWall()) {
                    int dist = Math.abs(rr - r) + Math.abs(cc - c);
                    if (dist < minDist) minDist = dist;
                }
            }
        }

        return minDist;
    }



    static boolean isBlockingPath2(int flatIdx, Cell[] cells,  IntOpenHashSet agentBoxGoalPosSet) {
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

        // Only the connected floor‑region that can be reached from the first neighbour nbr[0]
        // without stepping on the candidate square is explored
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
/*        for (int i = 1; i < n; i++){
            if (!seen[nbr[i]]) return true;
        }*/


        int counter = 0;
        for (int pos : agentBoxGoalPosSet) {
            if (seen[pos] || pos == flatIdx) counter++;
        }

        if (counter == 0) return false;
        if (counter == agentBoxGoalPosSet.size()) return false;
        return true;
    }



    static boolean isBlockingPath(int flatIdx, Cell[] cells) {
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

}
