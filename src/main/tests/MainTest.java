import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    String serverPath = "/Users/zahed/Documents/Msc/2.semester/AI_and_MAS/Assignments/Programming-project/Source-code/ProgrammingProject/server.jar";
    String levelsPath = "/Users/zahed/Documents/Msc/2.semester/AI_and_MAS/Assignments/Programming-project/Source-code/ProgrammingProject/levels/SAD1.lvl";

    @Test
    void testParseLevel() throws Exception {

        ProcessBuilder processBuilder = new ProcessBuilder(
                "java", "-jar", serverPath,
                "-l", levelsPath,
                "-c", "java Main", "-g"
        );

        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        Thread.sleep(200);

        System.err.println("SearchClient initializing. I am sending this using the error output stream.");

        // Send client name to server.
        System.out.println("SearchClient");

        BufferedReader serverMessages = new BufferedReader(
                new InputStreamReader(System.in, StandardCharsets.US_ASCII)
        );

        if (serverMessages.ready()) {
            String line = serverMessages.readLine();
            System.out.println("Received from server: " + line);
        }


        State init_state = Main.parseLevel(serverMessages);
        System.out.println(init_state);
    }

}