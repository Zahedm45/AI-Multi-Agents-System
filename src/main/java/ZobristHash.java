/*
import java.util.Random;

public final class ZobristHash {

    private static final int LETTERS     = 26;   // 'A'..'Z'
    private static final int MAX_AGENTS  = 10;   // id 0..9

    public  static long[][][] agentHash;         // [agentId][row][col]
    public  static long[][][] boxHash;           // [letterIdx][row][col]

    static boolean initialised = false;

    private static int letterToIdx(char ch) {    // A→0, B→1, …
        return ch - 'A';
    }

    public static void init(StateToReplace s) {
        if (initialised) return;

        CellToReplace[][] cellToReplaces = s.cellToReplaces();
        int rows = cellToReplaces.length;
        int cols = cellToReplaces[0].length;

        */
/* Agent table  (exactly 10 rows) *//*

        agentHash = new long[MAX_AGENTS][rows][cols];

        */
/* Box table   (26 rows for A..Z) *//*

        boxHash   = new long[LETTERS][rows][cols];

        */
/* Fill both tables with repeatable randoms *//*

        Random rng = new Random(42);

        for (int a = 0; a < MAX_AGENTS; ++a)
            for (int r = 0; r < rows; ++r)
                for (int c = 0; c < cols; ++c)
                    agentHash[a][r][c] = rng.nextLong();

        for (int l = 0; l < LETTERS; ++l)
            for (int r = 0; r < rows; ++r)
                for (int c = 0; c < cols; ++c)
                    boxHash[l][r][c] = rng.nextLong();

        initialised = true;
    }

    */
/* helper for State.hashCode() *//*

    public static long rndForBox(char letter, int row, int col) {
        return boxHash[letterToIdx(letter)][row][col];
    }

    private ZobristHash() { }
}
*/
