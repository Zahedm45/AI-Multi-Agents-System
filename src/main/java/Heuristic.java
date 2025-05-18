import java.util.*;
import java.util.BitSet;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;


public abstract class Heuristic implements Comparator<State> {
    private static final int W_BOX_GOAL = 2;
    private final int agentBlockPenalty = 2;
    private final int goalBlockPenalty = 2;
    Int2ObjectMap<Int2IntMap> distances;
    State initState;

    //private static final int W_BOX_GOAL = 100;
    public Heuristic(State initState) {
        distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
    }

    public int heuristicForLs(State s) {
        int[] reuse = new int[State.agents.length];
        int h = 0;
        IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
        BitSet usedAgents = new BitSet(State.agents.length);
        //Int2ObjectMap<Int2IntMap> distances = Main.distances;

        for (Goal goal : State.boxGoals) {
            final int goalIdx = goal.flatIdx;  // flattened cell index
            Int2IntMap distFromGoal = distances.get(goalIdx);  // outer row once
            if (distFromGoal == null) Assert.fail("Isn't a wall or unreachable?");
            //distFromGoal.defaultReturnValue(Integer.MAX_VALUE);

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
                    if ((agent.color != box.color)) continue;

                    int agentIdx = s.agentPos[a];
                    Int2IntMap row = distances.get(agentIdx);
                    if (row == null) continue;
                    int d = row.get(boxIdx);
                    if (d == Integer.MAX_VALUE) continue;
                    // TODO for reusing agent for multiple boxes, we should add the distance from the previous box
                    d = d + reuse[a];

                    if (d < nearestAgentDist) {
                        nearestAgentDist = d;
                        nearestAgentIdx = a;
                    }
                }

                if (nearestAgentIdx < 0) continue;  // no agent of that colour
                reuse[nearestAgentIdx]++;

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
                    int goalCell = goal.flatIdx;
                    h += distances.get(flatIdx).get(goalCell);
                    usedAgents.set(i);
                    break;
                }
            }
            //Assert.fail("No agent found for goal: " + goal);
        }

        h += (State.agents.length - usedAgents.cardinality());

        return h;
    }


    public int penaltyForGettingBlocked(State state) {
        IntOpenHashSet objPos = state.getAgentBoxPosSet();
        int penalty = 0;
/*        int[] agentPos = state.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            int agentFlatIdx = agentPos[i];
            if (CleanLevel.isBlockingPath2(agentFlatIdx, State.cells, objPos)) penalty += agentBlockPenalty;
        }*/

        Goal[] goals = State.goals;
        for (int i = 0; i < goals.length; i++) {
            int goalFlatIdx = goals[i].flatIdx;
            if (CleanLevel.isBlockingPath2(goalFlatIdx, State.cells, objPos)) penalty += goalBlockPenalty;
        }

        return penalty;
    }



    public int h(State s) {
        int[] reuse = new int[State.agents.length];
        int h = 0;
        IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
        BitSet usedAgents = new BitSet(State.agents.length);

        for (Goal goal : State.boxGoals) {
            final int goalIdx = goal.flatIdx;  // flattened cell index
            Int2IntMap distFromGoal = distances.get(goalIdx);  // outer row once
            if (distFromGoal == null) Assert.fail("Isn't a wall or unreachable?");

            int bestCost = Integer.MAX_VALUE;
            int bestBoxArrIdx = -1;   // index into State.boxes / State.boxPos
            int bestAgentArrIdx = -1;   // index into State.agents / State.agentPos
            boolean foundMatchingBox = false;

            //iterate over every box with the right letter
            for (int b = 0; b < State.boxes.length; b++) {
                Box box = State.boxes[b];
                if (box.name != goal.name) continue;
                foundMatchingBox = true;
                if (assignedBoxes.contains(b)) continue;  // box already tied to another goal

                int boxIdx = s.boxPos[b];                       // where the box is now
                int boxGoal = distFromGoal.get(boxIdx);
                if (boxGoal == 0) {                             // already on goal
                    bestCost = 0;
                    bestBoxArrIdx = b;
                    break;                                      // cannot improve
                }
                
                // Even if unreachable, keep track of the box for this goal
                if (bestBoxArrIdx == -1) bestBoxArrIdx = b;
                
                if (boxGoal == Integer.MAX_VALUE) continue;     // unreachable

                /* ----- find the closest agent of matching colour --------------- */
                int nearestAgentIdx = -1;
                int nearestAgentDist = Integer.MAX_VALUE;

                for (int a = 0; a < State.agents.length; a++) {
                    Agent agent = State.agents[a];
                    if ((agent.color != box.color)) continue;

                    int agentIdx = s.agentPos[a];
                    Int2IntMap row = distances.get(agentIdx);
                    if (row == null) continue;
                    int d = row.get(boxIdx);
                    if (d == Integer.MAX_VALUE) continue;
                    d = d + reuse[a];

                    if (d < nearestAgentDist) {
                        nearestAgentDist = d;
                        nearestAgentIdx = a;
                    }
                }

                if (nearestAgentIdx < 0) continue;  // no agent of that colour
                reuse[nearestAgentIdx]++;

                int cost = W_BOX_GOAL * boxGoal + nearestAgentDist;

                if (cost < bestCost) {
                    bestCost = cost;
                    bestBoxArrIdx = b;
                    bestAgentArrIdx = nearestAgentIdx;
                }
            }

            if (bestBoxArrIdx < 0 && !foundMatchingBox) {
                String msg = "No suitable box found for goal " + goal;
                Print.warn(msg);
                System.exit(1);
            }

            /* commit best assignment for this goal */
            if (bestBoxArrIdx >= 0) {
                assignedBoxes.add(bestBoxArrIdx);
                if (bestAgentArrIdx >= 0) usedAgents.set(bestAgentArrIdx);
                h += bestCost;
            } else {
                h += 1000; // Penalty for unreachable box
            }
        }



        for (Goal goal : State.agentGoals) {
            for (int i = 0; i < s.agentPos.length; i++) {
                Agent agent = State.agents[i];
                if (agent.numChar == goal.name) {
                    int flatIdx = s.agentPos[i];
                    int goalCell = goal.flatIdx;
                    h += distances.get(flatIdx).get(goalCell);
                    usedAgents.set(i);
                    break;
                }
            }
            //Assert.fail("No agent found for goal: " + goal);
        }

        h += (State.agents.length - usedAgents.cardinality());

        return h;
    }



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
        //return s.g() + this.goalCounter(s);
    }




    @Override
    public String toString() {
        return "A* evaluation";
    }
}



class HeuristicAStarForLS extends Heuristic {

    public HeuristicAStarForLS(State state) {
        super(state);
    }

    @Override
    public int f(State s) {
        return s.g() + this.heuristicForLs(s) + penaltyForGettingBlocked(s);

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

class ImprovedHeuristic extends Heuristic {
    private static final int W_BOX_GOAL = 2;
    private static final int W_AGENT_BOX = 1;
    private static final int W_BOX_BOX = 1;
    private static final int W_AGENT_AGENT = 1;
    private static final int W_AGENT_GOAL = 1;
    private static final int W_BOX_GOAL_DISTANCE = 2;

    public ImprovedHeuristic(State state) {
        super(state);
    }

    @Override
    public int f(State s) {
        int h = 0;
        IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
        BitSet usedAgents = new BitSet(State.agents.length);

        // Handle box goals
        for (Goal goal : State.boxGoals) {
            final int goalIdx = goal.flatIdx;
            Int2IntMap distFromGoal = distances.get(goalIdx);
            if (distFromGoal == null) continue;

            int bestCost = Integer.MAX_VALUE;
            int bestBoxArrIdx = -1;
            int bestAgentArrIdx = -1;

            // Find best box and agent for this goal
            for (int b = 0; b < State.boxes.length; b++) {
                Box box = State.boxes[b];
                if (box.name != goal.name || assignedBoxes.contains(b)) continue;

                int boxIdx = s.boxPos[b];
                int boxGoal = distFromGoal.get(boxIdx);
                if (boxGoal == 0) {
                    bestCost = 0;
                    bestBoxArrIdx = b;
                    break;
                }
                if (boxGoal == Integer.MAX_VALUE) continue;

                // Find closest agent of matching color
                int nearestAgentIdx = -1;
                int nearestAgentDist = Integer.MAX_VALUE;

                for (int a = 0; a < State.agents.length; a++) {
                    Agent agent = State.agents[a];
                    if (agent.color != box.color) continue;

                    int agentIdx = s.agentPos[a];
                    Int2IntMap row = distances.get(agentIdx);
                    if (row == null) continue;
                    int d = row.get(boxIdx);
                    if (d == Integer.MAX_VALUE) continue;

                    if (d < nearestAgentDist) {
                        nearestAgentDist = d;
                        nearestAgentIdx = a;
                    }
                }

                if (nearestAgentIdx < 0) continue;

                // Calculate total cost including box-box and agent-agent interactions
                int cost = W_BOX_GOAL_DISTANCE * boxGoal + W_AGENT_BOX * nearestAgentDist;
                
                // Add box-box interaction cost
                for (int b2 = 0; b2 < State.boxes.length; b2++) {
                    if (b2 == b || assignedBoxes.contains(b2)) continue;
                    int box2Idx = s.boxPos[b2];
                    Int2IntMap row = distances.get(boxIdx);
                    if (row != null) {
                        int d = row.get(box2Idx);
                        if (d != Integer.MAX_VALUE) {
                            cost += W_BOX_BOX * d;
                        }
                    }
                }

                // Add agent-agent interaction cost
                for (int a2 = 0; a2 < State.agents.length; a2++) {
                    if (a2 == nearestAgentIdx || usedAgents.get(a2)) continue;
                    int agent2Idx = s.agentPos[a2];
                    Int2IntMap row = distances.get(s.agentPos[nearestAgentIdx]);
                    if (row != null) {
                        int d = row.get(agent2Idx);
                        if (d != Integer.MAX_VALUE) {
                            cost += W_AGENT_AGENT * d;
                        }
                    }
                }

                if (cost < bestCost) {
                    bestCost = cost;
                    bestBoxArrIdx = b;
                    bestAgentArrIdx = nearestAgentIdx;
                }
            }

            if (bestBoxArrIdx >= 0) {
                assignedBoxes.add(bestBoxArrIdx);
                if (bestAgentArrIdx >= 0) usedAgents.set(bestAgentArrIdx);
                h += bestCost;
            }
        }

        // Handle agent goals
        for (Goal goal : State.agentGoals) {
            for (int i = 0; i < s.agentPos.length; i++) {
                Agent agent = State.agents[i];
                if (agent.numChar == goal.name) {
                    int flatIdx = s.agentPos[i];
                    int goalCell = goal.flatIdx;
                    h += W_AGENT_GOAL * distances.get(flatIdx).get(goalCell);
                    usedAgents.set(i);
                    break;
                }
            }
        }

        // Penalty for unused agents
        h += (State.agents.length - usedAgents.cardinality());

        return h;
    }

    @Override
    public String toString() {
        return "ImprovedHeuristic";
    }
}
