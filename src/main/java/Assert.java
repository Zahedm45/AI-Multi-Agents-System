import java.util.Objects;

public class Assert {
    public static boolean ENABLED = true;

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
}


class NotImplementedException extends UnsupportedOperationException {

}




