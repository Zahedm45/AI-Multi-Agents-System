import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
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
    private static final String ANSI_REGEX = "\u001B\\[[;\\d]*m";

    static {
        try {
            new java.io.File("logs").mkdirs();
            logWriter = new PrintWriter(new FileWriter("logs/client_err.log", false), true); // overwrite mode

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

    public static void succeeded(String msg) {
        String ANSI_RED = "\u001B[32m";
        String ANSI_RESET = "\u001B[0m";
        System.err.format(ANSI_RED + msg + "\n" + ANSI_RESET);
    }
}*/

class NotImplementedException extends UnsupportedOperationException {

}




