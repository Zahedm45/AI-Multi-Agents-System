import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class Util {
    public static boolean haveSamePrefix(String s1, String s2, int n) {
        if (s1.length() < n || s2.length() < n) {
            return false;
        }
        return s1.substring(0, n).equals(s2.substring(0, n));
    }


    // This is for deep copy
    public static State StateDeepCopy(State s) {
        Cell[][] oldCells = s.getCells();
        Cell[][] newCells = new Cell[s.getCells().length][];

        for (int i = 0; i < oldCells.length; i++) {
            newCells[i] = new Cell[oldCells[i].length];
            for (int j = 0; j < oldCells[i].length; j++) {
                newCells[i][j] = new Cell(oldCells[i][j]);
            }
        }

        Agent[] oldAgents = s.getAgents();
        Agent[] newAgents = new Agent[oldAgents.length];
        for (int i = 0; i < oldAgents.length; i++) {
            newAgents[i] = new Agent(oldAgents[i]);
        }


        HashMap<Color, ArrayList<Box>> oldBoxesByColor = s.getAllBoxesByColor();
        HashMap<Color, ArrayList<Box>> newBoxesByColor = new HashMap<>(oldBoxesByColor.size(), 1.0f);
        oldBoxesByColor.forEach((key, boxes) -> {
            ArrayList<Box> newBoxes = new ArrayList<>(boxes.size());
            for (Box box : boxes) {
                newBoxes.add(new Box(box));
            }
            newBoxesByColor.put(key, newBoxes);
        });

        ApplicableAction[] jointAction = null;
        if (s.jointAction != null) {
            jointAction = Arrays.copyOf(s.jointAction, s.jointAction.length);

        }

        return new State(newCells, newAgents, newBoxesByColor, s.parent, s.g(), jointAction, -1);

    }

    public static ArrayList<String[]> readCSV(String filePath) {
        ArrayList<String[]> rows = new ArrayList<>();
        String line;
        String delimiter = ",";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            while ((line = br.readLine()) != null) {
                String[] values = line.split(delimiter);
                rows.add(values);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return rows;
    }


    public static ArrayList<Action[]> readJointActionsFromCSV(String filePath) {
        ArrayList<Action[]> jointActions = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean isFirstLine = true;

            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false; // skip header
                    continue;
                }

                String[] parts = line.split(",");
                Action[] actions = new Action[parts.length];

                for (int i = 0; i < parts.length; i++) {
                    String actionEnumName = parts[i].trim();
                    actions[i] = Action.valueOf(actionEnumName);
                }

                jointActions.add(actions);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return jointActions;
    }

    public static String filePath() {
        String filePath = "";
        try {
            ProcessBuilder builder = new ProcessBuilder("pwd");
            builder.redirectErrorStream(true);
            Process process = builder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream())
            );
            String currentDir = reader.readLine(); // gets output from `pwd`
            reader.close();

            if (currentDir != null && new File(currentDir).getName().equals("java")) {
                filePath = "../resources/Conflict_Free_Joint_Actions_388_.csv";
            } else {
                filePath = "src/main/resources/Conflict_Free_Joint_Actions_388_.csv";
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return filePath;
    }

}
