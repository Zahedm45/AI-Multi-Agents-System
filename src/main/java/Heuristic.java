import java.util.*;
import java.util.BitSet;
import java.util.Set;
import java.util.HashSet;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;


public abstract class Heuristic implements Comparator<State> {
    private static final int W_BOX_GOAL = 2;
    //private static final int W_BOX_GOAL = 100;

    public Heuristic(State initState) {

    }


    public static int h(final State s) {

        int h = 0;
        IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
        BitSet usedAgents = new BitSet(State.agents.length);
        Int2ObjectMap<Int2IntMap> distances = Main.distances;

        for (Goal goal : State.boxGoals) {

            final int goalIdx = goal.flattenedIdx;  // flattened cell index
            Int2IntMap distFromGoal = distances.get(goalIdx);  // outer row once

            int bestCost = Integer.MAX_VALUE;
            int bestBoxArrIdx = -1;   // index into State.boxes / State.boxPos
            int bestAgentArrIdx = -1;   // index into State.agents / State.agentPos

            /* ----- iterate over *every* box with the right letter -------------- */
            for (int b = 0; b < State.boxes.length; b++) {
                Box box = State.boxes[b];
                if (box.name != goal.name) continue;
                if (assignedBoxes.contains(b)) continue;  // box already tied to another goal

                int boxIdx = s.boxPos[b];                       // where the box is now
                int boxGoal = distFromGoal.get(boxIdx);
                if (boxGoal == 0) {                             // already on goal
                    bestCost = 0;
                    bestBoxArrIdx = b;
                    break;                                      // cannot improve
                }
                if (boxGoal == Integer.MAX_VALUE) continue;     // unreachable

                /* ----- find the closest agent of matching colour --------------- */
                int nearestAgentIdx = -1;
                int nearestAgentDist = Integer.MAX_VALUE;

                for (int a = 0; a < State.agents.length; a++) {
                    Agent agent = State.agents[a];
                    if (agent.color != box.color) continue;

                    int agentIdx = s.agentPos[a];
                    int d = distances.get(agentIdx).get(boxIdx);
                    if (d < nearestAgentDist) {
                        nearestAgentDist = d;
                        nearestAgentIdx = a;
                    }
                }
                if (nearestAgentIdx < 0) continue;  // no agent of that colour

                int cost = W_BOX_GOAL * boxGoal + nearestAgentDist;

                if (cost < bestCost) {
                    bestCost = cost;
                    bestBoxArrIdx = b;
                    bestAgentArrIdx = nearestAgentIdx;
                }
            }

            if (bestBoxArrIdx < 0) {
                throw new IllegalStateException("No suitable box found for goal " + goal);
            }

            /* commit best assignment for this goal */
            assignedBoxes.add(bestBoxArrIdx);
            if (bestAgentArrIdx >= 0) usedAgents.set(bestAgentArrIdx);
            h += bestCost;
        }



        for (Goal goal : State.agentGoals) {
            for (int i = 0; i < s.agentPos.length; i++) {
                Agent agent = State.agents[i];
                if (agent.numChar == goal.name) {
                    int flatIdx = s.agentPos[i];
                    int goalCell = goal.flattenedIdx;
                    h += distances.get(flatIdx).get(goalCell);
                    usedAgents.set(flatIdx);
                    break;
                }
            }
            //Assert.fail("No agent found for goal: " + goal);
        }


        h += (State.agents.length - usedAgents.cardinality());

        return h;
    }






/*    public int h(final State s) {
        return 0;
    }*/

    /*public int h(final State s) {
        int h = 0;
        Set<Box> assignedBoxes = new HashSet<>(Main.numOfBoxes, 1.0f);

        BitSet usedAgents = new BitSet(s.agentPos.length);
        Int2ObjectMap<Int2IntMap> distances = Main.distances;

        Goal[] boxGoals = State.boxGoals;
        for (int i = 0; i < boxGoals.length; i++) {
            Goal goal = boxGoals[i];
            Int2IntMap gRow = distances.get(Util.flattenedIdx(goal.row, goal.col));
            int bestCost = Integer.MAX_VALUE;
            Box bestBox = null;
            int bestAgentIndex = -1;
            int[] boxPos = s.boxPos;

            for (int j = 0; j < boxPos.length; j++) {
                Box box = State.boxes[j];
                if (assignedBoxes.contains(box)) continue;

                int boxGoal = gRow.get(box.coords().hashCode());
            }




            Box[] boxes = s.getBoxes(goal.name());
            for (Box box : boxes) {
                // skip if this box is already taken by another goal in this estimate
                if (assignedBoxes.contains(box)) continue;

                final int boxGoal = gRow.get(box.coords().hashCode());
                if (boxGoal == 0) {   // already on goal → best possible
                    bestCost = 0;
                    bestBox = box;
                    break; // cannot be beaten
                }

                ArrayList<Agent> candidates = s.agents(box.color());
                if (candidates.isEmpty()) {
                    // This means there is a box with no agent.
                    continue;
                }

                int agentIndex = Dist2.minDistIdx(candidates, box.coords(), distances);
                int agentBox = distances
                        .get(candidates.get(agentIndex).coords().hashCode())
                        .get(box.coords().hashCode());

                final int cost = W_BOX_GOAL * boxGoal + agentBox;
                if (cost < bestCost) {
                    bestCost = cost;
                    bestBox = box;
                    bestAgentIndex = agentIndex;
                }
            }

            if (bestBox == null) {
                throw new IllegalStateException("No suitable box found for goal " + goal);
            }
            assignedBoxes.add(bestBox);

            h += bestCost;
            if (bestAgentIndex >= 0) usedAgents.set(bestAgentIndex);


        }

        Goal[] agentGoals = State.agentGoals();
        for (int i = 0; i < agentGoals.length; i++) {
            Goal goal = agentGoals[i];
            final int idx = Util.charToInt(goal.name());
            final Agent a = s.agent(idx);
            h += distances.get(a.coords().hashCode()).get(goal.coords().hashCode());
            usedAgents.set(idx);
        }


        h += (s.agents().length - usedAgents.cardinality());
        return h;
    }*/


/*    public int h3(State s) {

        Cell[][] cellToReplaces = s.cellToReplaces();
        int agentLen = s.agents().length;
        HashSet<Box> set = new HashSet<>(Main.numOfBoxes, 1.0f);
        HashSet<Agent> agentsToMoveBox = new HashSet<>(agentLen, 1.0f);
        if (Main.DEBUG) {
            TestHelper2.checkDataSync(s);
        }


        int h = 0;
        Collection<Goal> goals = State.goalsByCoords().values();


        for (Goal goal: goals) {
            Coordinate goalCoords = goal.coords();
            //Cell goalCell = cellToReplaces[goalCoords.row()][goalCoords.col()];

            int dist = 0;
            if (goal.type() == GoalType.box) {
                ArrayList<Box> boxes = s.getBoxes(goal.name());
                if (boxes == null) {
                    Assert.fail("It implies there is a goal cell without the corresponding object(agent/box) in the level.");
                }
                dist = Main.numberOfCells;
                Box box = null;

                for (Box currBox : boxes) {

                    // If goal object already on the goal cell?
                    if (goal.coords() == currBox.coords()) {
                        box = currBox;
                        dist = 0;
                        break;
                    }

                    if (set.contains(currBox)) continue;
                    int boxToGoalDist = Main.distances2.get(goal.coords().hashCode()).get(currBox.coords().hashCode());
                    //int boxToGoalDist = Main.distances.get(goal.coords()).get(currBox.coords());
                    ArrayList<Agent> agents = s.agents(currBox.color());
                    Agent[] agentWrapper = new Agent[1];
                    int agentToBoxDist = Dist2.minDistAmongAgents(agents, currBox.coords(), agentWrapper);
                    int totalDist = boxToGoalDist + agentToBoxDist;

                    if (totalDist < dist) {
                        dist = totalDist;
                        box = currBox;
                        agentsToMoveBox.add(agentWrapper[0]);

                    }
                }
                if (box == null) {
                    Assert.fail("It should never be null");
                }
                set.add(box);
                h += dist;
                continue;
            }



            if (goal.type() == GoalType.agent) {
                int agentNum = Util.charToInt(goal.name());
                Agent agent = s.agent(agentNum);
                dist = Main.distances2.get(agent.coords()).get(goal.coords());
                h = h + dist;
                agentsToMoveBox.add(agent);
            }

        }


        return h;
    }



    public int h2(State s) {
        Cell[][] cellToReplaces = s.cellToReplaces();
        int agentLen = s.agents().length;
        HashSet<Box> assignedBoxes = new HashSet<>(Main.numOfBoxes, 1.0f);
        HashSet<Coordinate> agentsUsed = new HashSet<>(agentLen, 1.0f);

        if (Main.DEBUG) {
            TestHelper2.checkDataSync(s);
        }

        int h = 0;
        int wBoxToGoal = 2; // Weight box-to-goal more than agent-to-box

        Collection<Goal> goals = State.goalsByCoords().values();

        for (Goal goal : goals) {
            Coordinate goalCoords = goal.coords();

            if (goal.type() == GoalType.box) {
                ArrayList<Box> boxes = s.getBoxes(goal.name());
                if (boxes == null) {
                    Assert.fail("Missing box for goal: " + goal.name());
                }

                int bestDist = Main.numberOfCells;
                Box bestBox = null;
                Agent bestAgent = null;

                for (Box box : boxes) {
                    if (goal.coords().equals(box.coords())) {
                        bestBox = box;
                        bestDist = 0;
                        break;
                    }

                    if (assignedBoxes.contains(box)) continue;

                    int boxToGoalDist = Main.distances2.get(goal.coords().hashCode()).get(box.coords().hashCode());

                    ArrayList<Agent> candidates = s.agents(box.color());
                    Agent[] closestAgent = new Agent[1];
                    int agentToBoxDist = Dist.minDistAmongAgents(candidates, box.coords(), closestAgent);

                    int totalDist = wBoxToGoal * boxToGoalDist + agentToBoxDist;

                    if (totalDist < bestDist) {
                        bestDist = totalDist;
                        bestBox = box;
                        bestAgent = closestAgent[0];
                    }
                }

                if (bestBox == null) {
                    Assert.fail("No suitable box found for goal: " + goal.name());
                }

                assignedBoxes.add(bestBox);
                if (bestAgent != null) {
                    agentsUsed.add(bestAgent.coords());
                }

                h += bestDist;
            }
            else if (goal.type() == GoalType.agent) {
                int agentNum = Util.charToInt(goal.name());
                Agent agent = s.agent(agentNum);
                int dist = Main.distances.get(agent.coords()).get(goal.coords());
                agentsUsed.add(agent.coords());
                h += dist;
            }
        }

        // Optional: Penalty for idle agents not used
        Agent[] allAgents = s.agents();
        for (Agent agent : allAgents) {
            if (!agentsUsed.contains(agent.coords())) {
                h += 1; // Small penalty
            }
        }

        return h;
    }*/


    public abstract int f(State s);

    @Override
    public int compare(State s1, State s2) {
        return this.f(s1) - this.f(s2);
    }


}

class HeuristicAStar extends Heuristic {

    public HeuristicAStar(State state) {
        super(state);
    }

    @Override
    public int f(State s) {
        return s.g() + this.h(s);
    }

    @Override
    public String toString() {
        return "A* evaluation";
    }
}


class HeuristicWeightedAStar extends Heuristic {
    private int w;

    public HeuristicWeightedAStar(State state, int w) {
        super(state);
        this.w = w;
    }

    @Override
    public int f(State s) {
        return s.g() + this.w * this.h(s);
    }

    @Override
    public String toString() {
        return String.format("WA*(%d) evaluation", this.w);
    }
}


class HeuristicGreedy extends Heuristic {


    public HeuristicGreedy(State state) {
        super(state);
    }

    @Override
    public int f(State s) {
        return this.h(s);
    }

    @Override
    public String toString() {
        return "greedy evaluation";
    }
}
