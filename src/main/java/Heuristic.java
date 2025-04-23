import java.util.*;
import java.util.BitSet;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import it.unimi.dsi.fastutil.ints.Int2IntMap;


public abstract class Heuristic implements Comparator<State> {
    private static final int W_BOX_GOAL = 2;

    public Heuristic(State initialState) {

    }


    public static int h(final State s) {
        int h = 0;

        /* --- bookkeeping structures ------------------------------------------------ */
        final Set<Box> assignedBoxes = new HashSet<>(Main.numOfBoxes, 1.0f);
        final BitSet usedAgents = new BitSet(s.getAgents().length);

        /* --- shortcut to the pre‑computed primitive distance table ----------------- */
        // Distances are stored as Map<Coordinate, Int2IntMap> where the inner map
        // comes from fastutil; this avoids boxing of keys + values.
        final Map<Coordinate, Int2IntMap> D = Main.distances;

        /* =========================== BOX GOALS ===================================== */
        for (Goal goal : s.getGoalsOfType(GoalType.box)) {
            final Coordinate g = goal.coords();
            final Int2IntMap gRow = D.get(g);           // cache outer row once

            int bestCost = Integer.MAX_VALUE;
            Box bestBox = null;
            int bestAgentIdx = -1;

            for (Box box : s.getBoxes(goal.name())) {
                // skip if this box is already taken by another goal in this estimate
                if (!assignedBoxes.add(box)) continue;

                final int boxGoal = gRow.get(box.coords().id());
                if (boxGoal == 0) {                    // already on goal → best possible
                    bestCost = 0;
                    bestBox = box;
                    break; // cannot be beaten
                }

                /* Find nearest agent of the same colour */
                final Agent[] candidates = s.getAgents(box.color());
                final int agentIdx = Dist.minDistIdx(candidates, box.coords(), D);
                final int agentBox = D.get(candidates[agentIdx].coords()).get(box.coords());

                final int cost = W_BOX_GOAL * boxGoal + agentBox;
                if (cost < bestCost) {
                    bestCost = cost;
                    bestBox = box;
                    bestAgentIdx = agentIdx;
                }
            }

            if (bestBox == null) {
                throw new IllegalStateException("No suitable box found for goal " + goal);
            }

            h += bestCost;
            if (bestAgentIdx >= 0) usedAgents.set(bestAgentIdx);
        }

        /* =========================== AGENT GOALS =================================== */
        for (Goal goal : s.getGoalsOfType(GoalType.agent)) {
            final int idx = Util.charToInt(goal.name());
            final Agent a = s.getAgent(idx);
            h += D.get(a.coords()).get(goal.coords());
            usedAgents.set(idx);
        }

        /* =========================== IDLE‑AGENT PENALTY ============================ */
        h += (s.getAgents().length - usedAgents.cardinality());

        return h;
    }





    public int h2(State s) {
        /* Each of these boxes is considered to moved to it's goal cell.
        This is useful if there are multiple boxes for one goal cell. */

        Cell[][] cells = s.getCells();
        int agentLen = s.getAgents().length;
        HashSet<Box> set = new HashSet<>(Main.numOfBoxes, 1.0f);
        HashSet<Agent> agentsToMoveBox = new HashSet<>(agentLen, 1.0f);
        if (Main.DEBUG) {
            TestHelper2.checkDataSync(s);
        }


        int h = 0;
        Collection<Goal> goals = State.getGoalsByCoords().values();


        for (Goal goal: goals) {
            Coordinate goalCoords = goal.coords();
            //Cell goalCell = cells[goalCoords.row()][goalCoords.col()];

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
                    int boxToGoalDist = Main.distances.get(goal.coords()).get(currBox.coords());
                    ArrayList<Agent> agents = s.getAgents(currBox.color());
                    Agent[] agentWrapper = new Agent[1];
                    int agentToBoxDist = Dist.minDistAmongAgents(agents, currBox.coords(), agentWrapper);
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


/*            if (goalCell.isObjOnGoal(goal)) {
                h = h - 1;
                continue;
            };*/


            if (goal.type() == GoalType.agent) {
                int agentNum = Util.charToInt(goal.name());
                Agent agent = s.getAgent(agentNum);
                dist = Main.distances.get(agent.coords()).get(goal.coords());
                h = h + dist;
                agentsToMoveBox.add(agent);
            }

        }


/*        Agent[] agents = s.getAgents();
        for (int i = 0; i < agentLen ; i++) {
            Agent agent = agents[i];
            if (!agentsToMoveBox.contains(agent)){
                if (s.jointAction[i].action.type == ActionType.NoOp) {
                    h = h - 1;
                }
            }
        }*/

        return h;
    }


    public int h3(State s) {
        Cell[][] cells = s.getCells();
        int agentLen = s.getAgents().length;
        HashSet<Box> assignedBoxes = new HashSet<>(Main.numOfBoxes, 1.0f);
        HashSet<Coordinate> agentsUsed = new HashSet<>(agentLen, 1.0f);

        if (Main.DEBUG) {
            TestHelper2.checkDataSync(s);
        }

        int h = 0;
        int wBoxToGoal = 2; // Weight box-to-goal more than agent-to-box

        Collection<Goal> goals = State.getGoalsByCoords().values();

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

                    int boxToGoalDist = Main.distances.get(goal.coords()).get(box.coords());

                    ArrayList<Agent> candidates = s.getAgents(box.color());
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
                Agent agent = s.getAgent(agentNum);
                int dist = Main.distances.get(agent.coords()).get(goal.coords());
                agentsUsed.add(agent.coords());
                h += dist;
            }
        }

        // Optional: Penalty for idle agents not used
        Agent[] allAgents = s.getAgents();
        for (Agent agent : allAgents) {
            if (!agentsUsed.contains(agent.coords())) {
                h += 1; // Small penalty
            }
        }

        return h;
    }


    private void calcHeuristicValForBox() {

    }

    public abstract int f(State s);

    @Override
    public int compare(State s1, State s2) {
        return this.f(s1) - this.f(s2);
    }




}

class HeuristicAStar extends Heuristic {

    public HeuristicAStar(State initialState) {
        super(initialState);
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

    public HeuristicWeightedAStar(State initialState, int w) {
        super(initialState);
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



class HeuristicGreedy
        extends Heuristic {
    public HeuristicGreedy(State initialState) {
        super(initialState);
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
