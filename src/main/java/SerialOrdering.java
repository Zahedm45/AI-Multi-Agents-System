import java.util.ArrayList;
import java.util.EnumMap;
import java.util.TreeSet;

public class SerialOrdering {
    State initState;
    int initAgentSize;
    ArrayList<ColorWisedGoal> colorWisedGoals;
    ArrayList<Action[]> jointActions = new ArrayList<>(200);
    static EnumMap<Color, ArrayList<Goal>> goalByColor;


    public SerialOrdering(State initialState) {
        this.initState = initialState;
        colorWisedGoals = new ArrayList<>(Color.values().length);
        this.initAgentSize = initState.agentPos.length;
    }


    public Action[][] search() {
        StaticValueKeeper initStaticValues = new StaticValueKeeper();
        initColorWisedGoal();
        State.initCurrentWorld(initState.agentPos, initState.boxPos, State.agents, State.boxes, State.cells);

        Cell[] cells = State.cells;
        Cell[] cellsWithoutGoals = new Cell[cells.length];
        for (int i = 0; i < cellsWithoutGoals.length; i++) {
            cellsWithoutGoals[i] = new Cell(cells[i].wall, null);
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
            State.addAgentsBoxesFromCurrentWord(solvedState.agentPos, staticVals.agents, solvedState.boxPos, staticVals.boxes);
        }



        return extractPlan(initStaticValues);


      /*  for (ColorWisedGoal currGoal : colorWisedGoals) {

            Print.print("Solving sub goal of color " + currGoal.color);
            StateToReplace currStateToReplace = creatSubGoalState(currGoal);
            ZobristHash.init(currStateToReplace);
            StateToReplace.addGoals(currStateToReplace, currGoal.goals);
            StateToReplace.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(currStateToReplace.agents(), currStateToReplace.boxes());
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(currStateToReplace));
            ApplicableAction[][] currPlan = GraphSearch.search(currStateToReplace, frontier);
            if (currPlan == null) Assert.fail("Sub goal of color (" + currGoal.color + ") cannot be solved!");
            StateToReplace solvedStateToReplace = applyPlan(currStateToReplace, currPlan);
            //this.initState = solvedState;
            //State.updateCurrentWorld(solvedState);
            StateToReplace.currentWorld.addAgentsAndBoxesInCurrentWorldState(solvedStateToReplace.agents(), solvedStateToReplace.boxes());
            //solvedState.printState("Solved goal of color: " + currGoal.color);
            Assert.succeeded("Solved goal of color: " + currGoal.color);
        }
*/

        // TODO when there is no goal, there is no need solve it

        //Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        //return extractPlan(staticValKeeper);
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


   /* State creatSubGoalState(ColorWisedGoal subGoal, Cell[] cells) {


        for (int row = 0; row < oldCellToReplaces.length; row++) {
            newCellToReplaces[row] = new CellToReplace[oldCellToReplaces[row].length];
            for (int col = 0; col < oldCellToReplaces[row].length; col++) {
                CellToReplace oldCellToReplace = oldCellToReplaces[row][col];
                newCellToReplaces[row][col] = new CellToReplace(oldCellToReplace.coords());
                if (oldCellToReplace.isWall()) {
                    walls.add(oldCellToReplace.coords());
                }
            }
        }

        for (Goal goal : subGoal.goals) {
            newCellToReplaces[goal.row()][goal.col()].setGoal(goal.type());
        }

        return new StateToReplace(newCellToReplaces, subGoal.agents, subGoal.boxes, walls);
    }*/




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

/*            for (int j = 0; j < initAgentSize; j++) {
                if (joinActionToAdd[j] == null) {
                    joinActionToAdd[j] = Action.NoOp;
                }
            }*/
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

/*        // TODO remove it
        for (int i = 0; i < jointActions.size(); i++) {
            ApplicableAction[] ja = jointActions.get(i);
            for (int j = 0; j < initAgentSize; j++) {
                if (ja[j] == null) {
                    Assert.fail("");
                }
            }
        }*/


        State finalState = initState;
        State.setStaticValues(initValues);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        initState = finalState;
        return plan;
    }






/*    ApplicableAction[][] extractPlan2(StaticValueKeeper initValues) {



        ApplicableAction[][] plan = new ApplicableAction[jointActions.size()][];
        for (int i = 0; i < jointActions.size(); i++) {
            ApplicableAction[] jointAction = jointActions.get(i);
            for (int j = 0; j < initAgentSize; j++) {
                if (jointAction[j] == null) {
                    jointAction[j] = new ApplicableAction(Action.NoOp, coords, coords);
                }
            }
            plan[i] = jointAction;
        }

        // TODO remove it
        for (int i = 0; i < jointActions.size(); i++) {
            ApplicableAction[] ja = jointActions.get(i);
            for (int j = 0; j < initAgentSize; j++) {
                if (ja[j] == null) {
                    Assert.fail("");
                }
            }
        }


        StateToReplace finalStateToReplace = initState;
        StateToReplace.addStaticValues(initValues, initState);

        for (int i = 0; i < plan.length; i++) {
            finalStateToReplace = new StateToReplace(finalStateToReplace, plan[i]);
        }

        initState = finalStateToReplace;
        return plan;
    }

    void addToSet(State state) {

        Agent[] agents = state.getAgents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            //State.sets[agent.row()][agent.col()].add(state.g());
            State.sets[agent.row()][agent.col()].add(state.g() + 1);
        }


        HashMap<Color, ArrayList<Box>> boxesByColor = state.getAllBoxesByColor();
        for (ArrayList<Box> boxes : boxesByColor.values()) {
            for (Box box : boxes) {
                State.sets[box.row()][box.col()].add(state.g());
            }
        }
    }*/


    ColorWisedGoal getSubGoal(Color color) {
        for (ColorWisedGoal colorWisedGoal : colorWisedGoals) {
            if (color == colorWisedGoal.color) return colorWisedGoal;
        }
        return null;
    }

}


class ColorWisedGoal {
    final Color color;
    final TreeSet<AgentWithPos> agents;
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;
    State state;                    // State that belongs these agents and boxes.
    StaticValueKeeper staticValues;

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

 /*   public void addAgent(Agent agent) {
        this.agents.add(agent);
    }
*/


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
