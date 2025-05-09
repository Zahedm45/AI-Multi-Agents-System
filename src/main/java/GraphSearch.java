import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import java.util.*;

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
        //IntOpenHashSet exploredStates = new IntOpenHashSet(50000);
        ObjectOpenHashSet<State> exploredStates = new ObjectOpenHashSet<>(50000);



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


    public static Action[][] search(State state, Frontier frontier) {



/*        return new Action[][] {
                {Action.PullN},
                {Action.PushSE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},

                {Action.MoveW},
                {Action.MoveW},
                {Action.MoveW},
                {Action.MoveW},
                {Action.MoveW},
                {Action.MoveW},

                {Action.PullEN},
                {Action.PullNE},
                {Action.PushSE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},
                {Action.PushE},


        };*/


        int iterations = 0;
        frontier.add(state);
        //HashSet<State> exploredStates = new HashSet<>();
        ObjectOpenHashSet<State> exploredStates = new ObjectOpenHashSet<>(50000);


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



    static void printSearchStatus(ObjectOpenHashSet<State> expanded, Frontier frontier) {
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


    static boolean isAgentBoxBlocked(State state, Cell[] cells, Box[] boxes) {

        Goal[] goals = State.goals;
        Int2ObjectOpenHashMap<Cell> oldCells = new Int2ObjectOpenHashMap<>(goals.length);

        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            Cell cell = cells[goal.flatIdx];
            if (!cell.isGoal()) continue;

            if (goal.name == cell.goal().name) {
                oldCells.put(goal.flatIdx, cell);
                cells[goal.flatIdx] = new Cell(true, null);
            }
        }


        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;

        IntOpenHashSet agentBoxPosSet = state.getAgentBoxPosSet();
        boolean isBlocking = false;

        int[] agentPos = state.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];

            if (CleanLevel.isBlockingPath2(flatIdx, cells, agentBoxPosSet)) {
                isBlocking = true;
                break;
            }
        }



        for (Int2ObjectMap.Entry<Cell> entry : oldCells.int2ObjectEntrySet()) {
            int flatIdx = entry.getIntKey();
            Cell cell = entry.getValue();
            cells[flatIdx] = cell;
        }



        return isBlocking;
    }


    static boolean isBlocked(int flatIdx, Cell[] cells) {
        int numRows = Main.numRows;
        int numCols = Main.numCols;
        // collect walkable neighbours (4‑way)
        int[] nbr = new int[4];
        int n = 0;
        final int[][] DIR = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int[] rc = Util.unflattenedIdx(flatIdx);
        for (int[] d : DIR) {
            int r = rc[0] + d[0], c = rc[1] + d[1];
            if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
            int idx = Util.flattenedIdx(r, c);
            if (!cells[idx].isWall()) nbr[n++] = idx;
        }
        if (n < 2) return false;        // 0 or 1 neighbour -> can’t split

        // flood‑fill from first neighbour without crossing flatIdx
        boolean[] seen = new boolean[cells.length];
        Deque<Integer> q = new ArrayDeque<>();
        q.add(nbr[0]);
        seen[nbr[0]] = true;

        // Only the connected floor‑region that can be reached from the first neighbour nbr[0] without stepping on the candidate square is explored
        while (!q.isEmpty()) {
            int cur = q.poll();
            int[] rcCur = Util.unflattenedIdx(cur);
            for (int[] d : DIR) {
                int r = rcCur[0] + d[0], c = rcCur[1] + d[1];
                if (r < 0 || r >= numRows || c < 0 || c >= numCols) continue;
                int nxt = Util.flattenedIdx(r, c);
                if (nxt == flatIdx || cells[nxt].isWall() || seen[nxt]) continue;
                seen[nxt] = true;
                q.add(nxt);
            }
        }

        // if any other neighbour was not reached, we split the component
        for (int i = 1; i < n; i++)
            if (!seen[nbr[i]]) return true;

        return false;
    }
}

