import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.TreeSet;

public class LevelSplit {


    public Action[][] search(State state) {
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


        List<int[]> levelSizes = Util.getSubLevelSizes();
        Cell[] originalCells = State.cells;
        for (int[] levelSize : levelSizes) {
            int startRow = levelSize[0];
            int startCol = levelSize[1];
            int endRow = levelSize[2];
            int endCol = levelSize[3];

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
            Util.printCell(cellsWithoutGoals, curAgents, curBoxes);

            //State curState = new State(currGoal.agents, currGoal.boxes, currGoal.goals, cellsWithoutGoals);
            State curState = new State(curAgents, curBoxes, curGoals, cellsWithoutGoals);
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.searchWithMaxCompletedGoals(curState, frontier);
            if (currPlan == null) {
                String str = "Level: " +
                        Util.levelStr(startRow, startCol, endRow, endCol) +
                        " cannot be solved for now!";
                Print.warn(str);
            }
            System.out.println();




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

}
