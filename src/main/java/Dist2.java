import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

import java.util.*;

/**
 * Re‑implementation of the original Dist class that stores the inner distance
 * rows in a fastutil {@code Int2IntMap} to avoid boxing.
 *
 *  • Outer key  : the start‑cell {@link Coordinate} object.
 *  • Inner map  : key = destination‑coordinate id (int), value = path length.
 *
 *  The public API stays almost identical; only method signatures now accept
 *  {@code Map<Coordinate,Int2IntMap>} instead of nested HashMaps.
 */
public final class Dist2 {

    /* ---------------------------------------------------------------------- */
    /*  ALL‑PAIRS DISTANCES                                                   */
    /* ---------------------------------------------------------------------- */

    public static Map<Coordinate, Int2IntMap> computeShortestPath(Cell[][] cells) {
        int rows = cells.length;
        int cols = cells[0].length;

        Map<Coordinate, Int2IntMap> distances = new HashMap<>(Main.numberOfCells);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell start = cells[r][c];
                if (!start.isWall()) {
                    Int2IntMap row = bfs(cells, start);
                    distances.put(start.coords(), row);
                }
            }
        }
        return distances;
    }

    /* ---------------------------------------------------------------------- */
    /*  BFS FROM ONE CELL                                                     */
    /* ---------------------------------------------------------------------- */

    private static Int2IntMap bfs(Cell[][] cells, Cell start) {
        int rows = cells.length;
        int cols = cells[0].length;

        Int2IntMap dist = new Int2IntOpenHashMap();
        dist.defaultReturnValue(Integer.MAX_VALUE);

        Deque<Cell> q = new ArrayDeque<>();
        Set<Coordinate> visited = new HashSet<>();

        q.add(start);
        visited.add(start.coords());
        dist.put(start.coords().hashCode(), 0);

        int[][] DIR = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        while (!q.isEmpty()) {
            Cell cur = q.poll();
            int curDist = dist.get(cur.coords().hashCode());
            int r = cur.coords().row();
            int c = cur.coords().col();

            for (int[] d : DIR) {
                int nr = r + d[0], nc = c + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;

                Cell nxt = cells[nr][nc];
                if (nxt.isWall() || !visited.add(nxt.coords())) continue;

                dist.put(nxt.coords().hashCode(), curDist + 1);
                q.add(nxt);
            }
        }
        return dist;
    }

    /* ---------------------------------------------------------------------- */
    /*  DEBUG / VISUALISATION                                                 */
    /* ---------------------------------------------------------------------- */

    public static void printShortestPath(Cell src, Cell[][] cells,
                                         Map<Coordinate, Int2IntMap> distances) {
        Coordinate sPos = src.coords();
        System.err.printf("\nSource cell: (%d, %d)\n", sPos.row(), sPos.col());

        Int2IntMap row = distances.get(sPos);
        if (row == null) {
            System.err.println("[no distances recorded]\n");
            return;
        }
        int undef = row.defaultReturnValue();

        StringBuilder sb = new StringBuilder("\n");
        for (int r = 0; r < cells.length; r++) {
            for (int c = 0; c < cells[r].length; c++) {
                int d = row.get(cells[r][c].coords().hashCode());
                if (d == undef) {
                    sb.append("+  ");
                } else {
                    String v = String.format("%02d", d);
                    if (r == sPos.row() && c == sPos.col()) {
                        sb.append("\033[33m").append(v).append("\033[0m ");
                    } else sb.append(v).append(' ');
                }
            }
            sb.append('\n');
        }
        System.err.print(sb);
    }

    /* ---------------------------------------------------------------------- */
    /*  LOOK‑UPS                                                              */
    /* ---------------------------------------------------------------------- */

    public static Integer shortestPath(Cell src, Cell dst,
                                       Map<Coordinate, Int2IntMap> distances) {
        return shortestPath(src.coords(), dst.coords(), distances);
    }

    public static Integer shortestPath(Coordinate src, Coordinate dst,
                                       Map<Coordinate, Int2IntMap> distances) {
        Int2IntMap row = distances.get(src);
        if (row == null) return null;
        int val = row.get(dst.hashCode());
        return (val == row.defaultReturnValue()) ? null : val;
    }

    /**
     * Returns the closest agent in {@code agents} to {@code destCoords} and
     * stores it in {@code agentWrapper[0]}.  Result is the distance minus one
     * (because the agent only needs to reach a neighbouring cell).
     */
/*    public static int minDistAmongAgents(List<Agent> agents, Coordinate destCoords,
                                         Agent[] agentWrapper) {
        if (agents.isEmpty()) {
            Assert.fail("No agents were given. Probably there exists a box(s) without a corresponding agent.");
        }
        int destId = destCoords.hashCode();
        int best = Main.numberOfCells;

        for (Agent a : agents) {
            Int2IntMap row = Main.distances.get(a.coords());
            int d = row.get(destId);
            if (d < best) {
                best = d;
                agentWrapper[0] = a;
                if (d <= 1) return best - 1;
            }
        }
        return best - 1; // agent only needs to stand next to the target
    }*/

}
