package src;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.IOException;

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

    }


    public static void main(String[] args) {
        System.out.print("Hello world");
    }
}
