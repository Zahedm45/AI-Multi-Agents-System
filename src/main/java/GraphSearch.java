import java.util.ArrayList;
import java.util.HashSet;

public class GraphSearch {

    public static ApplicableAction[][] search(State initialState, Frontier frontier) {

        int iterations = 0;
        frontier.add(initialState);
        HashSet<State> exploredStates = new HashSet<>();

        while (true) {

            //Print a status message every 10000 iteration
            if (++iterations % 10000 == 0) {
                printSearchStatus(exploredStates, frontier);
            }

            if (frontier.isEmpty()) {
                return null;
            }

            State currState = frontier.pop();
            if (currState.isGoalState()) {
                printSearchStatus(exploredStates, frontier);
                currState.printState("Graph search");
                return currState.extractPlan();
            }
            exploredStates.add(currState);

            ArrayList<State> states = currState.getExpandedStates();
            for (State expandedState : states) {
                if (!exploredStates.contains(expandedState)) {
                    if (!frontier.contains(expandedState)) {
                        frontier.add(expandedState);
                    }
                }
            }

        }
    }

    private static long startTime = System.nanoTime();

    private static void printSearchStatus(HashSet<State> expanded, Frontier frontier) {
        String statusTemplate = "#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - startTime) / 1_000_000_000d;
        System.err.format(statusTemplate, expanded.size(), frontier.size(), expanded.size() + frontier.size(),
                elapsedTime, Memory.stringRep());
    }
}
