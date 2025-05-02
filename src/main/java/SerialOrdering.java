import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import it.unimi.dsi.fastutil.chars.CharSet;
import it.unimi.dsi.fastutil.ints.*;

import java.util.*;

public class SerialOrdering {
    State initState;
    int initAgentSize;
    char dummyGoalName = '-';
    ArrayList<ColorWisedGoal> colorWisedGoals;
    ArrayList<Action[]> jointActions = new ArrayList<>(200);
    Char2ObjectOpenHashMap<AgentWithPos> agentNewPos = new Char2ObjectOpenHashMap<>();
    Int2ObjectOpenHashMap<BoxWithPos> boxNewPos = new Int2ObjectOpenHashMap<>();



    static EnumMap<Color, ArrayList<Goal>> goalByColor;
    //static Char2ObjectOpenHashMap<TaskByGoal> tasksByGoals;
    private Char2ObjectOpenHashMap<ArrayList<TaskByGoal>> tasksByGoalName;


    public SerialOrdering(State initialState) {
        this.initState = initialState;
        colorWisedGoals = new ArrayList<>(Color.values().length);
        this.initAgentSize = initState.agentPos.length;
    }


    public Action[][] search() {

        StaticValueKeeper initStaticVal = new StaticValueKeeper();
        Cell[] duplicateCell = Util.makeDuplicateCell(initStaticVal.cells);

        Cell[] cells = initStaticVal.cells;
        Cell[] cellsWithoutGoals = new Cell[cells.length];
        for (int i = 0; i < cellsWithoutGoals.length; i++) {
            cellsWithoutGoals[i] = new Cell(cells[i].wall(), null);
        }


        BoxByColorAndName boxesByColorAndName = State.boxesByColorAndName(initState, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = boxesByColorAndName.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = boxesByColorAndName.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(initState, State.agents);
        AgentsAndBoxesWithoutGoal val = State.boxesWithoutGoal(initState, State.boxes, State.agents, State.goals);

        // TODO if there are more than 6 boxes for one goal, make multiple tasks for the
        //  same goal but different boxes.
        ArrayList<TaskByGoal> tasks = initTasksByGoals(boxesByName, boxesByColor, agentsByColor, initState, val);

        State.initCurrentWorld(initState.agentPos, initState.boxPos, initStaticVal.agents, initStaticVal.boxes, initStaticVal.cells);
        findSol(tasks, duplicateCell, cellsWithoutGoals);

        return extractPlan(initStaticVal);

    }

    void findSol(ArrayList<TaskByGoal> tasks, Cell[] duplicateCell, Cell[] cellsWithoutGoals) {

        // TODO i should not add this, because if goals will be left with no agents or boxes.
        ArrayList<TaskByGoal> pathBlockingGoals = null;
        ArrayList<TaskByGoal> nonPathBlockingGoalsInner = new ArrayList<>(8);
        ArrayList<ArrayList<TaskByGoal>> nonPathBlockingGoalsOuter = new ArrayList<>(4);
        nonPathBlockingGoalsOuter.add(nonPathBlockingGoalsInner);

        int objCounter = 0;
        for (TaskByGoal task : tasks) {
            if (task.goal == null) {
                //Print.print("Skipping task without a goal: " + task);
                continue;
            }
            boolean retVal = solvingGoalBlocksOthers(duplicateCell, task, tasks);
            if (retVal) {
                if (pathBlockingGoals == null) {
                    pathBlockingGoals = new ArrayList<>();
                }
                pathBlockingGoals.add(task);
                //Print.warn("Goal: " + task.letter + " blocks others.");
            } else {

                if (objCounter > 6) {
                    nonPathBlockingGoalsInner = new ArrayList<>(8);
                    nonPathBlockingGoalsOuter.add(nonPathBlockingGoalsInner);
                }
                nonPathBlockingGoalsInner.add(task);
                //Print.succeeded("Goal: " + task.letter + " does not block others.");
                objCounter += task.agents().size();
                objCounter += task.boxes().size();
            }
        }

        ArrayList<SubGoal> subGoals = new ArrayList<>();
        for (ArrayList<TaskByGoal> innerList : nonPathBlockingGoalsOuter) {
            subGoals.add(new SubGoal(innerList));
        }
        if (pathBlockingGoals != null && !pathBlockingGoals.isEmpty()) {
            subGoals.add(new SubGoal(pathBlockingGoals));
        }


        //State.initCurrentWorld(state.agentPos, state.boxPos, staticVal.agents, staticVal.boxes, staticVal.cells);

/*        Char2ObjectOpenHashMap<AgentWithPos> agentNewPos = new Char2ObjectOpenHashMap<>(8);
        Int2ObjectOpenHashMap<BoxWithPos> boxNewPos = new Int2ObjectOpenHashMap<>();*/

        for (SubGoal currGoal: subGoals) {
            if (currGoal.agents.size() == 0) continue;
            // TODO check if this goal is already solved

            Print.print("Solving goals: " + currGoal.goals);

            currGoal.updatePlayerPosIfMatched(agentNewPos);
            currGoal.updateBoxPosIfMatched(boxNewPos);

            // Creates state
            State curState = new State(currGoal.agents, currGoal.boxes, currGoal.goals, cellsWithoutGoals);
            currGoal.state = curState;
            currGoal.staticValues = new StaticValueKeeper();
            curState.printState("Current state to be solved: ");

            //StaticValueKeeper staticVals = currGoal.staticValues;
            State.setStaticValues(currGoal.staticValues);
            State.removeAgentsBoxesInCurrentWord(currGoal.staticValues.agents, currGoal.staticValues.boxes);

            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.search(curState, frontier);
            if (currPlan == null) {
                Print.warn("Goals (" + currGoal.goals + ") cannot be solved!");
                State.addAgentsBoxesInCurrentWord(curState.agentPos, currGoal.staticValues.agents, curState.boxPos, currGoal.staticValues.boxes);
                continue;
                //Assert.fail("Sub goal of color (" + currGoal.color + ") cannot be solved!");
            }
            State solvedState = applyPlan(curState, currPlan, currGoal.staticValues.agents);

            int[] agentPos = solvedState.agentPos;
            Agent[] agents = State.agents;
            for (int i = 0; i < agentPos.length; i++) {
                int flatIdx = agentPos[i];
                Agent agent = agents[i];
                agentNewPos.put(agent.numChar, new AgentWithPos(agent, flatIdx));
            }

            int[] boxPos = solvedState.boxPos;
            Box[] boxes = State.boxes;
            for (int i = 0; i < boxPos.length; i++) {
                int flatIdx = boxPos[i];
                Box box = boxes[i];
                boxNewPos.put(box.hash, new BoxWithPos(box, flatIdx));
            }

            Print.succeeded("Solved goals: " + currGoal.goals);
            solvedState.printState("Solved state");
            // TODO if the problem is not solved, add the old positions of agents and boxes.
            State.addAgentsBoxesInCurrentWord(solvedState.agentPos, currGoal.staticValues.agents, solvedState.boxPos, currGoal.staticValues.boxes);
            // TODO are the positions of agents and boxes can block other reaching to their goals?
        }



        if (tasksByGoalName == null) {
            tasksByGoalName = tasksByGoalName(tasks);
        }

        ArrayList<TaskByGoal> newTasks = new ArrayList<>();
        CurrentWorldCell[] currentWorld = State.currentWorld();
        for (int i = 0; i < currentWorld.length; i++) {
            CurrentWorldCell cell = currentWorld[i];
            Goal goal = cell.goal();
            if (goal == null) continue;
            if (goal.type == GoalType.agent) {
                Agent agent = cell.agent();
                if (agent == null) {
                    // Goal not completed
                    ArrayList<TaskByGoal> oldTasks = tasksByGoalName.get(goal.name);
                    newTasks.addAll(oldTasks);

                } else if (goal.name != agent.numChar) {
                    // Goal not completed
                    ArrayList<TaskByGoal> oldTasks = tasksByGoalName.get(goal.name);
                    newTasks.addAll(oldTasks);
                }

            } else if (goal.type == GoalType.box) {
                Box box = cell.box();
                if (box == null) {
                    ArrayList<TaskByGoal> oldTasks = tasksByGoalName.get(goal.name);
                    newTasks.addAll(oldTasks);

                } else if (goal.name != box.name) {
                    ArrayList<TaskByGoal> oldTasks = tasksByGoalName.get(goal.name);
                    newTasks.addAll(oldTasks);

                }
            }

        }

        if (newTasks.size() != 0) {
/*            for (TaskByGoal task: newTasks) {
                task.updatePlayerPosIfMatched(agentNewPos);
                task.updateBoxPosIfMatched(boxNewPos);
            }*/

            findSol(newTasks, duplicateCell, cellsWithoutGoals);
        }

    }

    private Char2ObjectOpenHashMap<ArrayList<TaskByGoal>> tasksByGoalName(ArrayList<TaskByGoal> tasks) {
        Char2ObjectOpenHashMap<ArrayList<TaskByGoal>> tasksByGoalName = new Char2ObjectOpenHashMap<>(tasks.size());
        for (TaskByGoal task : tasks) {
            tasksByGoalName.computeIfAbsent(task.letter, k -> new ArrayList<>(8)).add(task);
        }
        return tasksByGoalName;
    }



    public boolean solvingGoalBlocksOthers(Cell[] cells, TaskByGoal solvedTask,  ArrayList<TaskByGoal> restTasks) {

        int goalIdx = solvedTask.goal.flattenedIdx;
        cells[goalIdx].setWall();
        int[] regionIds = RegionLabelling.labelRegions(cells, Main.numRows, Main.numCols);

        boolean blocksOthers = false;

        for (TaskByGoal task : restTasks) {
            if (task.goal == null) continue;
            if (task.goal.flattenedIdx == solvedTask.goal.flattenedIdx) continue;
            Goal goal = task.goal;

            // TODO For later: adjacent boxes, agents, and goals do not neet to be checked.
            if (goal.type == GoalType.box) {
                int counter = 0;
                ArrayList<BoxWithPos> boxes = task.boxes();
                for (BoxWithPos box : boxes) {
                    int startIdx = box.flatIdx;
                    int goalIdxOther = goal.flattenedIdx;

                    int regionStart = regionIds[startIdx];
                    int regionGoal = regionIds[goalIdxOther];

                    if (regionStart == -1 || regionGoal == -1 || regionStart != regionGoal) {
/*                        Print.warn("Box disconnected: startIdx=" + startIdx +
                                ", regionStart=" + regionStart +
                                ", goalIdx=" + goalIdxOther +
                                ", regionGoal=" + regionGoal);*/
                        counter++;
                    }
                }

                if (boxes.size() == counter) {
                    blocksOthers = true;
                    break;
                }

            } else if (goal.type == GoalType.agent) {
                int counter = 0;
                TreeSet<AgentWithPos> agents = task.agents();
                for (AgentWithPos agent: agents) {
                    int startIdx = agent.flatIdx;
                    int goalIdxOther = goal.flattenedIdx;

                    int regionStart = regionIds[startIdx];
                    int regionGoal = regionIds[goalIdxOther];

                    if (regionStart == -1 || regionGoal == -1 || regionStart != regionGoal) {
                        counter++;

                    }
                }

                if (agents.size() == counter) {
                    blocksOthers = true;
                    break;
                }
            }
        }


        cells[goalIdx].removeWall();
        return blocksOthers;
    }




    public Action[][] searchmain() {
        //search2();

        StaticValueKeeper initStaticValues = new StaticValueKeeper();
        initColorWisedGoal();
        State.initCurrentWorld(initState.agentPos, initState.boxPos, State.agents, State.boxes, State.cells);

        Cell[] cells = State.cells;
        Cell[] cellsWithoutGoals = new Cell[cells.length];
        for (int i = 0; i < cellsWithoutGoals.length; i++) {
            cellsWithoutGoals[i] = new Cell(cells[i].wall(), null);
        }

        for (ColorWisedGoal subGoal : colorWisedGoals) {
            State subState = new State(subGoal.agents, subGoal.boxes, subGoal.goals, cellsWithoutGoals);
            subGoal.state = subState;
            subGoal.staticValues = new StaticValueKeeper();
        }


        for (ColorWisedGoal currGoal: colorWisedGoals) {
            if (currGoal.agents.size() == 0) continue;
            Print.print("Solving sub goal of color " + currGoal.color);
            State curState = currGoal.state;
            StaticValueKeeper staticVals = currGoal.staticValues;
            State.setStaticValues(staticVals);
            State.removeAgentsBoxesInCurrentWord(staticVals.agents, staticVals.boxes);

            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.search(curState, frontier);
            if (currPlan == null) {
                Print.print("Sub goal of color (" + currGoal.color + ") cannot be solved!");
                break;
                //Assert.fail("Sub goal of color (" + currGoal.color + ") cannot be solved!");
            }
            State solvedState = applyPlan(curState, currPlan, staticVals.agents);
            solvedState.printState("Solved goal of color: " + currGoal.color);
            // TODO if the problem is not solved, add the old positions of agents and boxes.
            State.addAgentsBoxesInCurrentWord(solvedState.agentPos, staticVals.agents, solvedState.boxPos, staticVals.boxes);
        }

        return extractPlan(initStaticValues);
        // TODO when there is no goal, there is no need solve it
    }



    private boolean isReachable(int startRow, int startCol, int goalRow, int goalCol) {

        int numRows = Main.numRows;
        int numCols = Main.numCols;
        Queue<int[]> queue = new LinkedList<>();
        boolean[][] visited = new boolean[numRows][numCols];

        queue.add(new int[]{startRow, startCol});
        visited[startRow][startCol] = true;

        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            int row = pos[0], col = pos[1];

            if (row == goalRow && col == goalCol) return true;

            for (int[] d : new int[][]{{-1,0}, {1,0}, {0,-1}, {0,1}}) {
                int newRow = row + d[0], newCol = col + d[1];
                if (newRow >= 0 && newRow < numRows &&
                        newCol >= 0 && newCol < numCols &&
                        !visited[newRow][newCol]) {

                    int idx = Util.flattenedIdx(newRow, newCol);
                    if (!State.cells[idx].wall()) {
                        queue.add(new int[]{newRow, newCol});
                        visited[newRow][newCol] = true;
                    }
                }
            }
        }

        return false; // No path found
    }






    void initColorWisedGoal() {
        EnumMap<Color, ArrayList<Goal>> goalByColor = new EnumMap<>(Color.class);
        Goal[] goals = State.goals;
        Agent[] agents = State.agents;
        Box[] boxes = State.boxes;
        /*  Maps all goals by color   */
        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            for (int j = 0; j < agents.length; j++) {
                if (agents[j].numChar == goal.name) {
                    goalByColor.computeIfAbsent(agents[j].color, k -> new ArrayList<>()).add(goal);
                    break;
                }
            }
            for (int j = 0; j < boxes.length; j++) {
                if (boxes[j].name == goal.name) {
                    goalByColor.computeIfAbsent(boxes[j].color, k -> new ArrayList<>()).add(goal);
                }
            }
        }
        SerialOrdering.goalByColor = goalByColor;

        /* ------  Maps all boxes by color -----  */
        EnumMap<Color, ArrayList<BoxWithPos>> boxMap = new EnumMap<>(Color.class);
        int[] boxPos = initState.boxPos;
        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            Box box = boxes[i];
            BoxWithPos boxWithPos = new BoxWithPos(box, flatIdx);
            boxMap.computeIfAbsent(box.color, k -> new ArrayList<>(8)).add(boxWithPos);
        }

        /* ------  Maps all agents by color -----  */
        EnumMap<Color, TreeSet<AgentWithPos>> agentMap = new EnumMap<>(Color.class);
        int[] agentPos = initState.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            Agent agent = agents[i];
            agentMap.computeIfAbsent(agent.color, k -> new TreeSet<>()).add(new AgentWithPos(agent, flatIdx));
        }


        for (Color color : Color.values()) {
            TreeSet<AgentWithPos> agentList = agentMap.get(color);
            if (agentList == null || agentList.isEmpty()) {
                continue;
            }
            ArrayList<BoxWithPos> boxList = boxMap.get(color);
            ArrayList<Goal> goalList = goalByColor.get(color);
            colorWisedGoals.add(new ColorWisedGoal(color, agentList, boxList, goalList));
        }

    }


    State applyPlan(State state, Action[][] plan, Agent[] agents) {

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




    Action[][] extractPlan(StaticValueKeeper initValues) {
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


    ColorWisedGoal getSubGoal(Color color) {
        for (ColorWisedGoal colorWisedGoal : colorWisedGoals) {
            if (color == colorWisedGoal.color) return colorWisedGoal;
        }
        return null;
    }


    EnumMap<Color, ArrayList<Goal>> splitGoalsByColor() {
        EnumMap<Color, ArrayList<Goal>> goalByColor = new EnumMap<>(Color.class);
        Goal[] goals = State.goals;
        Agent[] agents = State.agents;
        Box[] boxes = State.boxes;
        /*  Maps all goals by color   */
        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            for (int j = 0; j < agents.length; j++) {
                if (agents[j].numChar == goal.name) {
                    goalByColor.computeIfAbsent(agents[j].color, k -> new ArrayList<>()).add(goal);
                    break;
                }
            }
            for (int j = 0; j < boxes.length; j++) {
                if (boxes[j].name == goal.name) {
                    goalByColor.computeIfAbsent(boxes[j].color, k -> new ArrayList<>()).add(goal);
                }
            }
        }

        return goalByColor;
    }


    ArrayList<Agent> getAgentsWithoutGoals() {
        ArrayList<Agent> agentsWithoutGoal = new ArrayList<>();
        Agent[] agents = State.agents;
        for (int i = 0; i < agents.length; i++) {
            if (goalByColor.get(agents[i].color) == null) {
                agentsWithoutGoal.add(agents[i]);
            }
        }
        return agentsWithoutGoal;
    }


    private ArrayList<TaskByGoal> initTasksByGoals(Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName,
                                                   EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor,
                                                   EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor,
                                                   State state, AgentsAndBoxesWithoutGoal val) {

        Goal[] goals = State.goals;
        ArrayList<TaskByGoal> tasksByGoals = new ArrayList<>(goals.length);

        Goal[] boxGoals = State.boxGoals;
        for (int i = 0; i < boxGoals.length; i++) {
            Goal goal = boxGoals[i];
            // If there are multiple boxes for this goal, all boxes will be the same color.
            ArrayList<BoxWithPos> boxesOfThisGoal = boxesByName.get(goal.name);
            if (boxesOfThisGoal == null) Assert.fail("There is a box-goal without box.");
            TreeSet<AgentWithPos> agentsOfThisBoxColor = agentsByColor.get(boxesOfThisGoal.get(0).box.color);
            TaskByGoal taskByGoal = new TaskByGoal(goal.name, goal, agentsOfThisBoxColor, boxesOfThisGoal);
            tasksByGoals.add(taskByGoal);
        }


        if (!val.agentsWithoutGoal.isEmpty() || !val.boxesWithoutGoal.isEmpty()) {
            TaskByGoal boxesAgentsNoGoals = new TaskByGoal(dummyGoalName, null, val.agentsWithoutGoal, val.boxesWithoutGoal);
            tasksByGoals.add(boxesAgentsNoGoals);
        }

        Char2ObjectOpenHashMap<AgentWithPos> agentsByName = val.agentByName;

        Goal[] agentGoals = State.agentGoals;
        for (int i = 0; i < agentGoals.length; i++) {
            Goal goal = agentGoals[i];
            AgentWithPos agentWithPos = agentsByName.get(goal.name);
            if (agentWithPos == null) Assert.fail("There is an agent-goal without agent");
            TreeSet<AgentWithPos> agentsToAdd = new TreeSet<>();
            agentsToAdd.add(agentWithPos);
            TaskByGoal taskByGoal = new TaskByGoal(goal.name, goal, agentsToAdd, null);
            tasksByGoals.add(taskByGoal);
        }




/*        Int2ObjectMap<Int2IntMap> distances = Main.distances;
        for (TaskByGoal task: tasksByGoals) {
            Goal goal = task.goal;
            if (goal == null) continue;

            if ((goal.type == GoalType.box ) && (task.boxes().size() + task.agents().size()) > 3 ) {

                ArrayList<TaskByGoal> newSubTasks = new ArrayList<>();

                for (BoxWithPos b: task.boxes()) {
                    AgentWithPos closestAgent = null;
                    int minDist = Integer.MAX_VALUE;

                    for (AgentWithPos a : task.agents()) {
                        int dist = distances.get(b.flatIdx).get(a.flatIdx);
                        if (dist < minDist) {
                            minDist = dist;
                            closestAgent = a;
                        }
                    }

                    // For each box, pair it with its closest agent and create a mini-task.
                    if (closestAgent != null) {
                        TreeSet<AgentWithPos> agentSet = new TreeSet<>();
                        agentSet.add(closestAgent);
                        ArrayList<BoxWithPos> boxList = new ArrayList<>();
                        boxList.add(b);
                        TaskByGoal subTask = new TaskByGoal(goal.name, goal, agentSet, boxList);
                        newSubTasks.add(subTask);
                    }
                }

                // Replace the original big task with the smaller ones
                tasksByGoals.remove(task);
                tasksByGoals.addAll(newSubTasks);

            }

        }*/

        Int2ObjectMap<Int2IntMap> distances = Main.distances;

        ArrayList<TaskByGoal> tasksToRemove = new ArrayList<>();
        ArrayList<TaskByGoal> tasksToAdd = new ArrayList<>();

        for (TaskByGoal task: tasksByGoals) {
            Goal goal = task.goal;
            if (goal == null) continue;

            if ((goal.type == GoalType.box) && (task.boxes().size() + task.agents().size()) > 3) {
                ArrayList<TaskByGoal> newSubTasks = new ArrayList<>();

                for (BoxWithPos b: task.boxes()) {
                    AgentWithPos closestAgent = null;
                    int minDist = Integer.MAX_VALUE;

                    for (AgentWithPos a : task.agents()) {
                        int dist = distances.get(b.flatIdx).get(a.flatIdx);
                        if (dist < minDist) {
                            minDist = dist;
                            closestAgent = a;
                        }
                    }

                    if (closestAgent != null) {
                        TreeSet<AgentWithPos> agentSet = new TreeSet<>();
                        agentSet.add(closestAgent);
                        ArrayList<BoxWithPos> boxList = new ArrayList<>();
                        boxList.add(b);
                        TaskByGoal subTask = new TaskByGoal(goal.name, goal, agentSet, boxList);
                        newSubTasks.add(subTask);
                    }
                }

                tasksToRemove.add(task);
                tasksToAdd.addAll(newSubTasks);
            }
        }

        tasksByGoals.removeAll(tasksToRemove);
        tasksByGoals.addAll(tasksToAdd);

        return tasksByGoals;
    }
/*

    void initTasksByGoals() {
        Goal[] goals = State.goals;
        Char2ObjectOpenHashMap<TaskByGoal> tasksByGoals = new Char2ObjectOpenHashMap<>(goals.length);

        int[] boxPos = initState.boxPos;
        Box[] boxes = State.boxes;
        for (int i = 0; i < boxes.length; i++) {
            Box box = boxes[i];
            TaskByGoal taskByGoal = tasksByGoals.get(box.name);
            if (taskByGoal == null) {
                taskByGoal = new TaskByGoal(box.name);
                taskByGoal.addAgent(colorWisedGoals.add(box.color));
                tasksByGoals.put(box.name, taskByGoal);
            }

            int flatIdx = boxPos[i];
            taskByGoal.addBox(new BoxWithPos(box, flatIdx));
        }


        int[] agentPos = initState.agentPos;
        Agent[] agents = State.agents;
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            TaskByGoal taskByGoal = tasksByGoals.get(agent.numChar);
            if (taskByGoal == null) {
                taskByGoal = new TaskByGoal(agent.numChar);
                tasksByGoals.put(agent.numChar, taskByGoal);
            }
            int flatIdx = agentPos[i];
            taskByGoal.addAgent(new AgentWithPos(agent, flatIdx));
        }

        SerialOrdering.tasksByGoals = tasksByGoals;
    }
*/





/*    public Action[][] search3() {
        StaticValueKeeper initStaticValues = new StaticValueKeeper();
        initColorWisedGoal();

         //This list will holds a list of goals the do not block paths and their corresponding
         //agents and boxes

        SubGoal subGoal1 = new SubGoal();
        SubGoal subGoal2 = new SubGoal();
        for (ColorWisedGoal cwg : colorWisedGoals) {
            if (cwg.boxes == null || cwg.boxes.isEmpty()) {
                for (Goal goal: cwg.goals) {
                    if (!isBlockingPath(goal.row, goal.col)) {
                        subGoal1.goals.add(goal);
                        for (AgentWithPos agentWithPos : cwg.agents) {
                            if (goal.name == agentWithPos.agent.numChar) {
                                subGoal1.agents.add(agentWithPos);
                            }
                        }
                    } else {
                        // TODO is there any goal in that part that is blocked
                    }
                }
            } else {
                subGoal2.goals.addAll(cwg.goals);
                subGoal2.agents = cwg.agents;
            }
        }

        ArrayList<SubGoal> subGoals = new ArrayList<>(2);
        subGoals.add(subGoal1);
        subGoals.add(subGoal2);

        // Set the initial state as the current world.
        State.initCurrentWorld(initState.agentPos, initState.boxPos, State.agents, State.boxes, State.cells);

        // Initializes cells without any goals.
        Cell[] cells = State.cells;
        Cell[] cellsWithoutGoals = new Cell[cells.length];
        for (int i = 0; i < cellsWithoutGoals.length; i++) {
            cellsWithoutGoals[i] = new Cell(cells[i].wall, null);
        }



        for (SubGoal subGoal : subGoals) {
            subGoal.state = new State(subGoal.agents, subGoal.boxes, subGoal.goals, cellsWithoutGoals);
            subGoal.staticValues = new StaticValueKeeper();
        }



        for (SubGoal currGoal: subGoals) {
            if (currGoal.agents.size() == 0) continue;
            Print.print("Solving sub goal of goals " + currGoal.goals);
            State curState = currGoal.state;
            StaticValueKeeper staticVals = currGoal.staticValues;
            State.setStaticValues(staticVals);
            State.removeAgentsBoxesInCurrentWord(staticVals.agents, staticVals.boxes);

            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.search(curState, frontier);
            if (currPlan == null) {
                Print.print("Sub goal of color (" + currGoal.goals + ") cannot be solved!");
                break;
                //Assert.fail("Sub goal of color (" + currGoal.color + ") cannot be solved!");
            }
            State solvedState = applyPlan(curState, currPlan, staticVals.agents);
            solvedState.printState("Solved goal of color: " + currGoal.goals);
            // TODO if the problem is not solved, add the old positions of agents and boxes.
            State.addAgentsBoxesFromCurrentWord(solvedState.agentPos, staticVals.agents, solvedState.boxPos, staticVals.boxes);
        }

        return extractPlan(initStaticValues);

    }*/




    public boolean isBlockingPath(int row, int col) {
        int wallCount = 0;
        Cell[] cells = State.cells;
        int flatIdx = Util.flattenedIdx(row - 1, col);
        boolean up = cells[flatIdx].wall();

        flatIdx = Util.flattenedIdx(row + 1, col);
        boolean down = cells[flatIdx].wall();

        flatIdx = Util.flattenedIdx(row, col - 1);
        boolean left = cells[flatIdx].wall();

        flatIdx = Util.flattenedIdx(row, col + 1);
        boolean right = cells[flatIdx].wall();

        if (up) wallCount++;
        if (down) wallCount++;
        if (left) wallCount++;
        if (right) wallCount++;

        // If 3 or more sides are walls, it's not blocking — it's just enclosed
        if (wallCount >= 3) return false;

        if (up && right) {
            // check is diagonal to down left cell free
            flatIdx = Util.flattenedIdx(row + 1, col - 1);
            if (cells[flatIdx].wall()) return true;
        }

        if (up && left) {
            flatIdx = Util.flattenedIdx(row + 1, col + 1);
            if (cells[flatIdx].wall()) return true;
        }

        if (down && right) {
            // check is diagonal to down left cell free
            flatIdx = Util.flattenedIdx(row + 1, col - 1);
            if (cells[flatIdx].wall()) return true;
        }



        // Blockage occurs when walls are directly opposite
        if ((up && down) || (left && right)) return true;

        return false;
    }


}


class ColorWisedGoal {
    final Color color;
    TreeSet<AgentWithPos> agents;
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    State state;                    // State that belongs these agents and boxes.
    StaticValueKeeper staticValues;
    ArrayList<Goal> goalsWithoutBlockingPath;

    public ColorWisedGoal(Color color) {
        this.color = color;
        // TODO give an initial size
        agents = new TreeSet<>();
        boxes = new ArrayList<>();
        goals = new ArrayList<>();
    }


    public ColorWisedGoal(Color color, TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals) {

        if (Main.DEBUG) {
            if (agents == null) System.err.println("No agents for color " + color);
            if (boxes == null) System.err.println("No boxes for color " + color);
            if (goals == null) System.err.println("No goal for color " + color);
        }

        if (agents == null) agents = new TreeSet<>();
        if (boxes == null) boxes = new ArrayList<>(0);
        if (goals == null) goals = new ArrayList<>(0);

        this.color = color;
        this.agents = agents;
        this.boxes = boxes;
        this.goals = goals;
    }



    public boolean containsGoal(Goal goal1) {
        for (Goal goal2 : goals) {
            if (goal2.equals(goal1)) return true;
        }
        return false;
    }


/*    public boolean containsAgent(Agent agent) {
        for (Agent agent2: agents) {
            if (agent2.equals(agent)) return true;
        }
        return false;
    }*/

    public boolean containsBox(BoxWithPos b) {
        for (BoxWithPos box : boxes) {
            if (box.equals(b)) return true;
        }
        return false;
    }

}


class SubGoal {
    TreeSet<AgentWithPos> agents;
    ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    State state;                    // State that belongs these agents and boxes.
    StaticValueKeeper staticValues;



    public SubGoal() {
        // TODO give an initial size
        agents = new TreeSet<>();
        boxes = new ArrayList<>();
        goals = new ArrayList<>();
    }


    public SubGoal(TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals) {

        this.agents = (agents != null) ? agents : new TreeSet<>();
        this.boxes = (boxes != null) ? boxes : new ArrayList<>();
        this.goals = (goals != null) ? goals : new ArrayList<>();

    }

    public SubGoal(ArrayList<TaskByGoal> nonPathBlockingGoals) {
        this.agents = new TreeSet<>();
        this.boxes = new ArrayList<>(8);
        this.goals = new ArrayList<>(8);

        //BitSet bitSet = new BitSet();
        IntOpenHashSet hashSet = new IntOpenHashSet();

        for (TaskByGoal task : nonPathBlockingGoals) {
            this.goals.add(task.goal);
            this.agents.addAll(task.agents());

            for (BoxWithPos b: task.boxes()) {
                if (!hashSet.contains(b.box.hash)) {
                    hashSet.add(b.box.hash);
                    this.boxes.add(b);
                }
            }

        }
    }

    public void updatePlayerPosIfMatched(Char2ObjectOpenHashMap<AgentWithPos> agentNewPos) {
        if (agentNewPos.isEmpty()) return;

        for (AgentWithPos a: this.agents) {
            AgentWithPos newA = agentNewPos.get(a.agent.numChar);
            if (newA != null) {
                a.flatIdx = newA.flatIdx;
            }
        }


    }

    public void updateBoxPosIfMatched(Int2ObjectOpenHashMap<BoxWithPos> boxNewPos) {
        if (boxNewPos.isEmpty()) return;

        for (BoxWithPos b: this.boxes) {
            BoxWithPos newB = boxNewPos.get(b.box.hash);
            if (newB != null) {
                b.flatIdx = newB.flatIdx;
            }
        }
    }
}


class TaskByGoal {
    char letter;
    Goal goal;
    private TreeSet<AgentWithPos> agents;
    private ArrayList<BoxWithPos> boxes;
    // State that belongs these agents and boxes.
    State state;
    StaticValueKeeper staticValues;


    public TaskByGoal(char letter) {
        // TODO give an initial size
        this.letter = letter;
    }

    public TaskByGoal(char letter, Goal goal, TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes) {
        this.letter = letter;
        this.goal = goal;

        if (agents == null) agents = new TreeSet<>();
        if (boxes == null) boxes = new ArrayList<>(0);
        this.agents = agents;
        this.boxes = boxes;
    }


    public void updatePlayerPosIfMatched(Char2ObjectOpenHashMap<AgentWithPos> agentNewPos) {
        if (agentNewPos.isEmpty()) return;

        CharSet charSet = new CharOpenHashSet();
        for (AgentWithPos a : this.agents) {
            charSet.add(a.agent.numChar);
        }

        TreeSet<AgentWithPos> newAgentList = null;
        for (AgentWithPos a: agentNewPos.values()) {
            if (charSet.contains(a.agent.numChar)) {
                if (newAgentList == null) newAgentList = new TreeSet<>();
                newAgentList.add(a);
            }
        }

        if (newAgentList != null) {
            newAgentList.addAll(this.agents);
            this.agents = newAgentList;
        }

    }

    public void updateBoxPosIfMatched(Int2ObjectOpenHashMap<BoxWithPos> boxNewPos) {
        if (boxNewPos.isEmpty()) return;
        ArrayList<BoxWithPos> newBoxes = new ArrayList<>();
        for (BoxWithPos oldB: this.boxes) {
            BoxWithPos newB = boxNewPos.get(oldB.box.hash);
            if (newB != null) {
                newBoxes.add(newB);

            } else newBoxes.add(oldB);
        }

        this.boxes = newBoxes;
    }

    public void setWallsOnPos() {
        for (AgentWithPos agent : agents) {
            staticValues.cells[agent.flatIdx].setWall();
        }
        for (BoxWithPos box: boxes) {
            staticValues.cells[box.flatIdx].setWall();
        }
    }


    public void removeWallsOnPos() {
        for (AgentWithPos agent : agents) {
            staticValues.cells[agent.flatIdx].removeWall();
        }
        for (BoxWithPos box: boxes) {
            staticValues.cells[box.flatIdx].removeWall();
        }
    }

    public TreeSet<AgentWithPos> agents() {
        return agents;
    }

    public ArrayList<BoxWithPos> boxes() {
        return boxes;
    }

    public void addAgent(AgentWithPos agent) {
        if (this.agents == null) {
            this.agents = new TreeSet<>();
        }
        this.agents.add(agent);
    }

    public void addBox(BoxWithPos box) {
        if (this.boxes == null) {
            boxes = new ArrayList<>();
        }
        boxes.add(box);
    }

    @Override
    public String toString() {
        return "TaskByGoal{" +
                "letter=" + letter +
                ", goal=" + goal +
                ", agents=" + agents +
                ", boxes=" + boxes +
                '}';
    }
}






      /*  // Replaces agents with walls
        int[] agentPos = initState.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            cellc[agentPos[i]].setWall();
        }
        // Replaces boxes with walls
        int[] boxPos = initState.boxPos;
        for (int i = 0; i < boxPos.length; i++) {
            cellc[boxPos[i]].setWall();
        }


        for (TaskByGoal task : tasks) {
            // This just to match the constructor parameters
            ArrayList<Goal> goals;
            if (task.goal != null) {
                goals = new ArrayList<>(1);
                goals.add(task.goal);
            }
            else goals = new ArrayList<>(0);

            task.state = new State(task.agents(), task.boxes(), goals, cellc);
            task.staticValues = new StaticValueKeeper();
        }

        ArrayList<TaskByGoal> nonPathBlockingGoals= new ArrayList<>(State.goals.length);
        ArrayList<TaskByGoal> pathBlockingGoals = new ArrayList<>(State.goals.length);

        // The aim: find the independence goals
        for (TaskByGoal task: tasks) {
            task.removeWallsOnPos();
            StaticValueKeeper staticVals = task.staticValues;
            State.setStaticValues(staticVals);
            State curState = task.state;
            int[] regionsIds = regionLabelling.labelRegions(State.cells, Main.numRows, Main.numCols);



            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(curState));
            Action[][] currPlan = GraphSearch.search(curState, frontier);

            if (currPlan == null) {
                // Can not be solved
                tasksThatCannotBeSolved.add(task);
                Print.warn("Goal: " + task.letter + " cannot be solved.");
                continue;
            }

            Print.succeeded("Goal: " + task.letter + " can be solved.");
            //State solvedState = applyPlan(curState, currPlan, staticVals.agents);
            task.setWallsOnPos();
            tasksThatCanBeSolved.add(task);
        }
*/