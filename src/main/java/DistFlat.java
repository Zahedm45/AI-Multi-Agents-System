import it.unimi.dsi.fastutil.ints.*;
import java.util.*;

/** 100 % coordinate-free shortest-path pre-computation for a flattened grid. */
public final class DistFlat {

    public static Int2ObjectMap<Int2IntMap> computeShortestPath(Cell[] cells,
                                                                final int rows,
                                                                final int cols) {
        final int total = cells.length;
        Int2ObjectMap<Int2IntMap> dist = new Int2ObjectOpenHashMap<>(total + 3);

        for (int startIdx = 0; startIdx < total; startIdx++) {

            if (cells[startIdx].wall()) continue;

            Int2IntOpenHashMap distFromStart = new Int2IntOpenHashMap();
            distFromStart.defaultReturnValue(Integer.MAX_VALUE);

            IntOpenHashSet visited = new IntOpenHashSet();
            IntArrayFIFOQueue q = new IntArrayFIFOQueue();

            distFromStart.put(startIdx, 0);
            visited.add(startIdx);
            q.enqueue(startIdx);

            while (!q.isEmpty()) {
                int curIdx  = q.dequeueInt();
                int curRow  = curIdx / cols;
                int curCol  = curIdx % cols;
                int curDist = distFromStart.get(curIdx);

                // south
                if (curRow + 1 < rows)
                    tryAddNeighbour(curIdx + cols, cells, visited, distFromStart, q, curDist);
                // north
                if (curRow - 1 >= 0)
                    tryAddNeighbour(curIdx - cols, cells, visited, distFromStart, q, curDist);
                // east
                if (curCol + 1 < cols)
                    tryAddNeighbour(curIdx + 1, cells, visited, distFromStart, q, curDist);
                // west
                if (curCol - 1 >= 0)
                    tryAddNeighbour(curIdx - 1, cells, visited, distFromStart, q, curDist);
            }
            dist.put(startIdx, distFromStart);
        }
        return dist;
    }

    /** one-line “safety check + enqueue” extracted as a real (static) method */
    private static void tryAddNeighbour(int nIdx,
                                        Cell[] cells,
                                        IntOpenHashSet visited,
                                        Int2IntOpenHashMap distFromStart,
                                        IntArrayFIFOQueue q,
                                        int baseDist) {

        if (visited.contains(nIdx)) return;
        if (cells[nIdx].wall())       return;

        visited.add(nIdx);
        distFromStart.put(nIdx, baseDist + 1);
        q.enqueue(nIdx);
    }





    public static Integer shortestPath(int srcIdx, int dstIdx,
                                       Int2ObjectMap<Int2IntMap> dist) {

        Int2IntMap fromSrc = dist.get(srcIdx);
        if (fromSrc == null) return null;                   // src was a wall
        int d = fromSrc.get(dstIdx);
        return d == Integer.MAX_VALUE ? null : d;           // null → no path
    }




/*    public static int minDistIdx(List<Agent> agents,
                                 int targetIdx,
                                 Int2ObjectMap<Int2IntMap> dist)
    {
        int bestIdx = -1, min = Integer.MAX_VALUE;
        for (int i = 0; i < agents.size(); i++) {
            int src = agents.get(i).pos();                 // assume Agent stores its cell index
            Int2IntMap fromSrc = dist.get(src);
            if (fromSrc == null) continue;                 // src was a wall (shouldn’t happen)
            int d = fromSrc.get(targetIdx);
            if (d < min) { min = d; bestIdx = i; }
        }
        return bestIdx;
    }*/




    /*    public static int minDistAmongAgents(List<Agent> agents,
                                         int targetIdx,
                                         Int2ObjectMap<Int2IntMap> dist)
    {
        if (agents.isEmpty()) return -1;
        int best = Integer.MAX_VALUE;
        for (Agent a : agents) {
            int d = dist.get(a.pos()).get(targetIdx);
            if (d < best) best = d;
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }*/
}
