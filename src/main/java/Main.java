import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {

    //public static HashMap<Coordinate, HashMap<Coordinate, Integer>> distances;
    //public static Int2ObjectMap<Int2IntMap> distances;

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
    public static long startTime = System.nanoTime();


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

        Main.numberOfCells = Main.numRows * Main.numCols;
        /* ------------------------ Initialize an object of State ----------------------------- */

        CellToReplace[][] cellToReplaces = new CellToReplace[Main.numRows][Main.numCols];
        for (int i = 0; i < cellToReplaces.length; i++) {
            for (int j = 0; j < cellToReplaces[i].length; j++) {
                cellToReplaces[i][j] = new CellToReplace(new Coordinate(i, j));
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
                //Coordinate coords = cellToReplaces[row][col].coords();


                if ('0' <= c && c <= '9') {
                    // Agent on cell
                    //state.addAgent(new Agent(coords, c, agentColors[c - '0']));
                    int intVal = c - '0';
                    agents.add(new Agent(intVal, agentColors[intVal], row, col));

                } else if ('A' <= c && c <= 'Z') {
                    // Box on cell
                    //state.addBox(new Box(coords, c, boxColors[c - 'A']));
                    boxes.add(new Box(c, boxColors[c - 'A'], row, col));
                    Main.numOfBoxes++;

                } else if (c == '+') {
                    // Wall on cell
                    //state.addWall(row, col);
                    //walls.add(new Coordinate(row, col));
                    walls.add(cellToReplaces[row][col].coords());

                }
            }
        }



        /* ------------------------ Reads the goal cellToReplaces ----------------------------- */
        ArrayList<Goal> agentGoalsList = new ArrayList<>();
        ArrayList<Goal> boxGoalsList = new ArrayList<>();
        line = serverMessages.readLine();
        int row = 0;
        while (!line.startsWith("#")) {
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                if (('0' <= c && c <= '9')) {
                    Goal goal = new Goal(row, col, c, GoalType.agent);
                    agentGoalsList.add(goal);

                } else if ('A' <= c && c <= 'Z') {
                    Goal goal = new Goal(row, col, c, GoalType.box);
                    boxGoalsList.add(goal);
                }
            }
            ++row;
            line = serverMessages.readLine();
        }
        Main.numOfTotalGoals = agentGoalsList.size() + boxGoalsList.size();
        Main.numOfWalls = walls.size();


        List<Agent> agentList = new ArrayList<>(agents);
        Agent[] agentArr = new Agent[agentList.size()];
        int[] agentPos = new int[agents.size()];
        for (int i = 0; i < agentList.size(); i++) {
            Agent agent = agentList.get(i);
            agentPos[i] = Util.flattenedIdx(agent.ROW, agent.COL);
            agentArr[i] = agent;
        }

        int[] boxPos = new int[boxes.size()];
        Box[] boxArr = new Box[boxPos.length];
        for (int i = 0; i < boxPos.length; i++) {
            Box box = boxes.get(i);
            boxPos[i] = Util.flattenedIdx(box.ROW, box.COL);
            boxArr[i] = box;
        }

        Cell[] cellArr = new Cell[numRows * numCols];
        for (Coordinate coords : walls) {
            int pos = Util.flattenedIdx(coords.row(), coords.col());
            cellArr[pos] = new Cell(true, null);
        }


        Goal[] boxGoals = new Goal[boxGoalsList.size()];
        Goal[] goals = new Goal[boxGoalsList.size() + agentGoalsList.size()];

        int counter = 0;
        for (Goal goal: boxGoalsList) {
            int pos = Util.flattenedIdx(goal.row, goal.col);
            cellArr[pos] = new Cell(false, goal);
            boxGoals[counter] = goal;
            goals[counter] = goal;
            counter++;
        }

        Goal[] agentGoals = new Goal[agentGoalsList.size()];
        for (int i = 0; i < agentGoalsList.size(); i++) {
            Goal goal = agentGoalsList.get(i);
            int pos = Util.flattenedIdx(goal.row, goal.col);
            cellArr[pos] = new Cell(false, goal);
            agentGoals[i] = goal;
            goals[boxGoalsList.size() + i] = goal;
        }


        for (int i = 0; i < cellArr.length; i++) {
            if (cellArr[i] == null) cellArr[i] = new Cell(false, null);
        }

        //Goal[] goalsArr = agentGoalsList.toArray(new Goal[0]);

        return new State(agentPos, boxPos, cellArr, agentArr, boxArr, goals, boxGoals, agentGoals);
    }


    public static Action[][] search(State state, String strategy) {
        switch (strategy) {
            case "-astar":
                Frontier frontier = new FrontierBestFirst(new HeuristicAStar(state));
                return GraphSearch.search(state, frontier);
            case "-cso":
                return new SerialOrdering(state).search();
            case "-ls":
                return new LevelSplit(state).search();
            default:
                System.err.println("Defaulting to BFS search. Use arguments -bfs, -dfs, -astar, -wastar, or " +
                        "-greedy to set the search strategy.");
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
        State state = Main.parseLevel(serverMessages);


        Test test = null;
        if (args.length > 0) {
            String lastArg = args[args.length - 1].toLowerCase(Locale.ROOT);
            if (lastArg.equals("-test")) {
                isTest = true;
                test = new Test(state);
            }
        }

        //distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        if (isTest) {
            //test.run();
            Test2 test2 = new Test2(state);
            test2.blockingPathTest();
            test2.findNearestNoBlockingPathTest();
            test2.cleanStateTest();
            test2.findingBlockingObjsTest();
            test2.blockingPathTest2();
            return;
        }


        // Select search strategy.
        if (args.length > 0) {
            strategy = args[0].toLowerCase(Locale.ROOT);
        }

        // Search for a plan.
        Action[][] plan;
        try {
            plan = Main.search(state, strategy);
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

            for (Action[] jointAction : plan) {
                System.out.print(jointAction[0].name + "@" + jointAction[0].name);
                for (int action = 1; action < jointAction.length; ++action) {
                    System.out.print("|");
                    System.out.print(jointAction[action].name);
                }
                System.out.println();
                // We must read the server's response to not fill up the stdin buffer and block the server.
                serverMessages.readLine();
            }
        }


    }


}


















