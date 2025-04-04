public class Assert {
    public static boolean ENABLED = true;

    public static void equal(Object actual, Object expected, String message) {
        if (ENABLED && actual != expected) {
            throw new RuntimeException(
                    "\nEqual failed: Expected: " + expected + ", but got " + actual + ".\nMessage: " + message
                    );
        }
    }

    public static void equal(Object actual, Object expected) {
        Assert.equal(actual, expected, "");
    }
}
