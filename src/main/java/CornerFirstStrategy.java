import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import java.util.*;
import java.util.stream.Stream;

class Solution {
    State state;
    Action[][] plan;
    
    Solution(State state, Action[][] plan) {
        this.state = new State(state);
        this.plan = plan.clone();
    }
}

class TempState {
    int[] agentPos;
    int[] boxPos;
    Cell[] cells;
    Agent[] agents;
    Box[] boxes;
    Goal[] goals;
    Goal[] boxGoals;
    Goal[] agentGoals;

    TempState(State state) {
        this.agentPos = state.agentPos;
        this.boxPos = state.boxPos;
        this.cells = state.cells.clone();
        this.agents = state.agents.clone();
        this.boxes = state.boxes.clone();
        this.goals = state.goals.clone();
        this.boxGoals = state.boxGoals.clone();
        this.agentGoals = state.agentGoals.clone();
    }
}

public class CornerFirstStrategy {
    private final State initState;
    private final Int2ObjectMap<Int2IntMap> distances;
    private final ArrayList<Action[]> jointActions = new ArrayList<>();
    private final GoalWrapper completedGoals = new GoalWrapper();
    private final IntOpenHashSet removedItems = new IntOpenHashSet();

    // Corner detection parameters
    private static final int CORNER_WALL_THRESHOLD = 2; // Number of adjacent walls to consider a position a corner
    
    public CornerFirstStrategy(State initState) {
        this.initState = initState;
        // Precalculate distances
        this.distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);
    }

    public Action[][] search() {
        // Step 1: Clean the level first
        State currentState = CleanLevel.setWallsForUnrequitedObjs(
            initState, State.cells, new StaticValueKeeper(), completedGoals, removedItems);
        
        // Step 2: Find and prioritize corner box goals
        List<BoxGoalPriority> prioritizedGoals = findAndPrioritizeCornerGoals(currentState);
        
        // Step 3: Solve each goal sequentially
        ArrayList<Action[]> plan = new ArrayList<>();
        int i = 0;
        ArrayList<Goal> solvedGoals = new ArrayList<>();
        
        for (BoxGoalPriority goalPriority : prioritizedGoals) {
            i++;
            if (i == 10) {
                System.exit(0);
            }
            
            Print.print("Solving for goal: " + goalPriority.goal);
            Solution solvedState = solveForSingleGoal(currentState, State.boxes, goalPriority.goal, solvedGoals);
            
            if (solvedState != null) {
                // Concatenate the solution plan to the overall plan
                // Print.print("Solved state plan length: " + solvedState.plan.length);
                Print.print("Current plan length: " + plan.size());
                
                plan.addAll(Arrays.asList(solvedState.plan));
                Print.print("Plan updated, new length: " + plan.size());
                
                // Update the current state and continue to the next goal
                // without marking this goal as completed
                currentState = solvedState.state;
                printState(currentState);
                solvedGoals.add(goalPriority.goal);
                // Note: We're not adding to completedGoals here to allow 
                // solving multiple goals independently
            } else {
                Print.warn("Failed to solve for goal: " + goalPriority.goal);
                System.exit(0);
            }
        }
        
        Print.print("Plan: " + plan);

        // 
        
        // Step 4: Convert ArrayList<Action[]> to Action[][]
        Action[][] finalPlan = new Action[plan.size()][];
        for (int j = 0; j < plan.size(); j++) {
            finalPlan[j] = plan.get(j);
        }
        
        return finalPlan;
    }

    private static class BoxGoalPriority {
        final Goal goal;
        final int cornerScore;
        final int distanceScore;
        final Box nearestBox;

        BoxGoalPriority(Goal goal, int cornerScore, int distanceScore, Box nearestBox) {
            this.goal = goal;
            this.cornerScore = cornerScore;
            this.distanceScore = distanceScore;
            this.nearestBox = nearestBox;
        }
    }

    private List<BoxGoalPriority> findAndPrioritizeCornerGoals(State state) {
        List<BoxGoalPriority> prioritizedGoals = new ArrayList<>();
        
        // Process only box goals
        for (Goal goal : State.boxGoals) {
            if (completedGoals.contains(goal)) continue;
            
            int cornerScore = calculateCornerScore(goal.flatIdx);
            Box nearestBox = findNearestMatchingBox(state, goal);
            if (nearestBox == null) continue;
            
            int distanceScore = calculateDistanceScore(state, goal, nearestBox);
            
            prioritizedGoals.add(new BoxGoalPriority(goal, cornerScore, distanceScore, nearestBox));
        }

        // Sort by corner score first, then by distance score (higher corner score = more cornered)
        prioritizedGoals.sort((a, b) -> {
            if (a.cornerScore != b.cornerScore) {
                return b.cornerScore - a.cornerScore; // Higher corner score first
            }
            return b.distanceScore - a.distanceScore; // Higher distance score first
        });

        return prioritizedGoals;
    }

    private int calculateCornerScore(int flatIdx) {
        int wallCount = 0;
        int[] pos = Util.unflattenedIdx(flatIdx);
        int row = pos[0], col = pos[1];
        
        // Check adjacent cells for walls
        int[][] directions = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            if (!Util.inBounds(newRow, newCol) || State.cells[Util.flattenedIdx(newRow, newCol)].isWall()) {
                wallCount++;
            }
        }
        
        return wallCount;
    }

    private Box findNearestMatchingBox(State state, Goal goal) {
        Box nearestBox = null;
        int minDistance = Integer.MAX_VALUE;
        
        for (int i = 0; i < State.boxes.length; i++) {
            Box box = State.boxes[i];
            if (box.name != goal.name) continue;
            
            int boxPos = state.boxPos[i];
            Int2IntMap distMap = distances.get(goal.flatIdx);
            if (distMap == null) continue;
            
            int distance = distMap.get(boxPos);
            if (distance < minDistance) {
                minDistance = distance;
                nearestBox = box;
            }
        }
        
        return nearestBox;
    }

    private int calculateDistanceScore(State state, Goal goal, Box box) {
        // Find box position
        int boxPos = -1;
        for (int i = 0; i < State.boxes.length; i++) {
            if (State.boxes[i] == box) {
                boxPos = state.boxPos[i];
                break;
            }
        }
        if (boxPos == -1) return Integer.MAX_VALUE;
        
        // Find nearest agent of matching color
        int agentDistance = Integer.MAX_VALUE;
        for (int i = 0; i < State.agents.length; i++) {
            if (State.agents[i].color != box.color) continue;
            
            int agentPos = state.agentPos[i];
            Int2IntMap distMap = distances.get(boxPos);
            if (distMap == null) continue;
            
            agentDistance = Math.min(agentDistance, distMap.get(agentPos));
        }
        
        // Combine box-to-goal and agent-to-box distances
        Int2IntMap boxToGoal = distances.get(goal.flatIdx);
        int boxGoalDist = boxToGoal != null ? boxToGoal.get(boxPos) : Integer.MAX_VALUE;
        
        return boxGoalDist + agentDistance;
    }

    private void printState(State state) {
        Print.print("========== State logged: ==========");
        Print.print("State agents: " + Arrays.toString(state.agentPos));
        Print.print("State agents names: " + Arrays.toString(State.agents));
        Print.print("State boxes positions: " + Arrays.toString(state.boxPos));
        Print.print("State boxes: " + Arrays.toString(State.boxes));
        Print.print("State goals: " + Arrays.toString(State.goals));
        Print.print("State box goals: " + Arrays.toString(State.boxGoals));
        Print.print("State agent goals: " + Arrays.toString(State.agentGoals));
        Print.print("========== End State logged ==========");
    }

    private State createSimplifiedState(State currentState, int[] targetBoxPos, Box targetBox, Goal targetGoal) {
        // Find agents that have the same color as the target box
        ArrayList<Agent> matchingAgents = new ArrayList<>();
        ArrayList<Integer> matchingAgentPos = new ArrayList<>();
        
        for (int i = 0; i < State.agents.length; i++) {
            if (State.agents[i].color == targetBox.color) {
                matchingAgents.add(State.agents[i]);
                matchingAgentPos.add(currentState.agentPos[i]);
            }
        }
        
        // Convert lists to arrays
        Agent[] filteredAgents = matchingAgents.toArray(new Agent[0]);
        int[] filteredAgentPos = new int[matchingAgentPos.size()];
        for (int i = 0; i < matchingAgentPos.size(); i++) {
            filteredAgentPos[i] = matchingAgentPos.get(i);
        }
        
        // Create a simplified state with only the target box and agents of matching color
        State simplifiedState = new State(
            filteredAgentPos,
            targetBoxPos,
            State.cells.clone(),
            filteredAgents,
            new Box[] {targetBox},
            new Goal[] {targetGoal},
            new Goal[] {targetGoal},
            new Goal[0]
        );
        
        // printState(simplifiedState);

        return simplifiedState;
    }

    private State createSolvedState(State currentState, Box[] boxes, Agent[] agents, State simplifiedState, IntOpenHashSet nearbyObjects, ArrayList<Goal> solvedGoals) {
        // Create a new state with the same cells and goals as the simplified state
        // However, keep all the boxes and agents in nearbyObjects
        // For the rest of the boxes, change them to walls
        // For the rest of the agents, keep them as the current state
        // Return the new state
        // Create arrays for the new state
        int[] newAgentPos = currentState.agentPos.clone();
        int[] newBoxPos = new int[currentState.boxPos.length];
        Cell[] newCells = State.cells.clone();
        
        // Track which boxes to keep vs convert to walls
        BitSet boxesToKeep = new BitSet(currentState.boxPos.length);
        
        // Keep boxes that are in nearbyObjects
        int boxIndex = 0;
        for (int i = 0; i < currentState.boxPos.length; i++) {
            if (nearbyObjects.contains(currentState.boxPos[i])) {
                newBoxPos[boxIndex] = currentState.boxPos[i];
                boxesToKeep.set(i);
                boxIndex++;
            } else {
                // Convert box position to wall if not in nearbyObjects
                if (State.cells[currentState.boxPos[i]].goal() == null) {
                    newCells[currentState.boxPos[i]].setWall();
                }
            }
        }
        
        // Convert solved goal positions and boxes already at goals to walls
        for (Goal goal : solvedGoals) {
            newCells[goal.flatIdx].setWall();
        }
        // for (int i = 0; i < currentState.boxPos.length; i++) {
        //     int boxPos = currentState.boxPos[i];
        //     Goal goal = State.cells[boxPos].goal();
        //     if (goal != null && goal.type == GoalType.box && goal.name == State.boxes[i].name) {
        //         newCells[boxPos].setWall();
        //     }
        // }
        
        // Trim box positions array to only kept boxes
        int[] trimmedBoxPos = Arrays.copyOf(newBoxPos, boxIndex);
        
        // Create new state with same cells/goals but filtered boxes
        State solvedState = new State(
            newAgentPos,
            trimmedBoxPos,
            newCells, 
            agents,
            Arrays.stream(boxes)
                  .filter(b -> boxesToKeep.get(Arrays.asList(boxes).indexOf(b)))
                  .toArray(Box[]::new),
            State.boxGoals.clone(),
            State.boxGoals.clone(),
            new Goal[0]
        );
        
        return solvedState;
    }
        
    private BitSet trackPathPositions(State state, Action[][] plan) {
        BitSet pathPositions = new BitSet(State.cells.length);
        
        // Track current positions
        State currentState = state;
        for (Action[] jointAction : plan) {
            // Add current agent and box positions
            for (int pos : currentState.agentPos) {
                pathPositions.set(pos);
            }
            for (int pos : currentState.boxPos) {
                pathPositions.set(pos);
            }
            
            // Apply action to get next state
            currentState = new State(currentState, jointAction);
        }
        
        // Add final positions
        for (int pos : currentState.agentPos) {
            pathPositions.set(pos);
        }
        for (int pos : currentState.boxPos) {
            pathPositions.set(pos);
        }
        
        return pathPositions;
    }

    private IntOpenHashSet findNearbyObjects(State state, BitSet pathPositions) {
        IntOpenHashSet nearbyObjects = new IntOpenHashSet();
        
        // Check each position in the path
        for (int pos = pathPositions.nextSetBit(0); pos >= 0; pos = pathPositions.nextSetBit(pos + 1)) {
            // Check for boxes
            for (int boxPos : state.boxPos) {
                if (boxPos == pos) {
                    nearbyObjects.add(boxPos);
                }
            }
            
            // Check for agents 
            for (int agentPos : state.agentPos) {
                if (agentPos == pos) {
                    nearbyObjects.add(agentPos);
                }
            }
        }
        
        return nearbyObjects;
    }

    private State applyPlan(State state, Action[][] plan) {
        State newState = state;
        for (Action[] jointAction : plan) {
            newState = new State(newState, jointAction);
        }
        return newState;
    }

    private Solution solveForSingleGoal(State currentState, Box[] boxes, Goal targetGoal, ArrayList<Goal> solvedGoals) {
        // Step 1: Find the nearest matching box and its agent
        Box targetBox = findNearestMatchingBox(currentState, targetGoal);
        Print.print("Target box: " + targetBox);
        Agent[] allAgents = State.agents.clone();
        TempState tempState = new TempState(currentState);
        
        // Get position and goal of target box
        int targetBoxPos = -1;
        for (int i = 0; i < currentState.boxPos.length; i++) {
            if (State.boxes[i] == targetBox) {
                targetBoxPos = currentState.boxPos[i];
                break;
            }
        }
        
        // Step 2: Create a simplified state with only the target box and the agent that can reach it
        State simplifiedState = createSimplifiedState(currentState, new int[] {targetBoxPos}, targetBox, targetGoal);
        // printState(simplifiedState);
        
        // Step 3: Solve the simplified state - use the specific goal search
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(simplifiedState));
        frontier.add(simplifiedState);
        Print.print("Frontier size: " + frontier.size());
        Action[][] plan = GraphSearch.search(simplifiedState, frontier);
        Print.print("Plan: " + Arrays.deepToString(plan));

        // Check if plan exists before analyzing
        if (plan == null) {
            return null;
        }

        // Track positions along the path and check nearby objects
        BitSet pathPositions = trackPathPositions(simplifiedState, plan);
        IntOpenHashSet nearbyObjects = findNearbyObjects(currentState, pathPositions);

        Print.print("Nearby objects found at positions: " + nearbyObjects);

        State solvedState = createSolvedState(currentState, boxes, allAgents, simplifiedState, nearbyObjects, solvedGoals);
        // printState(solvedState);
        // Step 4: Solve the solved state - use the specific goal search
        Frontier frontier_solved = new FrontierBestFirst(new HeuristicAStar(solvedState));
        Action[][] solvedPlan = GraphSearch.search(solvedState, frontier_solved);

        Print.print("Solved plan: " + Arrays.deepToString(solvedPlan));
        
        if (solvedPlan != null) {
            // Apply the plan to get the new state
            State firstState = new State(
                tempState.agentPos,
                tempState.boxPos,
                tempState.cells,
                tempState.agents,
                tempState.boxes,
                tempState.goals,
                tempState.boxGoals,
                tempState.agentGoals
            );
            State newState = applyPlan(firstState, solvedPlan);
            
            Solution solution = new Solution(newState, solvedPlan);
            Print.print("Solution plan length: " + solvedPlan.length);
            return solution;
        }
        
        return null;
    }

    private Solution solveRemainingGoals(State currentState) {
        // Create a state with only unsolved goals
        ArrayList<Goal> remainingGoals = new ArrayList<>();
        for (Goal goal : State.goals) {
            if (!completedGoals.contains(goal)) {
                remainingGoals.add(goal);
            }
        }
        
        State remainingState = new State(
            currentState.agentPos,
            currentState.boxPos,
            State.cells,
            State.agents,
            State.boxes,
            remainingGoals.toArray(new Goal[0]),
            State.boxGoals,
            State.agentGoals
        );
        
        Frontier frontier = new FrontierBestFirst(new HeuristicAStar(remainingState));
        Action[][] plan = GraphSearch.search(remainingState, frontier);
        
        if (plan != null) {
            // Apply the plan to get the new state
            State newState = remainingState;
            for (Action[] jointAction : plan) {
                newState = new State(newState, jointAction);
            }
            
            Solution solution = new Solution(newState, plan);
            return solution;
        }
        
        return null;
    }

    private Action[][] extractPlan() {
        return jointActions.toArray(new Action[0][]);
    }
} 