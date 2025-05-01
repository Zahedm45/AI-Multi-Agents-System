import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

public class RegionLabelling {

    Cell[] cells; // flattened grid
    int numRows = Main.numRows;
    int numCols = Main.numCols;
    int[] regionIds = new int[numRows * numCols];


    public int[] labelRegions(Cell[] cells, int numRows, int numCols) {
        int[] regionIds = new int[numRows * numCols];
        Arrays.fill(regionIds, -1); // -1 means unreachable/unvisited

        int regionId = 0;

        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < numCols; col++) {
                int idx = Util.flattenedIdx(row, col);
                if (!cells[idx].wall() && regionIds[idx] == -1) {
                    floodFill(cells, regionIds, numRows, numCols, row, col, regionId);
                    regionId++;
                }
            }
        }

        return regionIds;
    }

    private void floodFill(Cell[] cells, int[] regionIds, int numRows, int numCols,
                           int startRow, int startCol, int regionId) {

        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{startRow, startCol});

        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            int row = pos[0], col = pos[1];
            int idx = Util.flattenedIdx(row, col);

            if (row < 0 || row >= numRows || col < 0 || col >= numCols) continue;
            if (cells[idx].wall() || regionIds[idx] != -1) continue;

            regionIds[idx] = regionId;

            // Add neighbors
            queue.add(new int[]{row - 1, col});
            queue.add(new int[]{row + 1, col});
            queue.add(new int[]{row, col - 1});
            queue.add(new int[]{row, col + 1});
        }
    }





}
