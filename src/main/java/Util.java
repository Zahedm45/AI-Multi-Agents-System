import java.util.*;

public class Util {
    public static HashMap<Position, HashMap<Position, Integer>> computeShortestPath(Cell[][] cells) {
        int rowLen = cells.length;
        int colLen = cells[0].length;

        HashMap<Position, HashMap<Position, Integer>> distances = new HashMap<>(Main.NUM_CELLS);
        for (int row = 0; row < rowLen; row++) {
            for (int col = 0; col < colLen; col++) {
                Cell startCell = cells[row][col];
                if (!startCell.isWall()) {
                    HashMap<Position, Integer> distancesFromStart = bfs(cells, startCell);
                    distances.put(startCell.getPos(), distancesFromStart);
                }
            }
        }

        return distances;
    }




    private static HashMap<Position, Integer> bfs(Cell[][] cells, Cell start) {
        int rows = cells.length;
        int cols = cells[0].length;

        HashMap<Position, Integer> distances = new HashMap<>(Main.NUM_CELLS);
        Queue<Cell> queue = new LinkedList<>();
        Set<Position> visited = new HashSet<>();

        queue.add(start);

        visited.add(start.getPos());
        distances.put(start.getPos(), 0);

        int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };

        while (!queue.isEmpty()) {
            Cell curCell = queue.poll();
            int curDist = distances.get(curCell.getPos());
            int r = curCell.getPos().getRow();
            int c = curCell.getPos().getCol();

            for (int[] curDir : directions) {
                int nr = r + curDir[0];
                int nc = c + curDir[1];

                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) {
                    Cell neighbor = cells[nr][nc];
                    if (!visited.contains(neighbor.getPos()) && !neighbor.isWall()) {
                        visited.add(neighbor.getPos());
                        distances.put(neighbor.getPos(), curDist + 1);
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
            HashMap<Position, HashMap<Position, Integer>> distances) {

        Position sourcePos = source.getPos();
        System.err.format("\nSource cell: (" + sourcePos.getRow() + ", " + sourcePos.getCol() + ")\n");
        StringBuilder str = new StringBuilder();
        str.append("\n");
        HashMap<Position, Integer> distancesFromSource = distances.get(sourcePos);
        for (int row = 0; row < cell.length; row++) {
            for (int col = 0; col < cell[row].length; col++) {
                Integer dis = distancesFromSource.get(cell[row][col].getPos());
                if (dis == null) {
                    str.append("+  ");
                    continue;
                }
                if (row == sourcePos.getRow() && col == sourcePos.getCol()) {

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
            HashMap<Position, HashMap<Position, Integer>> distances
    ) {
        return Util.shortestPath(sourceCell.getPos(), destCell.getPos(), distances);
    }


    public static Integer shortestPath(
            Position sourcePos, Position destPos,
            HashMap<Position, HashMap<Position, Integer>> distances
    ) {
        HashMap<Position, Integer> innerHashMap = distances.get(sourcePos);
        if (innerHashMap != null) {
            return innerHashMap.get(destPos);
        }
        return null;
    }
}



