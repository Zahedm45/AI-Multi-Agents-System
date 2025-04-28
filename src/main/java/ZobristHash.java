import java.util.*;

public class ZobristHash {
    public static long[][][] agentHash;
    public static long[][][] boxHash;

    public static void init(State state) {
        Cell[][] cells = state.getCells();
        int numRows = cells.length;
        int numCols = cells[0].length;

        Agent[] agents = state.getAgents();
        int numAgents = agents.length;

        // Gather unique box characters
        Set<Character> boxNamesSet = new HashSet<>();
        for (ArrayList<Box> boxList : state.getAllBoxesByColor().values()) {
            for (Box box : boxList) {
                boxNamesSet.add(box.name());
            }
        }

        // Build mapping from box char to index
        Map<Character, Integer> boxCharToIndex = new HashMap<>();
  /*      int boxIdx = 0;
        for (char ch : boxNamesSet) {
            boxCharToIndex.put(ch, boxIdx++);
        }*/

        List<Character> chars = new ArrayList<>(boxNamesSet);
        Collections.sort(chars);            // fixed order
        for (int idx = 0; idx < chars.size(); ++idx){
            boxCharToIndex.put(chars.get(idx), idx);
        }



        Random rng = new Random(42);

        // Initialize agent hash table
        int maxAgentNumber = agents[numAgents-1].number();
        agentHash = new long[maxAgentNumber + 1][numRows][numCols];

        // Fill every slot up to maxAgentNumber
        for (int a = 0; a <= maxAgentNumber; a++){
            for (int r = 0; r < numRows; r++) {
                for (int c = 0; c < numCols; c++) {
                    agentHash[a][r][c] = rng.nextLong();
                }
            }
        }


        // Initialize box hash table
        boxHash = new long[boxNamesSet.size()][numRows][numCols];
        for (char ch : boxNamesSet) {
            int idx = boxCharToIndex.get(ch);
            for (int r = 0; r < numRows; r++)
                for (int c = 0; c < numCols; c++)
                    boxHash[idx][r][c] = rng.nextLong();
        }

        // Optional: store boxCharToIndex in static variable if needed in hashing function
        ZobristHash.boxCharToIndex = boxCharToIndex;
    }

    public static Map<Character, Integer> boxCharToIndex;
}

