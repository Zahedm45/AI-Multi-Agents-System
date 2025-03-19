package src;
import src.utils.Utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;



public class Main {

    public static State parseLevel(BufferedReader serverMessages)
            throws IOException  {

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
        int numRows = 0;
        int numCols = 0;
        ArrayList<String> levelLines = new ArrayList<>(Utils.MAX_NUM_ROWS);
        line = serverMessages.readLine();
        // Reads number of columns ans rows
        while (!line.startsWith("#")) {
            levelLines.add(line);
            numCols = Math.max(numCols, line.length());
            ++numRows;
            line = serverMessages.readLine();
        }

        Cell[][] cells = new Cell[numRows][numCols];
        HashMap<Character, Agent> agents = new HashMap<>(Utils.MAX_NUM_AGENTS);
        HashMap<String, Box> boxes = new HashMap<>(Utils.MAX_NUM_BOXES);
        HashMap<String, ArrayList<Box>> boxesByColor = new HashMap<>(Utils.MAX_NUM_COLOR);




        for (int row = 0; row < numRows; ++row) {
            line = levelLines.get(row);
            for (int col = 0; col < line.length(); ++col) {

                char c = line.charAt(col);
                Position newPos = new Position(row, col);
                Cell newCell = new Cell();
                if ('0' <= c && c <= '9') {
                    // Agent on cell
                    Agent newAgent = new Agent(newPos, c, agentColors[c - '0']);
                    agents.put(c, newAgent);

                } else if ('A' <= c && c <= 'Z') {
                    // Box on cell
                    Box newBox = new Box(newPos, c, boxColors[c - 'A'], newPos.toString2());
                    boxes.put(newBox.getId(), newBox);

                } else if (c == '+') {
                    // Wall on cell
                    newCell.setWall(true);

                }

                cells[row][col] = newCell;
            }

        }
        State state = new State(cells, agents, boxes);


















/*
        ArrayList<Agent> agents = new ArrayList<>(10);
        ArrayList<Box> boxes = new ArrayList<>(26);

        String line = serverMessages.readLine();
        while (!line.startsWith("#")) {
            String[] split = line.split(":");
            Color color = Color.fromString(split[0].strip());
            String[] entities = split[1].split(",");
            for (String entity : entities) {
                char c = entity.strip().charAt(0);
                if ('0' <= c && c <= '9') {
                    agents.add(new Agent(c, color));
                } else if ('A' <= c && c <= 'Z') {
                    boxes.add(new Box(c, color));
                }
            }
            line = serverMessages.readLine();
        }
*/

/*        for (Box box: boxes) {
            for (Box box2: boxes) {
                if (box.getName() == box2.getName()) {
                    System.err.println("\n\n\n");
                    System.err.println("Multiple boxes found: " + box.getName());
                }
            }
        }*/



        return state;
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
        Main.parseLevel(serverMessages);
        System.out.println("#This is a comment.");
    }
}


















