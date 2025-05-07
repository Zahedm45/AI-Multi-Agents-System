import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.*;

public class CleanLevel {
    public static State setWallsForUnrequitedObjs(State state, Cell[] cells) {
        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;

        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        ArrayList<AgentWithPos> agentsWithoutGoalAndBoxes = new ArrayList<>(10);


        for (AgentWithPos awp : agentsWithoutGoal) {
            ArrayList<BoxWithPos> boxes = boxesByColor.get(awp.agent.color);
            if (boxes == null || boxes.isEmpty()) {
                agentsWithoutGoalAndBoxes.add(awp);
            }
        }

        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {
            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, cells);
            if (bestPos == -1) continue;
            Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
            newGoalList.add(newGoal);
        }


        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, cells);
            if (bestPos == -1) continue;
            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
            newGoalList.add(newG);
        }



        Cell[] newCells = Util.duplicateCellsWithoutGoals(cells);
        return new State(obj2.agentWithPos, obj2.boxWithPos, newGoalList, newCells);
    }


    static int findNearestNonBlockingPosition(int startFlatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;

        boolean[] visited = new boolean[cells.length];
        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(startFlatIdx);
        visited[startFlatIdx] = true;

        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        int fallbackBestIdx = -1;
        int fallbackBestScore = Integer.MAX_VALUE;

        while (!queue.isEmpty()) {
            int curFlatIdx = queue.poll();

            if (!cells[curFlatIdx].isWall() && cells[curFlatIdx].goal() == null) {
                if (!isBlockingPath(curFlatIdx, cells)) {
                    int score = computeWallProximityScore(curFlatIdx, cells);

                    // Fast return if it's touching the border or in a corner
                    if (score <= -10) { // perfect corner or near two walls
                        return curFlatIdx;
                    }

                    // Otherwise, remember as fallback
                    if (score < fallbackBestScore) {
                        fallbackBestIdx = curFlatIdx;
                        fallbackBestScore = score;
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

        return fallbackBestIdx; // If we never found a corner, pick best found
    }



    static int computeWallProximityScore(int flatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;
        int[] rc = Util.unflattenedIdx(flatIdx);
        int r = rc[0], c = rc[1];

        int score = 0;

        // If the cell is adjacent to a wall or map border, lower the score
        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : DIR) {
            int nr = r + d[0], nc = c + d[1];
            if (nr < 0 || nr >= numRows || nc < 0 || nc >= numCols) {
                score -= 5; // touching map border is very good
            } else {
                int neighborIdx = Util.flattenedIdx(nr, nc);
                if (cells[neighborIdx].isWall()) score -= 3; // adjacent to a wall is good
            }
        }

        // Bonus: corner proximity (even better)
        if ((r == 0 || r == numRows - 1) && (c == 0 || c == numCols - 1)) {
            score -= 10; // perfect corner!
        }

        return score;
    }



/*    static int findNearestNonBlockingPosition(int startFlatIdx, Cell[] cells) {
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
    }*/



    /* true  ⇢ removing flatIdx would disconnect neighbours
false ⇢ neighbours remain in one component           */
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
