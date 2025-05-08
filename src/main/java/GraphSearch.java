import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.HashSet;

public class GraphSearch {
    static int totalExpended = 0;
    static int totalFrontier = 0;


 /*   public static SearchResult searchForLS(State state, Frontier frontier, int explorationLimit) {
        int iterations = 0;
        frontier.add(state);
        IntOpenHashSet exploredStates = new IntOpenHashSet(50000);
        State bestStateSoFar = state;

        while (true) {

            if (++iterations % 10000 == 0) {
                printSearchStatus(exploredStates, frontier);
            }

            if (frontier.isEmpty()) {
                printSearchStatus(exploredStates, frontier);
                return new SearchResult(false, bestStateSoFar, bestStateSoFar.extractPlan());
            }

            State currState = frontier.pop();
            if (currState.isGoalState()) {
                printSearchStatus(exploredStates, frontier);
                totalExpended += exploredStates.size();
                totalFrontier += frontier.size();
                return new SearchResult(true, currState, currState.extractPlan());

            } else if (iterations > explorationLimit) {
                return new SearchResult(false, bestStateSoFar, bestStateSoFar.extractPlan());
            }

            if (currState.betterThan(bestStateSoFar, frontier.heuristic())) {
                bestStateSoFar = currState;
            }

            exploredStates.add(currState.hashCode());

            ArrayList<State> states = currState.getExpandedStates();
            for (State expandedState : states) {
                if (!exploredStates.contains(expandedState.hashCode())) {
                    if (!frontier.contains(expandedState)) {
                        frontier.add(expandedState);
*//*                        if (expandedState.betterThan(bestStateSoFar, frontier.heuristic())) {
                            bestStateSoFar = expandedState;
                        }*//*
                    }
                }
            }

        }
    }*/

    public static State searchForLS2(State state, Frontier frontier, int explorationLimit) {
        int iterations = 0;
        frontier.add(state);
        IntOpenHashSet exploredStates = new IntOpenHashSet(50000);


        while (true) {

            if (++iterations % 10000 == 0) {
                printSearchStatus(exploredStates, frontier);
            }

            if (frontier.isEmpty()) {
                printSearchStatus(exploredStates, frontier);
                return null;
            }

            State currState = frontier.pop();
            if (currState.isGoalState()) {
                printSearchStatus(exploredStates, frontier);
                totalExpended += exploredStates.size();
                totalFrontier += frontier.size();
                return currState;

            } else if (iterations > explorationLimit) {
                return null;
            }


            exploredStates.add(currState.hashCode());
            ArrayList<State> states = currState.getExpandedStates();
            for (State expandedState : states) {
                if (!exploredStates.contains(expandedState.hashCode())) {
                    if (!frontier.contains(expandedState)) {
                        frontier.add(expandedState);
                    }
                }
            }
        }
    }


    public static Action[][] search(State state, Frontier frontier) {

        int iterations = 0;
        frontier.add(state);
        //HashSet<State> exploredStates = new HashSet<>();
        IntOpenHashSet exploredStates = new IntOpenHashSet(50000);

        while (true) {

            //Print a status message every 10000 iteration
            if (++iterations % 10000 == 0) {
                printSearchStatus(exploredStates, frontier);
            }

            if (frontier.isEmpty()) {
                printSearchStatus(exploredStates, frontier);
                return null;
            }

            State currState = frontier.pop();
            if (currState.isGoalState()) {
                printSearchStatus(exploredStates, frontier);
                totalExpended += exploredStates.size();
                totalFrontier += frontier.size();
                return currState.extractPlan();

            } /*else if () {

            }*/


            exploredStates.add(currState.hashCode());

            ArrayList<State> states = currState.getExpandedStates();
            for (State expandedState : states) {
                if (!exploredStates.contains(expandedState.hashCode())) {
                    if (!frontier.contains(expandedState)) {
                        frontier.add(expandedState);
                    }
                }
            }

        }
    }



    static void printSearchStatus(HashSet<State> expanded, Frontier frontier) {
        String statusTemplate = "#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        System.err.format(statusTemplate, expanded.size(), frontier.size(), expanded.size() + frontier.size(),
                elapsedTime, Memory.stringRep());
    }

    static void printSearchStatus(IntOpenHashSet expanded, Frontier frontier) {
        String statusTemplate = "#Expanded: %,8d, #Frontier: %,8d, #Generated: %,8d, Time: %3.3f s\n%s\n";
        double elapsedTime = (System.nanoTime() - Main.startTime) / 1_000_000_000d;
        System.err.format(statusTemplate, expanded.size(), frontier.size(), expanded.size() + frontier.size(),
                elapsedTime, Memory.stringRep());
    }
}


class SearchResult {
    final boolean isGoalState;
    final State state;
    final Action[][] plan;

    public SearchResult(boolean isGoalState, State state, Action[][] plan) {
        this.isGoalState = isGoalState;
        this.state = state;
        this.plan = plan;
    }
}