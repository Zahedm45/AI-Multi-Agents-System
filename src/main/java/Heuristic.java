import java.util.*;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;


public abstract class Heuristic implements Comparator<State> {
    // private static final int W_BOX_GOAL = 2;
    //private static final int W_BOX_GOAL = 100;

    public Heuristic(State initState) {

    }

    public static int h_improved(final State s) {
        int h = 0;
        Int2ObjectMap<Int2IntMap> distances = Main.distances;
        
        // Track assigned boxes and used agents
        IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
        BitSet usedAgents = new BitSet(State.agents.length);
        
        // PHASE 1: BOX-GOAL ASSIGNMENTS (using a bipartite matching approach)
        
        // First pass: Assign boxes to goals that are already on target
        // This is an optimization to quickly handle already-satisfied goals
        for (Goal goal : State.boxGoals) {
            int goalIdx = goal.flattenedIdx;
            
            for (int b = 0; b < State.boxes.length; b++) {
                Box box = State.boxes[b];
                if (box.name != goal.name) continue;
                if (assignedBoxes.contains(b)) continue;
                
                int boxIdx = s.boxPos[b];
                if (boxIdx == goalIdx) {
                    // Box already on target goal - assign it immediately
                    assignedBoxes.add(b);
                    h += 0; // No cost for this assignment
                    break;
                }
            }
        }
        
        // Second pass: For remaining unassigned goals, find best box-agent pairs
        for (Goal goal : State.boxGoals) {
            final int goalIdx = goal.flattenedIdx;
            Int2IntMap distFromGoal = distances.get(goalIdx);
            
            // Skip if we've already assigned a box to this goal in the first pass
            boolean goalAlreadyAssigned = false;
            for (int b = 0; b < State.boxes.length; b++) {
                if (assignedBoxes.contains(b)) {
                    Box box = State.boxes[b];
                    if (box.name == goal.name && s.boxPos[b] == goalIdx) {
                        goalAlreadyAssigned = true;
                        break;
                    }
                }
            }
            if (goalAlreadyAssigned) continue;
            
            int bestCost = Integer.MAX_VALUE;
            int bestBoxArrIdx = -1;
            int bestAgentArrIdx = -1;
            
            for (int b = 0; b < State.boxes.length; b++) {
                Box box = State.boxes[b];
                if (box.name != goal.name) continue;
                if (assignedBoxes.contains(b)) continue;
                
                int boxIdx = s.boxPos[b];
                int boxGoal = distFromGoal.get(boxIdx);
                if (boxGoal == Integer.MAX_VALUE) continue; // Box can't reach goal
                
                // Find closest agent of matching color
                int nearestAgentIdx = -1;
                int nearestAgentDist = Integer.MAX_VALUE;
                
                for (int a = 0; a < State.agents.length; a++) {
                    Agent agent = State.agents[a];
                    if (agent.color != box.color) continue;
                    
                    int agentIdx = s.agentPos[a];
                    int agentDist = distances.get(agentIdx).get(boxIdx);
                    
                    if (agentDist < nearestAgentDist) {
                        nearestAgentDist = agentDist;
                        nearestAgentIdx = a;
                    }
                }
                
                if (nearestAgentIdx < 0) continue; // No available agent
                
                // Cost formula: prioritize box-goal distance more, add conflict avoidance term
                int conflictFactor = isLikelyConflict(s, boxIdx, goalIdx) ? 3 : 1;
                int cost = (3 * boxGoal) + // Higher weight on box-goal distance
                          nearestAgentDist + // Agent-box distance
                          (conflictFactor * estimateBottleneck(s, boxIdx, goalIdx, distances));
                
                if (cost < bestCost) {
                    bestCost = cost;
                    bestBoxArrIdx = b;
                    bestAgentArrIdx = nearestAgentIdx;
                }
            }
            
            if (bestBoxArrIdx < 0) {
                // No suitable box found - unusual but handle it gracefully
                h += Main.numberOfCells * 2; // High penalty
                continue;
            }
            
            // Commit this assignment
            assignedBoxes.add(bestBoxArrIdx);
            if (bestAgentArrIdx >= 0) usedAgents.set(bestAgentArrIdx);
            h += bestCost;
        }
        
        // PHASE 2: AGENT-GOAL ASSIGNMENTS
        for (Goal goal : State.agentGoals) {
            boolean found = false;
            for (int i = 0; i < s.agentPos.length; i++) {
                Agent agent = State.agents[i];
                if (agent.numChar == goal.name) {
                    int flatIdx = s.agentPos[i];
                    int goalCell = goal.flattenedIdx;
                    int dist = distances.get(flatIdx).get(goalCell);
                    
                    // Add conflict awareness for agent goals too
                    int conflictPenalty = isLikelyConflict(s, flatIdx, goalCell) ? 2 : 0;
                    
                    h += dist + conflictPenalty;
                    usedAgents.set(i);
                    found = true;
                    break;
                }
            }
            
            if (!found) {
                h += Main.numberOfCells; // High penalty for missing agent
            }
        }
        
        // PHASE 3: ADJUST FOR UNUSED AGENTS AND OVERALL COMPLEXITY
        
        // Small penalty for unused agents - they could potentially help
        int unusedAgents = State.agents.length - usedAgents.cardinality();
        h += unusedAgents / 2; // Reduced penalty compared to original
        
        // Factor in total number of agents/boxes as a complexity measure
        if (State.agents.length >= 5 && State.boxes.length >= 5) {
            // For complex scenarios, slightly relax the heuristic to avoid overestimation
            h = (int)(h * 0.9);
        }
        
        return h;
    }
    
    /**
     * Helper method to estimate if a path between two positions is likely to have conflicts
     */
    private static boolean isLikelyConflict(State s, int srcIdx, int dstIdx) {
        // Simple estimation: check if there are agents or boxes in the vicinity
        if (srcIdx == dstIdx) return false;
        
        int[] srcPos = Util.unflattenedIdx(srcIdx);
        int[] dstPos = Util.unflattenedIdx(dstIdx);
        
        int manhattanDist = Math.abs(srcPos[0] - dstPos[0]) + Math.abs(srcPos[1] - dstPos[1]);
        
        // Count entities near the path
        int entitiesOnPath = 0;
        for (int a = 0; a < s.agentPos.length; a++) {
            int agentIdx = s.agentPos[a];
            int[] agentPos = Util.unflattenedIdx(agentIdx);
            
            // Check if agent is nearby the path
            if (isNearPath(srcPos, dstPos, agentPos)) {
                entitiesOnPath++;
            }
        }
        
        for (int b = 0; b < s.boxPos.length; b++) {
            int boxIdx = s.boxPos[b];
            int[] boxPos = Util.unflattenedIdx(boxIdx);
            
            // Check if box is nearby the path
            if (isNearPath(srcPos, dstPos, boxPos)) {
                entitiesOnPath++;
            }
        }
        
        // If density of entities on path is high, likely conflict
        return entitiesOnPath > (manhattanDist / 2);
    }
    
    private static boolean isNearPath(int[] srcPos, int[] dstPos, int[] checkPos) {
        // Check if position is near the approximate path between src and dst
        // Using a simple bounding box + small margin
        int minRow = Math.min(srcPos[0], dstPos[0]) - 1;
        int maxRow = Math.max(srcPos[0], dstPos[0]) + 1;
        int minCol = Math.min(srcPos[1], dstPos[1]) - 1;
        int maxCol = Math.max(srcPos[1], dstPos[1]) + 1;
        
        return checkPos[0] >= minRow && checkPos[0] <= maxRow && 
               checkPos[1] >= minCol && checkPos[1] <= maxCol;
    }
    
    /**
     * Estimate if there are bottlenecks between source and destination
     * Returns a penalty value if bottlenecks exist
     */
    private static int estimateBottleneck(State s, int srcIdx, int dstIdx, Int2ObjectMap<Int2IntMap> distances) {
        // If the path is longer than the direct Manhattan distance, it suggests barriers/bottlenecks
        int[] srcPos = Util.unflattenedIdx(srcIdx);
        int[] dstPos = Util.unflattenedIdx(dstIdx);
        
        int manhattanDist = Math.abs(srcPos[0] - dstPos[0]) + Math.abs(srcPos[1] - dstPos[1]);
        int actualDist = distances.get(srcIdx).get(dstIdx);
        
        if (actualDist > manhattanDist + 2) {
            // Significant deviation suggests bottlenecks
            return 2;
        }
        return 0;
    }


    // private static final int W_BOX_GOAL = 2;
    //private static final int W_BOX_GOAL = 100;


    // public int h(State s) {
    //     int[] reuse = new int[State.agents.length];
    //     int h = 0;
    //     IntOpenHashSet assignedBoxes = new IntOpenHashSet(State.boxes.length);
    //     BitSet usedAgents = new BitSet(State.agents.length);
    //     Int2ObjectMap<Int2IntMap> distances = Main.distances;

    //     for (Goal goal : State.boxGoals) {
    //         if (goal.isLocked) continue;

    //         final int goalIdx = goal.flatIdx;  // flattened cell index
    //         Int2IntMap distFromGoal = distances.get(goalIdx);  // outer row once
    //         if (distFromGoal == null) Assert.fail("Isn't a wall or unreachable?");
    //         //distFromGoal.defaultReturnValue(Integer.MAX_VALUE);

    //         int bestCost = Integer.MAX_VALUE;
    //         int bestBoxArrIdx = -1;   // index into State.boxes / State.boxPos
    //         int bestAgentArrIdx = -1;   // index into State.agents / State.agentPos

    //         /* ----- iterate over *every* box with the right letter -------------- */
    //         for (int b = 0; b < State.boxes.length; b++) {
    //             Box box = State.boxes[b];
    //             if (box.isLocked) continue;
    //             if (box.name != goal.name) continue;
    //             if (assignedBoxes.contains(b)) continue;  // box already tied to another goal

    //             int boxIdx = s.boxPos[b];                       // where the box is now
    //             int boxGoal = distFromGoal.get(boxIdx);
    //             if (boxGoal == 0) {                             // already on goal
    //                 bestCost = 0;
    //                 bestBoxArrIdx = b;
    //                 break;                                      // cannot improve
    //             }
    //             if (boxGoal == Integer.MAX_VALUE) continue;     // unreachable

    //             /* ----- find the closest agent of matching colour --------------- */
    //             int nearestAgentIdx = -1;
    //             int nearestAgentDist = Integer.MAX_VALUE;

    //             for (int a = 0; a < State.agents.length; a++) {
    //                 Agent agent = State.agents[a];
    //                 if (agent.isLocked) continue;
    //                 if ((agent.color != box.color)) continue;

    //                 int agentIdx = s.agentPos[a];
    //                 Int2IntMap row = distances.get(agentIdx);
    //                 if (row == null) continue;
    //                 int d = row.get(boxIdx);
    //                 if (d == Integer.MAX_VALUE) continue;
    //                 // TODO for reusing agent for multiple boxes, we should add the distance from the previous box
    //                 d = d + reuse[a];

    //                 if (d < nearestAgentDist) {
    //                     nearestAgentDist = d;
    //                     nearestAgentIdx = a;
    //                 }
    //             }

    //             if (nearestAgentIdx < 0) continue;  // no agent of that colour
    //             reuse[nearestAgentIdx]++;

    //             int cost = W_BOX_GOAL * boxGoal + nearestAgentDist;

    //             if (cost < bestCost) {
    //                 bestCost = cost;
    //                 bestBoxArrIdx = b;
    //                 bestAgentArrIdx = nearestAgentIdx;
    //             }
    //         }

    //         if (bestBoxArrIdx < 0) {
    //             throw new IllegalStateException("No suitable box found for goal " + goal);
    //         }

    //         /* commit best assignment for this goal */
    //         assignedBoxes.add(bestBoxArrIdx);
    //         if (bestAgentArrIdx >= 0) usedAgents.set(bestAgentArrIdx);
    //         h += bestCost;
    //     }



    //     for (Goal goal : State.agentGoals) {
    //         if (goal.isLocked) continue;
    //         for (int i = 0; i < s.agentPos.length; i++) {
    //             Agent agent = State.agents[i];
    //             if (agent.isLocked) continue;
    //             if (agent.numChar == goal.name) {
    //                 int flatIdx = s.agentPos[i];
    //                 int goalCell = goal.flatIdx;
    //                 h += distances.get(flatIdx).get(goalCell);
    //                 usedAgents.set(i);
    //                 break;
    //             }
    //         }
    //         //Assert.fail("No agent found for goal: " + goal);
    //     }


    //     h += (State.agents.length - usedAgents.cardinality());

    //     return h;
    // }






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
        return s.g() + this.h_improved(s);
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
        return s.g() + this.w * this.h_improved(s);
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
        return this.h_improved(s);
    }

    @Override
    public String toString() {
        return "greedy evaluation";
    }
}
