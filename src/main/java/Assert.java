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
    //private static final String ANSI_REGEX = "\u001B\\[[;\\d]*m";
    private static final String ANSI_REGEX = "\u001B\\[[0-9;]*[mGKHF]";


    static {
        try {
            new java.io.File("logs").mkdirs();
            logWriter = new PrintWriter(new FileWriter("logs/client_err.log", false), true);

            /*logWriter.println("=== Log Start: " + java.time.LocalDateTime.now() + " ===");*/
            String timeStr = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            logWriter.println("=== Log Start: " + timeStr + " ===");

            logWriter.println();
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
            logWriter = null;
        }
    }

    private static void log(String msg) {
        System.err.println(msg);

        if (logWriter != null) {
            String cleaned = msg.replaceAll(ANSI_REGEX, "");
            logWriter.println(cleaned);
            logWriter.flush(); // Always flush to avoid buffering issues
        }
    }


    public static void print(String msg) {
        log(msg);
    }

    public static void warn(String msg) {
        String ANSI_RED = "\u001B[31m";
        String ANSI_RESET = "\u001B[0m";
        log(ANSI_RED + msg + ANSI_RESET);
    }

    public static void succeeded(String msg) {
        String ANSI_GREEN = "\u001B[32m";
        String ANSI_RESET = "\u001B[0m";
        log(ANSI_GREEN + msg + ANSI_RESET);
    }

    static void printSearchStatus(int expandedSize, int frontierSize) {
        String statusTemplate = "\n#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        String status = String.format(statusTemplate, expandedSize, frontierSize, expandedSize + frontierSize,
                elapsedTime, Memory.stringRep());
        log(status);
    }

    public static void logState(State state, String msg) {
        String[] before = levelWalls(State.cells);
        String[] after = levelGoals(State.cells);
        Print.logLevel(before, after, "Walls", "Goals", msg);

    }


    public static String[] levelWalls(Cell[] cells) {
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
                line.append(cells[idx].isWall() ? "+" : " ");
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
                if (cells[idx].isGoal()) {
                    line.append(cells[idx].goal().name);
                } else if (cells[idx].isWall()){
                    line.append("+");
                } else line.append(" ");
            }
            lines.add(line.toString());
        }

        return lines.toArray(new String[0]);
    }


    public static void logLevel(String[] left, String[] right, String titleLeft, String titleRight, String msg) {
        int rows = Math.max(left.length, right.length);

        //System.err.printf("%-20s    %-20s%n", titleLeft, titleRight);

        logWriter.println("\n" + msg );
        if (logWriter != null) {
            logWriter.printf("%-15s    %-15s%n", titleLeft, titleRight);
        }

        for (int i = 0; i < rows; i++) {
            String l = i < left.length ? left[i] : "";
            String r = i < right.length ? right[i] : "";

            // Print to log file, strip ANSI (if needed)
            if (logWriter != null) {
                String cleanL = l.replaceAll(ANSI_REGEX, "");
                String cleanR = r.replaceAll(ANSI_REGEX, "");
                logWriter.printf("%-15s    %-15s%n", cleanL, cleanR);
            }
        }
    }

}








/*class Print {
    public static void print(String msg) {
        System.err.format(msg + "\n");
    }

    public static void warn(String msg) {
        String ANSI_RED = "\u001B[31m";
        String ANSI_RESET = "\u001B[0m";

        System.err.format(ANSI_RED + msg + "\n" + ANSI_RESET);
    }

    static void printSearchStatus(int expandedSize, int frontierSize) {
        String statusTemplate = "\n#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        System.err.format(statusTemplate, expandedSize, frontierSize, expandedSize + frontierSize,
                elapsedTime, Memory.stringRep());
    }


}*/

class NotImplementedException extends UnsupportedOperationException {

}




