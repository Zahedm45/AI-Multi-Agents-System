import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Assert {
    public static boolean ENABLED = Main.DEBUG;

    public static void equals(Object actual, Object expected, String message) {
        if (ENABLED && !Objects.equals(actual, expected)) {
            throw new RuntimeException(
                    "\nEqual failed: Expected: " + expected + ", but got " + actual + ".\nMessage: " + message
            );
        }
    }

    public static void equals(Object actual, Object expected) {
        Assert.equals(actual, expected, "");
    }

    public static void equals(boolean condition) {
        if (ENABLED && !condition) {
            throw new RuntimeException("Assertion failed.");
        }
    }

    public static void fail(String message) {
        throw new RuntimeException("\n" + message);
    }

    public static void warn(String msg) {
        String ANSI_RED = "\u001B[31m";
        String ANSI_RESET = "\u001B[0m";

        System.err.format(ANSI_RED + msg + "\n" + ANSI_RESET);
    }

    public static void succeeded(String msg) {
        String ANSI_RED = "\u001B[32m";
        String ANSI_RESET = "\u001B[0m";
        System.err.format(ANSI_RED + msg + "\n" + ANSI_RESET);
    }
}


class Print {
    private static PrintWriter logWriter;
    private static final String ANSI_REGEX = "\u001B\\[[0-9;]*[mGKHF]";


    static {
        try {
            new java.io.File("logs").mkdirs();
            //logWriter = new PrintWriter(new FileWriter("logs/client_err3.log", false), true);
            logWriter = new PrintWriter(new FileWriter("logs/" + Main.levelName + ".log", false), true);


            String timeStr = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            logWriter.println("\n === Level: " + Main.levelName + " === Time: " + timeStr + "  === ");

            logWriter.println();
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
            logWriter = null;
        }
    }

    static void log(String msg) {
        //System.err.println(msg);

        if (logWriter != null) {
            String cleaned = msg.replaceAll(ANSI_REGEX, "");
            logWriter.println(cleaned);
            logWriter.flush(); // Always flush to avoid buffering issues
        }
    }


    public static void print(String msg) {
        log(msg);
        System.err.format(msg + "\n");
    }

    public static void printConsole(Object object) {
        System.err.format(object.toString() + "\n");
    }

    public static void warn(String msg) {
        String ANSI_RED = "\u001B[31m";
        String ANSI_RESET = "\u001B[0m";
        String str = ANSI_RED + msg + ANSI_RESET;
        log(str);
        System.err.format(str + "\n");
    }

    public static void succeeded(String msg) {
        String ANSI_GREEN = "\u001B[32m";
        String ANSI_RESET = "\u001B[0m";
        String str = ANSI_GREEN + msg + ANSI_RESET;
        log(str);
        System.err.format(str + "\n");
    }

    static void printSearchStatus(int expandedSize, int frontierSize) {
        String statusTemplate = "\n#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        String status = String.format(statusTemplate, expandedSize, frontierSize, expandedSize + frontierSize,
                elapsedTime, Memory.stringRep());
        log(status);
    }

    public static void logState(State state, Cell[] cells, Agent[] agents, Box[] boxes, String msg) {
        if (!Main.DEBUG) return;
        String[] walls = levelWalls(cells);
        String[] agentsBoxes = levelAgentsBoxes(state, cells, agents, boxes);
        String[] goals = levelGoals(cells);
        Print.logLevel(walls, agentsBoxes, goals, msg);

    }


    public static void logLevel(String[] leveWalls, String[] levelAB, String[] levelGoals, String msg) {
        if (logWriter == null) Assert.fail("Initialize logWriter");
        int rows = Math.max(leveWalls.length, levelGoals.length);

        //System.err.printf("%-20s    %-20s%n", titleLeft, titleRight);

        logWriter.println("\n" + msg);
        int numCols = Main.numCols;
        int colWidth = numCols + 2;
        String format = "%-" + colWidth + "s    %-" + colWidth + "s    %-" + colWidth + "s%n";
        logWriter.printf(format, "Walls", "Agents & Boxes", "Goals");


        for (int i = 0; i < rows; i++) {
            String l = i < leveWalls.length ? leveWalls[i] : "";
            String m = i < levelAB.length ? levelAB[i] : "";
            String r = i < levelGoals.length ? levelGoals[i] : "";
            //logWriter.printf("%-15s    %-15s    %-15s%n", l, m, r);
            logWriter.printf(format, l, m, r);


/*            if (logWriter != null) {
                String cleanL = l.replaceAll(ANSI_REGEX, "");
                String cleanM = m.replaceAll(ANSI_REGEX, "");
                String cleanR = r.replaceAll(ANSI_REGEX, "");
                logWriter.printf("%-15s    %-15s    %-15s%n", cleanL, cleanM, cleanR);
                logWriter.printf("%-15s    %-15s    %-15s%n", l, m, r);
            }*/
        }
    }



    public static String[] levelWalls(Cell[] cells) {
        List<String> lines = new ArrayList<>();
        //StringBuilder header = new StringBuilder("  ");
        StringBuilder header = new StringBuilder("  ");
        for (int col = 0; col < Main.numCols; col++) {
            header.append(col % 10);
        }
        lines.add(header.toString());

        for (int row = 0; row < Main.numRows; row++) {
            StringBuilder line = new StringBuilder();
            line.append(row % 10).append(" ");
            for (int col = 0; col < Main.numCols; col++) {
                int idx = row * Main.numCols + col;
                line.append(cells[idx].isWall() ? "+" : " ");
            }
            lines.add(line.toString());
        }

        return lines.toArray(new String[0]);
    }

    public static String[] levelAgentsBoxes(State state, Cell[] cells, Agent[] agents, Box[] boxes) {

        Int2ObjectOpenHashMap<Agent> agentsByPos = state.agentsByPosIdx(state, agents);
        Int2ObjectOpenHashMap<Box> boxesByPos = state.boxesPosByIdx(state, boxes);


        List<String> lines = new ArrayList<>();
        StringBuilder header = new StringBuilder("  ");
        for (int col = 0; col < Main.numCols; col++) {
            header.append(col % 10);
        }
        lines.add(header.toString());

        for (int row = 0; row < Main.numRows; row++) {
            StringBuilder line = new StringBuilder();
            line.append(row % 10).append(" ");

            for (int col = 0; col < Main.numCols; col++) {
                int idx = row * Main.numCols + col;
                Cell cell = cells[idx];
                Agent agent = agentsByPos.get(idx);
                Box box = boxesByPos.get(idx);
                if (agent != null && box != null) Assert.fail("Why are there two objects(agent & box)?");

                if (agent != null) line.append(agent.numChar);
                else if (box != null) line.append(box.name);
                else if (cell.isWall()) line.append("+");
                else line.append(" ");

            }
            lines.add(line.toString());
        }

        return lines.toArray(new String[0]);
    }


    public static String[] levelGoals(Cell[] cells) {
        List<String> lines = new ArrayList<>();
        StringBuilder header = new StringBuilder("  ");
        for (int col = 0; col < Main.numCols; col++) {
            header.append(col % 10);
        }
        lines.add(header.toString());

        for (int row = 0; row < Main.numRows; row++) {
            StringBuilder line = new StringBuilder();
            line.append(row % 10).append(" ");

            for (int col = 0; col < Main.numCols; col++) {
                int idx = row * Main.numCols + col;
                Cell cell = cells[idx];
                if (cell.isGoal()) line.append(cell.goal().name);
                else if (cell.isWall()) line.append("+");
                else line.append(" ");
            }
            lines.add(line.toString());
        }

        return lines.toArray(new String[0]);
    }



}



class NotImplementedException extends UnsupportedOperationException {

}




