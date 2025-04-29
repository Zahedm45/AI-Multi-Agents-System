/*
import it.unimi.dsi.fastutil.ints.*;

import java.util.ArrayList;

*/
/** Same behaviour as DistFast, but the map keys are Coordinate.hashCode(). *//*

public class Dist2 {

    */
/**
     * Build   hash(src)  ->  Int2IntMap{ hash(dst) -> distance }.
     *//*

    public static Int2ObjectMap<Int2IntMap> computeShortestPath(CellToReplace[][] cellToReplaces) {
        final int rows   = cellToReplaces.length;
        final int cols   = cellToReplaces[0].length;
        final int total  = rows * cols;                   // capacity hint only

        Int2ObjectMap<Int2IntMap> dist = new Int2ObjectOpenHashMap<>(total + 3);

        final int[] dR = { 1, -1, 0, 0 };
        final int[] dC = { 0, 0, 1, -1 };

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {

                CellToReplace start = cellToReplaces[r][c];
                if (start.isWall()) continue;

                int startKey = start.coords().hashCode();

                Int2IntOpenHashMap distFromStart = new Int2IntOpenHashMap();
                distFromStart.defaultReturnValue(Integer.MAX_VALUE);

                IntOpenHashSet visited = new IntOpenHashSet();
                IntArrayFIFOQueue q    = new IntArrayFIFOQueue();

                distFromStart.put(startKey, 0);
                visited.add(startKey);
                q.enqueue(startKey);

                while (!q.isEmpty()) {
                    int curKey = q.dequeueInt();
                    int curR   = curKey / Main.numberOfCells;   // invert hash() formula
                    int curC   = curKey % Main.numberOfCells;
                    int base   = distFromStart.get(curKey);

                    for (int k = 0; k < 4; k++) {
                        int nr = curR + dR[k];
                        int nc = curC + dC[k];
                        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;

                        CellToReplace neigh = cellToReplaces[nr][nc];
                        if (neigh.isWall()) continue;

                        int neighKey = neigh.coords().hashCode();
                        if (!visited.contains(neighKey)) {
                            visited.add(neighKey);
                            distFromStart.put(neighKey, base + 1);
                            q.enqueue(neighKey);
                        }
                    }
                }
                dist.put(startKey, distFromStart);
            }
        }
        return dist;
    }

    */
/* -------- one-liners you can call from the rest of your code ---------- *//*


    public static Integer shortestPath(Coordinate src, Coordinate dst, Int2ObjectMap<Int2IntMap> dist) {
        Int2IntMap fromSrc = dist.get(src.hashCode());
        if (fromSrc == null) return null;                  // src is wall/unseen
        int d = fromSrc.get(dst.hashCode());
        return d == Integer.MAX_VALUE ? null : d;          // null → unreachable
    }

    */
/** Same but with already-flattened keys. *//*

    public static Integer shortestPath(int srcHash, int dstHash, Int2ObjectMap<Int2IntMap> dist) {
        Int2IntMap fromSrc = dist.get(srcHash);
        if (fromSrc == null) return null;
        int d = fromSrc.get(dstHash);
        return d == Integer.MAX_VALUE ? null : d;
    }


    public static int minDistAmongAgents(ArrayList<Agent> agents, Coordinate destCoords, Agent[] agentWrapper) {
        if (agents.size() == 0) {
            Assert.fail("No agents were given. Probably there exists a box(s) without a corresponding agent.");
        }
        int dist = Main.numberOfCells;
        for (Agent currAgent: agents) {
            int currDest = Main.distances2.get(currAgent.coords().hashCode()).get(destCoords.hashCode());
            if (currDest < dist) {
                dist = currDest;
                agentWrapper[0] = currAgent;
                if (currDest <= 1) {
                    return dist -1;
                }
            }
        }

        return dist -1; // -1 because agent just has reach to one the neighbouring cellToReplaces
    }


    public static int minDistIdx(ArrayList<Agent> agents, Coordinate target, Int2ObjectMap<Int2IntMap> distMap) {
        int bestIdx = -1;
        int minDist = Integer.MAX_VALUE;
        int targetId = target.hashCode();

        for (int i = 0; i < agents.size(); i++) {
            Agent agent = agents.get(i);
            Coordinate agentCoord = agent.coords();

            Int2IntMap fromAgent = distMap.get(agentCoord.hashCode());
            if (fromAgent == null || !fromAgent.containsKey(targetId)) continue;

            int dist = fromAgent.get(targetId);
            if (dist < minDist) {
                minDist = dist;
                bestIdx = i;
            }
        }

        return bestIdx;
    }
}
*/
