package src;
import src.utils.Utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;


public class Main {


    public static void parseLevel(BufferedReader serverMessages)
            throws IOException  {

        serverMessages.readLine(); // #domain
        serverMessages.readLine(); // hospital

        // Read Level name
        serverMessages.readLine(); // #levelname
        serverMessages.readLine(); // <name>

        // Read colors
        serverMessages.readLine(); // #colors

        ArrayList<Agent> agents = new ArrayList<>();
        ArrayList<Box> boxes = new ArrayList<>();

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
        System.out.println("Here");

        //return new State();
    }


    public static void main(String[] args) throws IOException {

        System.err.println("SearchClient initializing. I am sending this using the error output stream.");

        // Send client name to server.
        System.out.println("SearchClient");

        // We can also print comments to stdout by prefixing with a #.
        System.out.println("#This is a comment.");

        // Parse the level.
        BufferedReader serverMessages = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.US_ASCII));
        Main.parseLevel(serverMessages);
        System.out.println("#This is a comment.");
    }
}


















