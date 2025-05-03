import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;

import java.util.*;

public class LevelSplit {
    int initAgentSize;
    State initState;
    ArrayList<Action[]> jointActions = new ArrayList<>(200);


    public Action[][] search(State state) {
        initState = state;
        initAgentSize = state.agentPos.length;
        BoxByColorAndName obj1 = State.boxesByColorAndName(state, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(state, State.agents);
        AgentsAndBoxesWithoutGoal val = State.boxesWithoutGoal(state, State.boxes, State.agents, State.goals);
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = val.agentByName;
        ArrayList<BoxWithPos> boxesWithoutGoal = val.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = val.agentsWithoutGoal;
        ArrayList<Goal> solvedGoals = new ArrayList<>();

        StaticValueKeeper initStaticVal = new StaticValueKeeper();
        Cell[] cellsWithoutGoals = Util.duplicateCellsWithoutGoals(State.cells);
/*        Util.printCell(State.cells);
        Util.printCell(cellsWithoutGoals);*/
        setWalls(cellsWithoutGoals, state.agentPos, state.boxPos);
        //Util.printCell(cellsWithoutGoals);

        int sizeCounter = 0;
        List<int[]> levelSizes = Util.getSubLevelSizes();
        Cell[] originalCells = State.cells;
        for (int[] levelSize : levelSizes) {
            int startRow = levelSize[0];
            int startCol = levelSize[1];
            int endRow = levelSize[2];
            int endCol = levelSize[3];
            sizeCounter++;

            // Current goals, and their boxes and agents, to be solved in this sub-level
            TreeSet<AgentWithPos> curAgents = new TreeSet<>();
            ArrayList<BoxWithPos> curBoxes = new ArrayList<>();
            ArrayList<Goal> curGoals = new ArrayList<>();
            for (int row = startRow; row < endRow; row++) {
                for (int col = startCol; col < endCol; col++) {
                    int flatIdx = Util.flattenedIdx(row, col);
                    Cell cell = originalCells[flatIdx];
                    Goal goal = cell.goal();
                    if (goal == null) continue;
                    curGoals.add(goal);
                    if (goal.type == GoalType.agent) {
                        AgentWithPos aWithPos = agentByName.get(goal.name);
                        ArrayList<BoxWithPos> agentBoxes = boxesByColor.get(aWithPos.agent.color);
                        if (agentBoxes == null || agentBoxes.isEmpty()) {
                            // This agent has no boxes so it go to it's goal.
                            curAgents.add(aWithPos);
                        }
                    }
                }
            }



            removeWalls(curAgents, curBoxes, cellsWithoutGoals);
            setGoals(curGoals, cellsWithoutGoals);
            //Util.printCell(cellsWithoutGoals, curAgents, curBoxes);

            State curState = new State(curAgents, curBoxes, curGoals, cellsWithoutGoals);
            curState.printState("Current level(" + sizeCounter + ") to be solve.");
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.searchWithMaxCompletedGoals(curState, frontier);
            if (currPlan == null) {
                String str = "Level: " +
                        Util.levelStr(startRow, startCol, endRow, endCol) +
                        " cannot be solved for now!";
                Print.warn(str);
                return null;
            }

            State solvedState = applyPlan(curState, currPlan, State.agents);
            solvedState.printState(" Solved level: " + sizeCounter);

            setWalls2(cellsWithoutGoals, curState.agentPos, curState.boxPos, curGoals);

        }


        return null;
    }


    private void removeWalls(TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, Cell[] cells) {

        for (AgentWithPos a: agents) {
            cells[a.flatIdx].removeWall();
        }

        for (BoxWithPos b: boxes) {
            cells[b.flatIdx].removeWall();
        }
    }


    private void setGoals(ArrayList<Goal> goals, Cell[] cells) {
        for (Goal g: goals) {
            cells[g.flatIdx].setGoal(g);
        }
    }

    private void setWalls(Cell[] cells, int[] agentPos, int[] boxPos) {
        for (int i = 0; i < agentPos.length; i++) {
            cells[agentPos[i]].setWall();
        }

        for (int i = 0; i < boxPos.length; i++) {
            cells[boxPos[i]].setWall();
        }
    }


    /**
     * Sets walls on the cells of the given agents, boxes, and goasl
     * @param cells
     * @param agentPos
     * @param boxPos
     * @param goals
     */
    private void setWalls2(Cell[] cells, int[] agentPos, int[] boxPos, ArrayList<Goal> goals) {
        for (int i = 0; i < agentPos.length; i++) {
            cells[agentPos[i]].setWall();
        }

        for (int i = 0; i < boxPos.length; i++) {
            cells[boxPos[i]].setWall();
        }

        for (Goal g: goals) {
            cells[g.flatIdx].setWall();
        }
    }


    private State applyPlan(State state, Action[][] plan, Agent[] agents) {

        for (int i = 0; i < plan.length; i++) {
            Action[] currPlane = plan[i];
            state = new State(state, currPlane);

            // Add to jointActions
            Action[] joinActionToAdd = new Action[initAgentSize];

            for (int j = 0; j < currPlane.length; j++) {
                int agentNum = agents[j].number;
                joinActionToAdd[agentNum] = currPlane[j];
            }

            jointActions.add(joinActionToAdd);
        }

        return state;
    }




    private Action[][] extractPlan(StaticValueKeeper initValues) {
        Action[][] plan = new Action[jointActions.size()][];

        for (int i = 0; i < jointActions.size(); i++) {
            Action[] jointAction = jointActions.get(i);
            for (int j = 0; j < initAgentSize; j++) {
                if (jointAction[j] == null) {
                    jointAction[j] = Action.NoOp;
                }
            }
            plan[i] = jointAction;
        }

        State finalState = initState;
        State.setStaticValues(initValues);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        initState = finalState;
        return plan;
    }

}
