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

        Cell[] dupCells = Util.makeDuplicateCell(cells);
        ArrayList<Goal> newGoalList = new ArrayList<>();
        Collections.addAll(newGoalList, State.goals);
        for (AgentWithPos awp : agentsWithoutGoalAndBoxes) {
            int bestPos = findNearestNonBlockingPosition(awp.flatIdx, cells);
            if (bestPos == -1) continue;

            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }
            Goal newGoal = new Goal(bestPos, awp.agent.numChar, GoalType.agent);
            newGoalList.add(newGoal);
            dupCells[bestPos].setWall();
        }


        for (BoxWithPos bwp : boxesWithoutGoal.values()) {
            int bestPos = findNearestNonBlockingPosition(bwp.flatIdx, cells);
            if (bestPos == -1) continue;
            if (Main.DEBUG) {
                Assert.equals(dupCells[bestPos].isWall(), false);
                Assert.equals(dupCells[bestPos].isGoal(), false);
            }

            Goal newG = new Goal(bestPos, bwp.box.name, GoalType.box);
            newGoalList.add(newG);
            dupCells[bestPos].setWall();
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
