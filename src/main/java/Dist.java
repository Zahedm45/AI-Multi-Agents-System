/*
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.*;

public class Dist {
    public static HashMap<Coordinate, HashMap<Coordinate, Integer>> computeShortestPath(Cell[][] cells) {
        int rowLen = cells.length;
        int colLen = cells[0].length;

        HashMap<Coordinate, HashMap<Coordinate, Integer>> distances = new HashMap<>(Main.numberOfCells);
        for (int row = 0; row < rowLen; row++) {
            for (int col = 0; col < colLen; col++) {
                Cell startCell = cells[row][col];
                if (!startCell.isWall()) {
                    HashMap<Coordinate, Integer> distancesFromStart = bfs(cells, startCell);
                    distances.put(startCell.coords(), distancesFromStart);
                }
            }
        }

        return distances;
    }




    private static HashMap<Coordinate, Integer> bfs(Cell[][] cells, Cell start) {
        int rows = cells.length;
        int cols = cells[0].length;

        HashMap<Coordinate, Integer> distances = new HashMap<>(Main.numberOfCells);
        Queue<Cell> queue = new LinkedList<>();
        Set<Coordinate> visited = new HashSet<>();

        queue.add(start);

        visited.add(start.coords());
        distances.put(start.coords(), 0);

        int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

        while (!queue.isEmpty()) {
            Cell curCell = queue.poll();
            int curDist = distances.get(curCell.coords());
            int r = curCell.coords().row();
            int c = curCell.coords().col();

            for (int[] curDir : directions) {
                int nr = r + curDir[0];
                int nc = c + curDir[1];

                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    Cell neighbor = cells[nr][nc];
                    if (!visited.contains(neighbor.coords()) && !neighbor.isWall()) {
                        visited.add(neighbor.coords());
                        distances.put(neighbor.coords(), curDist + 1);
                        queue.offer(neighbor);
                    }
                }
            }
        }

        return distances;
    }


    public static void printShortestPath(
            Cell source,
            Cell[][] cell,
            HashMap<Coordinate, HashMap<Coordinate, Integer>> distances) {

        Coordinate sourcePos = source.coords();
        System.err.format("\nSource cell: (" + sourcePos.row() + ", " + sourcePos.col() + ")\n");
        StringBuilder str = new StringBuilder();
        str.append("\n");
        HashMap<Coordinate, Integer> distancesFromSource = distances.get(sourcePos);
        for (int row = 0; row < cell.length; row++) {
            for (int col = 0; col < cell[row].length; col++) {
                Integer dis = distancesFromSource.get(cell[row][col].coords());
                if (dis == null) {
                    str.append("+  ");
                    continue;
                }
                if (row == sourcePos.row() && col == sourcePos.col()) {

                    String st = String.format("%02d", dis);
                    str.append("\033[33m" + st + "\033[0m").append(" ");
                } else {
                    str.append(String.format("%02d", dis)).append(" ");
                }

            }
            str.append("\n");
        }

        str.append("\n");
        System.err.format(str.toString());
    }


    public static Integer shortestPath(
            Cell sourceCell, Cell destCell,
            HashMap<Coordinate, HashMap<Coordinate, Integer>> distances
    ) {
        return Dist.shortestPath(sourceCell.coords(), destCell.coords(), distances);
    }


    public static Integer shortestPath(
            Coordinate sourcePos, Coordinate destPos,
            HashMap<Coordinate, HashMap<Coordinate, Integer>> distances
    ) {
        HashMap<Coordinate, Integer> innerHashMap = distances.get(sourcePos);
        if (innerHashMap != null) {
            return innerHashMap.get(destPos);
        }
        return null;
    }

    public static int minDistAmongAgents(ArrayList<Agent> agents, Coordinate destCoords, Agent[] agentWrapper) {
        if (agents.size() == 0) {
            Assert.fail("No agents were given. Probably there exists a box(s) without a corresponding agent.");
        }
        int dist = Main.numberOfCells;
        for (Agent currAgent: agents) {
            int currDest = Main.distances.get(currAgent.coords()).get(destCoords);
            if (currDest < dist) {
                dist = currDest;
                agentWrapper[0] = currAgent;
                if (currDest <= 1) {
                    return dist -1;
                }
            }
        }

        return dist -1; // -1 because agent just has reach to one the neighbouring cells
    }


    public static void convert() {
        HashMap<Coordinate, HashMap<Coordinate, Integer>> distance1 = Main.distances;
        Int2ObjectMap<Int2IntMap> distances2 = new Int2ObjectOpenHashMap<>(Main.distances.size() + 3);

        for (Map.Entry<Coordinate, HashMap<Coordinate, Integer>> outerEntry : distance1.entrySet()) {
            int outerKey = outerEntry.getKey().hashCode();
            Int2IntMap innerFastMap = new Int2IntOpenHashMap();

            for (Map.Entry<Coordinate, Integer> innerEntry : outerEntry.getValue().entrySet()) {
                int innerKey = innerEntry.getKey().hashCode();
                int value = innerEntry.getValue();
                innerFastMap.put(innerKey, value);
            }

            distances2.put(outerKey, innerFastMap);
        }

        Main.distances2 = distances2;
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
