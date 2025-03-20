import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

public class Main {

    public static State parseLevel(BufferedReader serverMessages) throws IOException  {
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
        ArrayList<String> levelLines = new ArrayList<>(Util.MAX_NUM_ROWS);
        line = serverMessages.readLine();
        // Reads number of columns ans rows
        while (!line.startsWith("#")) {
            levelLines.add(line);
            numCols = Math.max(numCols, line.length());
            ++numRows;
            line = serverMessages.readLine();
        }


        /* ------------------------ Initialize an object of State ----------------------------- */

        Cell[][] cellsToAdd = new Cell[numRows][numCols];
        for (int i = 0; i < cellsToAdd.length; i++) {
            for (int j = 0; j < cellsToAdd[i].length; j++) {
                cellsToAdd[i][j] = new Cell();
            }
        }

        State state = new State(cellsToAdd);
        for (int row = 0; row < numRows; ++row) {
            line = levelLines.get(row);
            for (int col = 0; col < line.length(); ++col) {

                char c = line.charAt(col);
                Position newPos = new Position(row, col);
                //Cell newCell = new Cell();
                if ('0' <= c && c <= '9') {
                    // Agent on cell
                    state.addAgent(new Agent(newPos, c, agentColors[c - '0']));

                } else if ('A' <= c && c <= 'Z') {
                    // Box on cell
                    state.addBox(new Box(newPos, c, boxColors[c - 'A'], Position.toStr(newPos)));

                } else if (c == '+') {
                    // Wall on cell
                    state.addWall(row, col);

                }
            }
        }


        /* ------------------------ Reads th goal objects ----------------------------- */
        line = serverMessages.readLine();
        int row = 0;
        while (!line.startsWith("#")) {
            for (int col = 0; col < line.length(); ++col) {
                char c = line.charAt(col);
                if (('0' <= c && c <= '9')) {
                    AgentGoal agentGoal = new AgentGoal(new Position(row, col), c);
                    state.addAgentGoal(agentGoal);
                } else if('A' <= c && c <= 'Z') {
                    // TODO
                    BoxGoal boxGoal = new BoxGoal(new Position(row, col), c);
                    state.addBoxGoal(boxGoal);
                }
            }

            ++row;
            line = serverMessages.readLine();
        }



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
        State init_state = Main.parseLevel(serverMessages);
        init_state.printState();
/*
        Test test = new Test();
        test.initStateTest(init_state);*/
    }
}


















