import java.io.*;
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;


public class Util {
    public static boolean haveSamePrefix(String s1, String s2, int n) {
        if (s1.length() < n || s2.length() < n) {
            return false;
        }
        return s1.substring(0, n).equals(s2.substring(0, n));
    }

    public static int flattenedIdx(int row, int col) {
        return row * Main.numCols + col;
    }

    public static int[] unflattenedIdx(int index) {
        int row = index / Main.numCols;
        int col = index % Main.numCols;
        return new int[]{row, col};
    }


    public int coordsHash(int row, int col) {
        return Main.numberOfCells * row + col;
    }

    public static char intToChar(int num) {
        if (num < 0 || num > 9) throw new IllegalArgumentException("int must be between 0 and 9, but got " + num);
        return (char) (num + '0');
    }

    public static int charToInt(char c) {
        if (c < '0' || c > '9') throw new IllegalArgumentException("char must be a digit between '0' and '9', but got " + c);
        return c - '0';
    }


    public static Cell[] makeDuplicateCell(Cell[] oldCells) {
        Cell[] newCells = new Cell[oldCells.length];
        for (int i = 0; i < newCells.length; i++) {
            newCells[i] = new Cell(oldCells[i].wall(), oldCells[i].goal());
        }
        return newCells;
    }


/*
    static StateToReplace stateDeepCopy(StateToReplace parent) {
        CellToReplace[][] parentCellToReplaces = parent.cellToReplaces();
        CellToReplace[][] newCellToReplaces = new CellToReplace[parentCellToReplaces.length][];

        for (int i = 0; i < parentCellToReplaces.length; i++) {
            CellToReplace[] parentRow = parentCellToReplaces[i];
            CellToReplace[] newRow = new CellToReplace[parentRow.length];
            newCellToReplaces[i] = newRow;

            for (int j = 0; j < parentRow.length; j++) {
                CellToReplace parentCellToReplace = parentRow[j];
                CellToReplace cellToReplace = new CellToReplace(parentCellToReplace.coords());
                if (parentCellToReplace.isWall()) {
                    cellToReplace.setWall();

                } else if (parentCellToReplace.isGoalCell()) {
                    cellToReplace.setGoal(parentCellToReplace.goalType());
                }
                newRow[j] = cellToReplace;
            }
        }


        Agent[] parentAgents = parent.agents();
        Agent[] newAgents = new Agent[parentAgents.length];
        for (int i = 0; i < parentAgents.length; i++) {
            Agent agent = new Agent(parentAgents[i]);
            newAgents[i] = agent;
            newCellToReplaces[agent.row()][agent.col()].setAgent(agent);
        }


        Box[] parentBoxes = parent.boxes();
        Box[] newBoxes = new Box[parentBoxes.length];
        for (int i = 0; i < parentBoxes.length; i++) {
            Box box = new Box(parentBoxes[i]);
            newBoxes[i] = box;
            newCellToReplaces[box.row()][box.col()].setBox(box);
        }

        ApplicableAction[] jointAction = null;
        if (parent.jointAction != null) {
            jointAction = Arrays.copyOf(parent.jointAction, parent.jointAction.length);

        }

        return new StateToReplace(newCellToReplaces, newAgents, newBoxes, parent.parent, parent.g(), jointAction, -1);
    }


    // This is for deep copy
*//*    public static State stateDeepCopy2(State s) {

        Cell[][] oldCells = s.cellToReplaces();
        Cell[][] newCells = new Cell[s.cellToReplaces().length][];
        Agent[] newAgents = new Agent[s.agents().length];

        for (int i = 0; i < oldCells.length; i++) {
            newCells[i] = new Cell[oldCells[i].length];
            for (int j = 0; j < oldCells[i].length; j++) {

                newCells[i][j] = new Cell(oldCells[i][j]);
                Cell newCell = newCells[i][j];
                Agent agent = newCell.getAgent();
                if (agent != null) {
                    for (int k = 0; k < s.agents().length; k++) {
                        if (s.agents()[k].number() == agent.number()) {
                            newAgents[k] = agent;
                        }
                    }
                }
            }
        }


        HashMap<Color, ArrayList<Box>> oldBoxesByColor = s.boxes();
        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(oldBoxesByColor.size(), 1.0f);
        oldBoxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box : boxes) {
                Box newBox = newCells[box.row()][box.col()].getBox();
                if (newBox == null) {
                    Assert.fail("Cell does not have box");
                }
                newBoxes.add(newBox);
            }
            newBoxesByColor.put(key, newBoxes);
        });



        ApplicableAction[] jointAction = null;
        if (s.jointAction != null) {
            jointAction = Arrays.copyOf(s.jointAction, s.jointAction.length);

        }


        return new State(newCells, newAgents, newBoxesByColor, s.parent, s.g(), jointAction, -1);

    }*//*

    public static boolean isStatesContainMove(ArrayList<StateToReplace> stateToReplaces, Action[] actions) {
        for (StateToReplace stateToReplace : stateToReplaces) {
            ApplicableAction[] jointActions = stateToReplace.jointAction;
            if (jointActions.length != actions.length) return false;
            int counter = 0;
            for (int i = 0; i < jointActions.length; i++) {
                if (jointActions[i].action == actions[i]) counter++;
            }
            if (counter == jointActions.length) return true;
        }
        return false;
    }


    public static char intToChar(int num) {
        if (num < 0 || num > 9) throw new IllegalArgumentException("int must be between 0 and 9");
        return (char) (num + '0');
    }

    public static int charToInt(char c) {
        if (c < '0' || c > '9') throw new IllegalArgumentException("char must be a digit between '0' and '9', but got " + c);
        return c - '0';
    }


    public static ArrayList<String[]> readCSV(String filePath) {
        ArrayList<String[]> rows = new ArrayList<>();
        String line;
        String delimiter = ",";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            while ((line = br.readLine()) != null) {
                String[] values = line.split(delimiter);
                rows.add(values);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return rows;
    }


    public static ArrayList<Action[]> readJointActionsFromCSV(String filePath) {
        ArrayList<Action[]> jointActions = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false; // skip header
                    continue;
                }

                String[] parts = line.split(",");
                Action[] actions = new Action[parts.length];

                for (int i = 0; i < parts.length; i++) {
                    String actionEnumName = parts[i].trim();
                    actions[i] = Action.valueOf(actionEnumName);
                }

                jointActions.add(actions);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return jointActions;
    }

    public static String filePath() {
        String filePath = "";
        try {
            ProcessBuilder builder = new ProcessBuilder("pwd");
            builder.redirectErrorStream(true);
            Process process = builder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            String currentDir = reader.readLine(); // gets output from `pwd`
            reader.close();

            if (currentDir != null && new File(currentDir).getName().equals("java")) {
                filePath = "../resources/Conflict_Free_Joint_Actions_388_.csv";
            } else {
                filePath = "src/main/resources/Conflict_Free_Joint_Actions_388_.csv";
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return filePath;
    }


    public static void printStateToFile(StateToReplace stateToReplace, String filename) {
        CellToReplace[][] cellToReplaces = stateToReplace.cellToReplaces();
        EnumMap<Color, ArrayList<Box>> boxesByColor = stateToReplace.colorWiseBoxes();

        HashMap<Color, String> map = new HashMap<>();

        Agent[] agents = stateToReplace.agents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            if (map.containsKey(agent.color())) {
                String s = map.get(agent.color());
                s += ", " + agent.number();
                map.put(agent.color(), s);
            }
            else {
                String colorName = agent.color().name().toLowerCase(Locale.ROOT);
                String s = colorName + ": " + agent.number();
                map.put(agent.color(), s);
            }
        }

        boxesByColor.forEach((color, boxes) -> {
            String s = "";
            for (Box box: boxes) {
                s += ", " + box.name();
            }

            if (map.containsKey(color)) {
                String s2 = map.get(color);
                s2 += s;
                map.put(color, s2);
            }
            else {
                map.put(color, s);
            }
        });


        StringBuilder str = new StringBuilder();

        str.append("#domain\n");
        str.append("hospital\n");
        str.append("#levelname\n");
        str.append(filename + "\n");
        str.append("#colors\n");


        for (String s: map.values()) {
            str.append(s + "\n");
        }

        //str.append("\n");
        str.append("#initial\n");
        for (int row = 0; row < cellToReplaces.length; row++) {
            for (int col = 0; col < cellToReplaces[row].length; col++) {
                CellToReplace cellToReplace = cellToReplaces[row][col];
                if (cellToReplace.isFree()) {
                    str.append(" ");
                } else if (cellToReplace.getAgent() != null) {
                    Agent agent = cellToReplace.getAgent();
                    if (!agent.coords().equals(cellToReplace.coords())) {
                        Assert.fail("Cell contains agent, but agent's coords doesn't match.");
                    }
                    str.append(agent.number());
                } else if (cellToReplace.getBox() != null) {
                    Box box = cellToReplace.getBox();
                    if (!box.coords().equals(cellToReplace.coords())) {
                        Assert.fail("Cell contains box, but box's coords doesn't match.");
                    }

                    boolean found = false;
                    for (Box currBox : boxesByColor.get(box.color())) {
                        if (currBox == box) {
                            str.append(box.name());
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        Assert.fail("Box exists in cell but not in boxesByColor.");
                    }
                } else if (cellToReplace.isWall()) {
                    str.append("+");
                } else {
                    if (!cellToReplace.isGoalCell()) {
                        throw new RuntimeException("Cell is not free and doesn't contain any known object.");
                    }
                }
            }
            str.append("\n");
        }
        str.append("#goal\n");

        for (int row = 0; row < cellToReplaces.length; row++) {
            for (int col = 0; col < cellToReplaces[row].length; col++) {
                CellToReplace cellToReplace = cellToReplaces[row][col];
                if (cellToReplace.isWall()){
                    str.append("+");
                    Assert.equals(cellToReplace.getAgent(), null);
                    Assert.equals(cellToReplace.getBox(), null);
                    Assert.equals(cellToReplace.isGoalCell(), false);
                    continue;
                }


                if (cellToReplace.isGoalCell()) {
                    Goal goal = StateToReplace.getGoal(cellToReplace.coords());
                    str.append(goal.name());

                } else {
                    str.append(" ");
                }
            }
            str.append("\n");
        }
        str.append("#end\n");


        StringBuilder str2 = new StringBuilder();
        str2.append("Agents:\n");
        for (Agent agent : stateToReplace.agents()) {
            str2.append(agent.toString());
            str2.append("\n");
        }

        str2.append("\nJoint actions: \n");
        for (ApplicableAction appAction : stateToReplace.jointAction) {
            str2.append(appAction.action.name + ", ");
        }

        String fileName2 = "levels/" + filename + ".text";
        filename = "levels/" + filename + ".lvl";

        try (
                PrintWriter writer1 = new PrintWriter(new FileWriter(filename));
                PrintWriter writer2 = new PrintWriter(new FileWriter(fileName2))
        ) {
            writer1.write(str.toString());   // original level output
            writer2.write(str2.toString());  // agent info output
        } catch (IOException e) {
            e.printStackTrace();
        }



*//*        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.write(str.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }*//*
    }

    public static int combineHash(int g, int coordHash) {
        return (g << 16) + g + coordHash;
    }

    public static int combineHash2(int g, int coordHash) {
        int h = g * 31;
        h = h ^ (coordHash * 17);
        return h;
    }

    static CellToReplace[][] createCells(int rowSize, int colSize, ArrayList<Coordinate> walls) {
        CellToReplace[][] cellToReplaces = new CellToReplace[rowSize][colSize];
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                cellToReplaces[row][col] = new CellToReplace(new Coordinate(row, col));
            }
        }

        // Add top and bottom borders
        for (int col = 0; col < colSize; col++) {
            walls.add(cellToReplaces[0][col].coords());
            walls.add(cellToReplaces[rowSize - 1][ col].coords());
        }

        // Add left and right borders (excluding corners already added)
        for (int row = 1; row < rowSize - 1; row++) {
            walls.add(cellToReplaces[row][0].coords());
            walls.add(cellToReplaces[row][colSize - 1].coords());
        }

        return cellToReplaces;
    }

    static StateToReplace createDummyState(int row, int col) {
        ArrayList<Coordinate> walls = new ArrayList<>();
        CellToReplace[][] cellToReplaces = Util.createCells(row, col, walls);
        return new StateToReplace(cellToReplaces, new TreeSet<Agent>(), new ArrayList<Box>(), walls);
    }*/


}

