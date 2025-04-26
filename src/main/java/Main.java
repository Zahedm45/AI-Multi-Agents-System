import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {

    public static HashMap<Coordinate, HashMap<Coordinate, Integer>> distances;
    public static Int2ObjectMap<Int2IntMap> distances2;

    public final static int MAX_NUM_AGENTS = 10;
    public final static int MAX_NUM_BOXES = 26;
    public final static int MAX_NUM_COLOR = 10;
    public final static int MAX_NUM_ROWS = 64;
    public static int numRows;
    public static int numCols;
    public static int numberOfCells;
    public static int numOfWalls;
    public static boolean isTest = false;
    public static String levelName = "";
    public static String strategy = "";
    public static int numOfTotalGoals;
    public static int numOfBoxes;
    public static boolean DEBUG = true;


    public static State parseLevel(BufferedReader serverMessages) throws IOException {
        serverMessages.readLine(); // #domain
        serverMessages.readLine(); // hospital
        // Read Level name
        serverMessages.readLine(); // #levelname
        levelName = serverMessages.readLine(); // <name>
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

        numberOfCells = numRows * numCols;
        /* ------------------------ Initialize an object of State ----------------------------- */

        Cell[][] cells = new Cell[numRows][numCols];
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[i].length; j++) {
                cells[i][j] = new Cell(new Coordinate(i, j));
            }
        }


        TreeSet<Agent> agents = new TreeSet<>();
        ArrayList<Box> boxes = new ArrayList<>(Main.MAX_NUM_BOXES);
        ArrayList<Coordinate> walls = new ArrayList<>(Main.numberOfCells);

        for (int row = 0; row < numRows; ++row) {
            line = levelLines.get(row);
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                //Coordinate newPos = new Coordinate(row, col);
                Coordinate coords = cells[row][col].coords();


                if ('0' <= c && c <= '9') {
                    // Agent on cell
                    //state.addAgent(new Agent(coords, c, agentColors[c - '0']));
                    int intVal = c - '0';
                    agents.add(new Agent(coords, intVal, agentColors[intVal]));

                } else if ('A' <= c && c <= 'Z') {
                    // Box on cell
                    //state.addBox(new Box(coords, c, boxColors[c - 'A']));
                    boxes.add(new Box(coords, c, boxColors[c - 'A']));
                    Main.numOfBoxes++;

                } else if (c == '+') {
                    // Wall on cell
                    //state.addWall(row, col);
                    //walls.add(new Coordinate(row, col));
                    walls.add(cells[row][col].coords());

                }
            }
        }



        /* ------------------------ Reads the goal cells ----------------------------- */
        ArrayList<Goal> goals = new ArrayList<>();
        line = serverMessages.readLine();
        int row = 0;
        while (!line.startsWith("#")) {
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                if (('0' <= c && c <= '9')) {
                    Goal goal = new Goal(cells[row][col].coords(), c, GoalType.agent);
                    //state.addGoal(goal);
                    goals.add(goal);

                } else if ('A' <= c && c <= 'Z') {
                    Goal goal = new Goal(cells[row][col].coords(), c, GoalType.box);
                    //state.addGoal(goal);
                    goals.add(goal);
                }
            }
            ++row;
            line = serverMessages.readLine();
        }
        Main.numOfTotalGoals = goals.size();
        Main.numOfWalls = walls.size();
        State state = new State(cells, agents, boxes, walls);
        State.addGoals(state, goals);
        return state;
    }


    public static ApplicableAction[][] search(State initialState, Frontier frontier) {
        //System.err.format("Starting %s.\n", frontier.getName());
        switch (strategy) {
            case "-astar":
                //return GraphSearch.search(initialState, frontier);
                return new SerialOrdering(initialState, frontier).search();
/*            case "-cbs":
                return CBS.search(initialState, frontier);
            case "-pop":
                return new SerialOrdering(initialState, frontier).search();*/
            case "-bfs":
                return GraphSearch.search(initialState, frontier);
            default:
        }
        return null;
    }

    public static void main(String[] args) throws IOException {



        System.err.println("SearchClient initializing. I am sending this using the error output stream.");
        // Send client name to server.
        System.out.println("SearchClient");
        // We can also print comments to stdout by prefixing with a #.
        System.out.println("#This is a comment.");

        // Parse the level.
        BufferedReader serverMessages = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.US_ASCII)
        );
        State initState = Main.parseLevel(serverMessages);
        ZobristHash.init(initState);



        Test test = null;
        if (args.length > 0) {
            String lastArg = args[args.length - 1].toLowerCase(Locale.ROOT);
            if (lastArg.equals("-test")) {
                isTest = true;
                test = new Test(Util.StateDeepCopy(initState));
            }
        }

        Main.distances = Dist.computeShortestPath(initState.getCells());
        Dist.convert();

        if (isTest) {
            //test.run();
            test.testHelper2.SerialOrderingTest();
            return;
        }


        // Select search strategy.
        Frontier frontier;
        if (args.length > 0) {
            strategy = args[0].toLowerCase(Locale.ROOT);
            switch (strategy) {
                case "-bfs":
                    frontier = new FrontierBFS();
                    break;
                case "-cbs":
                    frontier = new FrontierCBS();
                    break;
                case "-pop":
                    frontier = new FrontierPOP();
                    break;
                case "-astar":
                    frontier = new FrontierBestFirst(new HeuristicAStar(initState));
                    break;
                default:
                    frontier = new FrontierBFS();
                    System.err.println("Defaulting to BFS search. Use arguments -bfs, -dfs, -astar, -wastar, or " +
                            "-greedy to set the search strategy.");
            }
        } else {
            frontier = new FrontierBFS();
            System.err.println("Defaulting to BFS search. Use arguments -bfs, -dfs, -astar, -wastar, or -greedy to " +
                    "set the search strategy.");
        }

        // Search for a plan.
        ApplicableAction[][] plan;
        try {
            plan = Main.search(initState, frontier);
        } catch (OutOfMemoryError ex) {
            System.err.println("Maximum memory usage exceeded.");
            plan = null;
        }


        // Print plan to server.
        if (plan == null) {
            System.err.println("Unable to solve level.");
            System.exit(0);
        } else {
            System.err.format("Found solution of length %,d.\n", plan.length);

            for (ApplicableAction[] jointAction : plan) {
                System.out.print(jointAction[0].action.name + "@" + jointAction[0].action.name);
                for (int action = 1; action < jointAction.length; ++action) {
                    System.out.print("|");
                    System.out.print(jointAction[action].action.name);
                }
                System.out.println();
                // We must read the server's response to not fill up the stdin buffer and block the server.
                serverMessages.readLine();
            }
        }


    }


}


















