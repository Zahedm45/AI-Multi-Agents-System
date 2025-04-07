import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

public class Main {
    public static int NUM_CELLS;
    public static HashMap<Coordinate, HashMap<Coordinate, Integer>> DISTANCES;
    public final static int MAX_NUM_AGENTS = 10;
    public final static int MAX_NUM_BOXES = 26;
    public final static int MAX_NUM_COLOR = 10;
    public final static int MAX_NUM_ROWS = 64;
    public static int numRows = 0;
    public static int numCols = 0;
    public static boolean isTest = false;

    public static State parseLevel(BufferedReader serverMessages) throws IOException {
        serverMessages.readLine(); // #domain
        serverMessages.readLine(); // hospital
        // Read Level name
        serverMessages.readLine(); // #levelname
        serverMessages.readLine(); // <name>
        // Read colors
        serverMessages.readLine(); // #colors
        Color[] agentColors = new Color[10];
        Color[] boxColors = new Color[26];
        String line = serverMessages.readLine();
        while (!line.startsWith("#")) {
            String[] split = line.split(":");
            Color color = Color.fromString(split[0].strip());
            String[] entities = split[1].split(",");
            for (String entity : entities) {
                char c = entity.strip().charAt(0);
                if ('0' <= c && c <= '9') {
                    agentColors[c - '0'] = color;
                } else if ('A' <= c && c <= 'Z') {
                    boxColors[c - 'A'] = color;
                }
            }
            line = serverMessages.readLine();
        }


        // Read initial state
        // line is currently "#initial"

        ArrayList<String> levelLines = new ArrayList<>(Main.MAX_NUM_ROWS);
        line = serverMessages.readLine();
        // Reads number of columns ans rows
        while (!line.startsWith("#")) {
            levelLines.add(line);
            numCols = Math.max(numCols, line.length());
            ++numRows;
            line = serverMessages.readLine();
        }

        NUM_CELLS = numRows * numCols;
        /* ------------------------ Initialize an object of State ----------------------------- */

        Cell[][] cells = new Cell[numRows][numCols];
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                cells[i][j] = new Cell(new Coordinate(i, j));
            }
        }

        State state = new State(cells);
        for (int row = 0; row < numRows; ++row) {
            line = levelLines.get(row);
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                //Coordinate newPos = new Coordinate(row, col);
                Coordinate coords = cells[row][col].coords();


                if ('0' <= c && c <= '9') {
                    // Agent on cell
                    state.addAgent(new Agent(coords, c, agentColors[c - '0']));

                } else if ('A' <= c && c <= 'Z') {
                    // Box on cell
                    state.addBox(new Box(coords, c, boxColors[c - 'A']));

                } else if (c == '+') {
                    // Wall on cell
                    state.addWall(row, col);

                }
            }
        }


        /* ------------------------ Reads the goal cells ----------------------------- */
        line = serverMessages.readLine();
        int row = 0;
        while (!line.startsWith("#")) {
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                if (('0' <= c && c <= '9')) {
                    Goal goal = new Goal(cells[row][col].coords(), c, GoalType.agent);
                    state.addGoal(goal);

/*                    AgentGoal agentGoal = new AgentGoal(new Position(row, col), c);
                    state.addAgentGoal(agentGoal);*/
                } else if ('A' <= c && c <= 'Z') {
                    Goal goal = new Goal(cells[row][col].coords(), c, GoalType.box);
                    state.addGoal(goal);

/*                    BoxGoal boxGoal = new BoxGoal(new Position(row, col), c);
                    state.addBoxGoal(boxGoal);*/
                }
            }
            ++row;
            line = serverMessages.readLine();
        }


        return state;
    }


    public static void main(String[] args) throws IOException {

        Test test = null;
        if (args.length > 0) {
            String lastArg = args[args.length - 1].toLowerCase(Locale.ROOT);
            if (lastArg.equals("test")) {
                isTest = true;
                test = new Test();
            }
        }

        System.err.println("SearchClient initializing. I am sending this using the error output stream.");
        // Send client name to server.
        System.out.println("SearchClient");
        // We can also print comments to stdout by prefixing with a #.
        System.out.println("#This is a comment.");

        // Parse the level.
        BufferedReader serverMessages = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.US_ASCII)
        );
        State init_state = Main.parseLevel(serverMessages);
        init_state.printState();
        if (isTest) {
            test.initStateTest(init_state);
            test.testDeepCopyOfState();
            //test.stateDeepCopyTest(init_state);
        }


        Main.DISTANCES = Dist.computeShortestPath(init_state.getCells());
        if (isTest) {
            Cell[][] cells = init_state.getCells();
            Dist.printShortestPath(cells[1][1], cells, Main.DISTANCES);
            Dist.printShortestPath(cells[4][17], cells, Main.DISTANCES);
            Dist.printShortestPath(cells[3][8], cells, Main.DISTANCES);

            test.testShortestPathCalculation(Main.DISTANCES, init_state);
            test.isApplicableMethodTest(init_state);
        }





        if (isTest) {
            test.printTestResults();
        }
    }


}


















