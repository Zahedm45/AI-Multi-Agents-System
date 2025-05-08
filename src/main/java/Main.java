import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {

    //public static HashMap<Coordinate, HashMap<Coordinate, Integer>> distances;
    public static Int2ObjectMap<Int2IntMap> distances;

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
        // Ensure strategy doesn't have any hyphens
        if (strategy.startsWith("-")) {
            strategy = strategy.substring(1);
            System.err.println("Removed hyphen from strategy, using: " + strategy);
        }
        
        // Analyze map characteristics to identify constrained environments
        boolean isTightEnvironment = analyzeEnvironment(state);
        
        // Special case for very small problems - always use A* directly regardless of strategy
        if (state.agentPos.length < 5) {
            System.err.println("Small problem detected, using A* directly for " + state.agentPos.length + " agents");
            return GraphSearch.search(state, new FrontierBestFirst(new HeuristicAStar(state)));
        }
        
        // Special case for very complex problems (many agents or tight environments)
        if (state.agentPos.length > 10 || (state.agentPos.length > 8 && isTightEnvironment)) {
            System.err.println("Complex problem detected with " + state.agentPos.length + 
                              " agents in " + (isTightEnvironment ? "constrained" : "open") + 
                              " environment, using specialized approach");
            return solveWithSimplifiedApproach(state);
        }
        
        // If strategy is "hybrid", select algorithm based on problem size and environment
        if ("hybrid".equals(strategy)) {
            System.err.println("Using hybrid approach based on problem characteristics");
            
            if (state.agentPos.length < 7) {
                if (isTightEnvironment) {
                    // For small problems in constrained spaces, use CBS
                    System.err.println("Small problem in constrained space: using CBS");
                    CBS.DEFAULT_TIME_LIMIT = 120000; // 2 minutes
                    return CBS.search(state, new FrontierBestFirst(new HeuristicPrecomputedDistance(state)));
                } else {
                    // For small problems in open spaces, use A*
                    System.err.println("Small problem in open space: using A*");
                    return GraphSearch.search(state, new FrontierBestFirst(new HeuristicPrecomputedDistance(state)));
                }
            } else if (state.agentPos.length < 9) {
                // For medium problems, use CBS
                System.err.println("Medium problem: using CBS");
                CBS.DEFAULT_TIME_LIMIT = 120000; // 2 minutes
                return CBS.search(state, new FrontierBestFirst(new HeuristicPrecomputedDistance(state)));
            } else {
                // For larger problems, use EECBS
                System.err.println("Large problem: using EECBS");
                EECBS eecbs = new EECBS(state, isTightEnvironment ? 2.0 : 1.5); // Higher suboptimality for tight spaces
                eecbs.setTimeLimit(180000); // 3 minutes
                return eecbs.search();
            }
        }
        
        System.err.println("Using specified strategy: " + strategy);
        
        // Standard search strategies
        switch (strategy.toLowerCase()) {
            case "bfs":
                System.err.println("Using BFS search");
                return GraphSearch.search(state, new FrontierBFS());
            case "dfs":
                System.err.println("DFS not implemented, using BFS instead");
                return GraphSearch.search(state, new FrontierBFS());
            case "astar":
                System.err.println("Using A* search");
                return GraphSearch.search(state, new FrontierBestFirst(new HeuristicAStar(state)));
            case "wastar":
                System.err.println("Using Weighted A* search with weight 5");
                // Default weight of 5
                return GraphSearch.search(state, new FrontierBestFirst(new HeuristicWeightedAStar(state, 5)));
            case "greedy":
                System.err.println("Using Greedy search");
                return GraphSearch.search(state, new FrontierBestFirst(new HeuristicGreedy(state)));
            case "cbs":
                System.err.println("Using improved CBS implementation");
                return CBS.search(state, new FrontierBestFirst(new HeuristicAStar(state)));
            case "eecbs":
                System.err.println("Using fixed EECBS implementation");
                EECBS eecbs = new EECBS(state);
                return eecbs.search();
            case "coord":
                System.err.println("Using CoordinatedSearch implementation");
                CoordinatedSearch coordSearch = new CoordinatedSearch(state);
                return coordSearch.search();
            case "adaptive":
                System.err.println("Using EECBS with adaptive suboptimality");
                double suboptimality = 1.1; // Start with 10% suboptimality
                
                // Increase suboptimality for larger problems and tight environments
                if (state.agentPos.length > 5) {
                    suboptimality = 1.2; // 20%
                }
                if (state.agentPos.length > 10 || isTightEnvironment) {
                    suboptimality = 1.5; // 50%
                }
                if (state.agentPos.length > 15) {
                    suboptimality = 2.0; // 100%
                }
                
                EECBS adaptiveEecbs = new EECBS(state, suboptimality);
                return adaptiveEecbs.search();
            case "comm":
                System.err.println("Using CommunicativeSearch implementation");
                CommunicativeSearch communicativeSearch = new CommunicativeSearch(state);
                return communicativeSearch.search();
            default:
                // Default to A* for small problems, CBS for medium, and EECBS for large
                System.err.println("Strategy not recognized: '" + strategy + "'");
                System.err.println("Using automatic algorithm selection based on agent count");
                if (state.agentPos.length <= 4) {
                    System.err.println("Small problem, using A*");
                    return GraphSearch.search(state, new FrontierBestFirst(new HeuristicAStar(state)));
                } else if (state.agentPos.length <= 8) {
                    System.err.println("Medium problem, using CBS");
                    return CBS.search(state, new FrontierBestFirst(new HeuristicAStar(state)));
                } else {
                    System.err.println("Large problem, using EECBS");
                    EECBS defaultEecbs = new EECBS(state, 1.2);
                    return defaultEecbs.search();
                }
        }
    }
    
    /**
     * Simplified approach for solving complex problems with many agents
     * This uses a sequence of algorithms with increasing suboptimality bounds
     * to try to find a solution within memory and time constraints
     */
    private static Action[][] solveWithSimplifiedApproach(State state) {
        // Ensure distances are precomputed for better heuristics
        if (distances == null || distances.isEmpty()) {
            System.err.println("Pre-computing distances for accurate pathfinding...");
            distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        }
        
        try {
            // Attempt with increasing levels of approximation
            
            // 1. First try CommunicativeSearch which is designed for complex scenarios
            System.err.println("Trying CommunicativeSearch for complex scenario");
            CommunicativeSearch commSearch = new CommunicativeSearch(state);
            Action[][] commPlan = commSearch.search();
            
            if (commPlan != null) {
                System.err.println("CommunicativeSearch found a solution");
                return commPlan;
            }
            
            // 2. Try EECBS with high suboptimality (faster but less optimal)
            System.err.println("CommunicativeSearch failed, trying EECBS with high suboptimality");
            EECBS eecbs = new EECBS(state, 2.5); // Allow solutions up to 2.5x optimal cost
            eecbs.setTimeLimit(180000); // 3 minutes
            Action[][] eecbsPlan = eecbs.search();
            
            if (eecbsPlan != null) {
                System.err.println("EECBS found a solution");
                return eecbsPlan;
            }
            
            // 3. As a last resort, try CBS with longer timeout
            System.err.println("EECBS failed, trying CBS with longer timeout");
            CBS.DEFAULT_TIME_LIMIT = 180000; // 3 minutes
            Action[][] cbsPlan = CBS.search(state, 
                new FrontierBestFirst(new HeuristicPrecomputedDistance(state)));
                
            if (cbsPlan != null) {
                System.err.println("CBS found a solution");
                return cbsPlan;
            }
            
            // 4. If all else fails, try A* with precomputed distances
            System.err.println("All approaches failed, using A* as final fallback");
            return GraphSearch.search(state, 
                   new FrontierBestFirst(new HeuristicPrecomputedDistance(state)));
            
        } catch (Exception e) {
            System.err.println("Error in specialized approach: " + e.getMessage());
            e.printStackTrace();
            
            // Final fallback to simple A*
            System.err.println("Error occurred, falling back to simple A*");
            try {
                return GraphSearch.search(state, 
                      new FrontierBestFirst(new HeuristicAStar(state)));
            } catch (Exception e2) {
                System.err.println("Final A* fallback also failed: " + e2.getMessage());
                return null; // Cannot solve
            }
        }
    }

    /**
     * Analyzes the environment to determine if it's constrained/tight
     * This helps in selecting the appropriate algorithm
     * @return true if the environment is constrained (lots of walls, narrow corridors)
     */
    private static boolean analyzeEnvironment(State state) {
        // Calculate the ratio of walls to total cells
        double wallRatio = (double) Main.numOfWalls / Main.numberOfCells;
        
        // Calculate average free space around agents
        int totalFreeNeighbors = 0;
        for (int agentPos : state.agentPos) {
            int[] rc = Util.unflattenedIdx(agentPos);
            int r = rc[0];
            int c = rc[1];
            
            // Check all four directions
            int freeNeighbors = 0;
            if (r > 0 && !state.cells[Util.flattenedIdx(r-1, c)].wall) freeNeighbors++;
            if (r < Main.numRows-1 && !state.cells[Util.flattenedIdx(r+1, c)].wall) freeNeighbors++;
            if (c > 0 && !state.cells[Util.flattenedIdx(r, c-1)].wall) freeNeighbors++;
            if (c < Main.numCols-1 && !state.cells[Util.flattenedIdx(r, c+1)].wall) freeNeighbors++;
            
            totalFreeNeighbors += freeNeighbors;
        }
        double avgFreeNeighbors = (double) totalFreeNeighbors / state.agentPos.length;
        
        // Consider agent density (agents per free cell)
        int freeCells = Main.numberOfCells - Main.numOfWalls;
        double agentDensity = (double) state.agentPos.length / freeCells;
        
        // Determine if environment is tight based on these metrics
        boolean isTight = wallRatio > 0.3 || avgFreeNeighbors < 3.0 || agentDensity > 0.15;
        
        System.err.println("Environment analysis: Wall ratio=" + String.format("%.2f", wallRatio) + 
                          ", Avg free neighbors=" + String.format("%.2f", avgFreeNeighbors) + 
                          ", Agent density=" + String.format("%.2f", agentDensity) + 
                          " -> " + (isTight ? "CONSTRAINED" : "OPEN") + " environment");
        
        return isTight;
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

        distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
        if (isTest) {
            test.run();
            return;
        }

        // Select search strategy.
        if (args.length > 0) {
            strategy = args[0].toLowerCase(Locale.ROOT);
            // Remove any leading hyphen (since run.sh adds a hyphen)
            if (strategy.startsWith("-")) {
                strategy = strategy.substring(1);
            }
            System.err.println("Strategy from command line: " + strategy);
        } else {
            // Default to A* if no strategy specified
            strategy = "astar";
            System.err.println("No strategy specified, defaulting to: " + strategy);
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


















