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

        return new State(newCells, newAgents, newBoxesByColor, s.parent, s.getG(), jointAction, -1);

    }
}
