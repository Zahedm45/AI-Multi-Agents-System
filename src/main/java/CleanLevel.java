import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class CleanLevel {
    static int CORNER_BONUS = 10;
    static int allowNumAgentWithSameColor = 3;
    static State lastState;

    public static State setWallsForUnrequitedObjs(State state, Cell[] cellss,
                                                  StaticValueKeeper initStaticVal,
                                                  GoalWrapper completedGoals,
                                                  IntOpenHashSet removedItems) {
        if (lastState == state) return state;

        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);


        Cell[] dupCells = Util.makeDuplicateCell(cellss);

        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);

    // If an agent has no personal goal and there are at least 3 other agents of the same colour that can
    // already cooperate, convert this agent’s square (or a nearby safe square) into a permanent goal.

        // Collect agents that we want to replace by static ‘parking goals’.
        for (AgentWithPos awp : agentsWithoutGoal) {
            // Boxes of the same colour
            ArrayList<BoxWithPos> boxesOfAgentColor =
                    boxesByColor.getOrDefault(awp.agent.color, new ArrayList<BoxWithPos>(0));


            // Team‑mates of the same colour (may be null in an exotic single‑agent level)
            TreeSet<AgentWithPos> team =
                    agentsByColor.getOrDefault(awp.agent.color, new TreeSet<>());

       //Rule 1 ‑ no boxes of that color anywhere: the color is useless.

            if (boxesOfAgentColor.isEmpty()) {
                agentsWithoutGoalAndBoxes.add(awp);
                continue;
            }

/*
            Rule 2 ‑ there are ≥ 4 agents of this colour in total ( at least 3 *other* team‑mates remain after
            we park this one ) and at least one of those team‑mates is reachable.
*/
            if (team.size() - 1 >= allowNumAgentWithSameColor) {
                boolean reachableMate = false;
                for (AgentWithPos mate : team) {
                    if (mate.agent.number == awp.agent.number) continue; // skip self
                    if (LevelSplit.isReachable2(dupCells, awp.flatIdx, mate.flatIdx)) {
                        reachableMate = true;
                        break;
                    }
                }
                if (reachableMate) {
                    agentsWithoutGoalAndBoxes.add(awp);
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
                if (!isBlockingPath(bwp.flatIdx, dupCells)) {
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

        lastState = new State(obj2.agentWithPos, newBoxList, newGoalList, dupCells, null, 0);
        return lastState;
    }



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


    /**
     Returns true if setting an unmovable object on the flattened index cell blocks any path. It
     does not consider weather there are objects in blocking region.
     */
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





    static State setWallsForBoxesWithoutAgents(Cell[] cells, StateVal stateVal) {
        EnumSet<Color> colorSet = EnumSet.noneOf(Color.class);
        ArrayList<BoxWithPos> boxesWithoutAgents = stateVal.boxesWithoutAgents;
        for (BoxWithPos bwp: boxesWithoutAgents) {
            Cell cell = cells[bwp.flatIdx];
            if (Main.DEBUG) Assert.equals(cell.isGoal(), false);
            cell.setWall();
            colorSet.add(bwp.box.color);
        }

        int size = stateVal.boxesWithPos.size() - stateVal.boxesWithoutAgents.size();
        ArrayList<BoxWithPos> newBoxList = new ArrayList<>(size);
        for (BoxWithPos bwp : stateVal.boxesWithPos) {
            if (colorSet.contains(bwp.box.color)) continue;
            newBoxList.add(bwp);
        }

        ArrayList<Goal> goals = new ArrayList<>(Arrays.asList(State.goals));
        return new State(stateVal.agentsWithPos, newBoxList, goals, cells, null, 0);
    }

}
