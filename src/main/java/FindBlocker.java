import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.*;

public class FindBlocker {


    public static boolean isReachable(int srcFlatIdx, int destFlatIdx, Cell[] cells) {
        if (srcFlatIdx == destFlatIdx) return true;  // Already there

        Queue<Integer> open = new ArrayDeque<>();
        IntOpenHashSet visited = new IntOpenHashSet(cells.length);

        open.add(srcFlatIdx);
        visited.add(srcFlatIdx);

        while (!open.isEmpty()) {
            int currentIdx = open.poll();

            if (currentIdx == destFlatIdx) return true;

            int[] rowCol = Util.unflattenedIdx(currentIdx);
            int row = rowCol[0];
            int col = rowCol[1];

            int[] dRows = {-1, 1, 0, 0};
            int[] dCols = {0, 0, -1, 1};

            for (int d = 0; d < 4; d++) {
                int newRow = row + dRows[d];
                int newCol = col + dCols[d];
                if (!Util.inBounds(newRow, newCol)) continue;

                int neighborIdx = Util.flattenedIdx(newRow, newCol);
                if (visited.contains(neighborIdx)) continue;

                if (!cells[neighborIdx].isWall()) {
                    open.add(neighborIdx);
                    visited.add(neighborIdx);
                }
            }
        }

        return false;  // No path found
    }




    public static IntOpenHashSet findBlockersForGoal(int srcFlatIdx, int srcDestFlatIdx, Cell[] cells,
                                                     IntOpenHashSet movableFlatIdxs) {

        Queue<Integer> open = new ArrayDeque<>();
        BitSet visited = new BitSet(cells.length);

        open.add(srcDestFlatIdx);  // Use the provided destination as goal
        visited.set(srcDestFlatIdx);

        while (!open.isEmpty()) {
            int currentIdx = open.poll();
            int[] rowCol = Util.unflattenedIdx(currentIdx);
            int row = rowCol[0];
            int col = rowCol[1];

            // Explore 4 neighbors
            int[] dRows = {-1, 1, 0, 0};
            int[] dCols = {0, 0, -1, 1};

            for (int d = 0; d < 4; d++) {
                int newRow = row + dRows[d];
                int newCol = col + dCols[d];
                if (!Util.inBounds(newRow, newCol)) continue;
                int neighborIdx = Util.flattenedIdx(newRow, newCol);

                if (visited.get(neighborIdx)) continue;

                Cell neighborCell = cells[neighborIdx];
                if (neighborCell.isWall()) continue;

                // Skip movable objects except source or goal
                if (movableFlatIdxs.contains(neighborIdx)
                        && neighborIdx != srcDestFlatIdx
                        && neighborIdx != srcFlatIdx) continue;

                open.add(neighborIdx);
                visited.set(neighborIdx);
            }
        }

        // Only add movable objects that were unreachable
        IntOpenHashSet blockers = new IntOpenHashSet();
        for (int flatIdx : movableFlatIdxs) {
            if (!visited.get(flatIdx)) {
                blockers.add(flatIdx);
            }
        }

        return blockers;
    }



/*
    public static IntOpenHashSet findBlockersForGoal(Goal goal, Cell[] cells,
                                                   IntOpenHashSet movableFlatIdxs
    ) {
        Queue<Integer> open = new ArrayDeque<>();
        BitSet visited = new BitSet(cells.length);
        IntOpenHashSet blockers = new IntOpenHashSet();

        open.add(goal.flatIdx);
        visited.set(goal.flatIdx);

        while (!open.isEmpty()) {
            int currentIdx = open.poll();
            int[] rowCol = Util.unflattenedIdx(currentIdx);
            int row = rowCol[0];
            int col = rowCol[1];

            // Explore neighbors (up, down, left, right)
            int[] dRows = {-1, 1, 0, 0};
            int[] dCols = {0, 0, -1, 1};
            for (int d = 0; d < 4; d++) {
                int newRow = row + dRows[d];
                int newCol = col + dCols[d];
                if (!Util.inBounds(newRow, newCol)) continue;
                int neighborIdx = Util.flattenedIdx(newRow, newCol);

                if (visited.get(neighborIdx)) continue;
                visited.set(neighborIdx);

                Cell neighborCell = cells[neighborIdx];
                if (neighborCell.isWall()) {
                    // Real wall (static wall)
                    blockers.add(neighborIdx);
                    continue;
                }

                if (movableFlatIdxs.contains(neighborIdx)) {
                    // This movable object blocks the path
                    blockers.add(neighborIdx);
                    continue;
                }

                // Free cell — continue BFS
                open.add(neighborIdx);
            }
        }

        return blockers; // flat indices of blockers (could be static walls or objects)
    }
*/

}
