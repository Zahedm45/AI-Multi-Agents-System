import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

public class CleanLevel {
    static int CORNER_BONUS = 10;
    static int allowNumAgentWithSameColor = 3;
    static State lastState;

    private static IntOpenHashSet findReachableBoxes(Cell[] cells, EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor, 
                                                   ArrayList<BoxWithPos> allBoxes) {
        IntOpenHashSet reachableBoxes = new IntOpenHashSet();
        
        // For each color
        for (Map.Entry<Color, TreeSet<AgentWithPos>> entry : agentsByColor.entrySet()) {
            Color agentColor = entry.getKey();
            TreeSet<AgentWithPos> agents = entry.getValue();
            
            // Create a temporary cell array where boxes of other colors are walls
            Cell[] tempCells = Util.makeDuplicateCell(cells);
            for (BoxWithPos bwp : allBoxes) {
                if (bwp.box.color != agentColor) {
                    tempCells[bwp.flatIdx].setWall();
                }
            }
            
            // For each agent of this color
            for (AgentWithPos agent : agents) {
                Queue<Integer> queue = new ArrayDeque<>();
                BitSet visited = new BitSet(cells.length);
                
                // Start BFS from agent position
                queue.add(agent.flatIdx);
                visited.set(agent.flatIdx);
                
                while (!queue.isEmpty()) {
                    int curPos = queue.poll();
                    
                    // Check for boxes of matching color at this position
                    for (BoxWithPos box : allBoxes) {
                        if (box.box.color == agentColor && box.flatIdx == curPos) {
                            reachableBoxes.add(box.box.hash);
                        }
                    }
                    
                    // Add neighbors
                    int[] rc = Util.unflattenedIdx(curPos);
                    int row = rc[0], col = rc[1];
                    
                    // Check all 4 directions
                    int[][] dirs = {{-1,0}, {1,0}, {0,-1}, {0,1}};
                    for (int[] dir : dirs) {
                        int newRow = row + dir[0];
                        int newCol = col + dir[1];
                        
                        if (!Util.inBounds(newRow, newCol)) continue;
                        
                        int newPos = Util.flattenedIdx(newRow, newCol);
                        if (visited.get(newPos)) continue;
                        if (tempCells[newPos].isWall()) continue;
                        
                        queue.add(newPos);
                        visited.set(newPos);
                    }
                }
            }
        }
        
        return reachableBoxes;
    }

    public static State setWallsForUnrequitedObjs(State state, Cell[] cellss,
                                                  StaticValueKeeper initStaticVal,
                                                  GoalWrapper completedGoals,
                                                  IntOpenHashSet removedItems) {
        if (lastState == state) return state;

        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);
        TreeSet<AgentWithPos> agentsWithPos = obj2.agentWithPos;

        Cell[] dupCells = Util.makeDuplicateCell(cellss);
        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);
        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);
        TreeSet<AgentWithPos> newAgentList = new TreeSet<>();

        // First find all reachable boxes using BFS from each agent
        IntOpenHashSet reachableBoxes = findReachableBoxes(dupCells, agentsByColor, obj2.boxWithPos);

        // Handle boxes without goals
        ObjectOpenHashSet<BoxWithPos> boxesToRemove = new ObjectOpenHashSet<>(boxesWithoutGoal.size());
        
        // First check all boxes for reachability
        for (BoxWithPos bwp : obj2.boxWithPos) {
            Cell cell = dupCells[bwp.flatIdx];
            
            // If box is not reachable by any agent and not blocking a path, convert to wall
            if (!reachableBoxes.contains(bwp.box.hash) && !isBlockingPath(bwp.flatIdx, dupCells)) {
                boxesToRemove.add(bwp);
                cell.setWall();
                if (cell.isGoal()) {
                    Goal goal = cell.goal();
                    if (goal.name == bwp.box.name) {
                        completedGoals.add(goal);
                    }
                    cell.removeGoal();
                }
                continue;
            }
        }

        // Handle agents without goals or boxes
        // If an agent has no personal goal and there are at least 3 other agents of the same colour that can
        // already cooperate, convert this agent's square (or a nearby safe square) into a permanent goal.

        // Collect agents that we want to replace by static 'parking goals'.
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

            //Rule 2 ‑ there are ≥ 4 agents of this colour in total ( at least 3 *other* team‑mates remain after
            // we park this one ) and at least one of those team‑mates is reachable.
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

        BitSet agentsToRemove = new BitSet();

        // Find appropriate positions for agents without boxes and goal, and turn them positions into goals.
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {
            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, dupCells);
            if (bestPos == -1) continue;

            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }

            if (bestPos == awp.flatIdx) {
                dupCells[awp.flatIdx].setWall();
                agentsToRemove.set(awp.agent.number);
            } else {
                Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
                newGoalList.add(newGoal);
                dupCells[bestPos].setGoal(newGoal);
            }
        }

        // Add all agents except those marked for removal
        for (AgentWithPos awp : agentsWithPos) {
            if (!agentsToRemove.get(awp.agent.number)) {
                newAgentList.add(awp);
            }
        }

        // Then handle remaining boxes without goals
        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            // Skip if already marked for removal
            if (boxesToRemove.contains(bwp)) continue;
            
            TreeSet<AgentWithPos> agentsOfBoxColor = agentsByColor.get(bwp.box.color);
            Cell cell = dupCells[bwp.flatIdx];

            // Case 1: Box has no agents of its color - convert to wall
            if (agentsOfBoxColor == null || agentsOfBoxColor.isEmpty()) {
                boxesToRemove.add(bwp);
                cell.setWall();
                if (Main.DEBUG) Assert.equals(cell.isGoal(), false);
                continue;
            }

            // Case 2: Box is on a goal cell
            Goal goal = cell.goal();
            if (goal != null) {
                if (goal.name == bwp.box.name) {
                    // Box is on its own goal - mark as completed
                    completedGoals.add(goal);
                    boxesToRemove.add(bwp);
                    cell.removeGoal();
                    cell.setWall();
                    continue;
                } else {
                    // Box is on another box's goal - try to find a new position if reachable
                    if (reachableBoxes.contains(bwp.box.hash)) {
                        int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
                        if (bestPos != -1) {
                            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
                            newGoalList.add(newG);
                        }
                    } else {
                        boxesToRemove.add(bwp);
                        cell.setWall();
                    }
                }
                continue;
            }

            // Case 3: Box is not on a goal cell
            if (reachableBoxes.contains(bwp.box.hash)) {
                int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, dupCells);
                if (bestPos != -1) {
                    if (Main.DEBUG) {
                        Assert.equals(dupCells[bestPos].isWall(), false);
                        Assert.equals(dupCells[bestPos].isGoal(), false);
                    }
                    Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
                    newGoalList.add(newG);
                }
            } else {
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

        // Update cells for completed goals
        for (int flatIdx : completedGoals.flatIdxSet) {
            Cell cell = dupCells[flatIdx];
            cell.removeGoal();
            cell.setWall();
        }

        lastState = new State(newAgentList, newBoxList, newGoalList, dupCells);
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
        if (n < 2) return false;        // 0 or 1 neighbour -> can't split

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
        if (n < 2) return false;        // 0 or 1 neighbour -> can't split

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
