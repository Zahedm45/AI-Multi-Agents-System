/*
import java.util.ArrayList;
import java.util.HashSet;

public class GraphSearch {
    static int totalExpended = 0;
    static int totalFrontier = 0;

    public static ApplicableAction[][] search(StateToReplace initialStateToReplace, Frontier frontier) {

        int iterations = 0;
        frontier.add(initialStateToReplace);
        HashSet<StateToReplace> exploredStateToReplaces = new HashSet<>();

        while (true) {

            //Print a status message every 10000 iteration
            if (++iterations % 10000 == 0) {
                printSearchStatus(exploredStateToReplaces, frontier);
            }

            if (frontier.isEmpty()) {
                return null;
            }

            StateToReplace currStateToReplace = frontier.pop();
            if (currStateToReplace.isGoalState()) {
                printSearchStatus(exploredStateToReplaces, frontier);
                totalExpended += exploredStateToReplaces.size();
                totalFrontier += frontier.size();
                return currStateToReplace.extractPlan();
            }
            exploredStateToReplaces.add(currStateToReplace);

            ArrayList<StateToReplace> stateToReplaces = currStateToReplace.getExpandedStates();
            for (StateToReplace expandedStateToReplace : stateToReplaces) {
                if (!exploredStateToReplaces.contains(expandedStateToReplace)) {
                    if (!frontier.contains(expandedStateToReplace)) {
                        frontier.add(expandedStateToReplace);
                    }
                }
            }

        }
    }


    static void printSearchStatus(HashSet<StateToReplace> expanded, Frontier frontier) {
        String statusTemplate = "#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        System.err.format(statusTemplate, expanded.size(), frontier.size(), expanded.size() + frontier.size(),
                elapsedTime, Memory.stringRep());
    }
}
*/
