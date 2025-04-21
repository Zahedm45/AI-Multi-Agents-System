import java.util.HashSet;

public class GraphSearch {

    public static ApplicableAction[][] search(State initialState, Frontier frontier) {

        int iterations = 0;
        frontier.add(initialState);
        HashSet<State> expanded = new HashSet<>();

        while (true) {

            //Print a status message every 10000 iteration
            if (++iterations % 10000 == 0) {
                printSearchStatus(expanded, frontier);
            }

            if (frontier.isEmpty()) {
                return null;
            }

            State currState = frontier.pop();
            if (currState.isGoalState()) {
                printSearchStatus(expanded, frontier);
                return currState.extractPlan();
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
