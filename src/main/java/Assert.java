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
}

class NotImplementedException extends UnsupportedOperationException {

}




