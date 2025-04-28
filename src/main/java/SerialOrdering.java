import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.TreeSet;

public class SerialOrdering {
    State initState;
    public static ArrayList<Box> boxesWithoutGoalCell = new ArrayList<>(Main.MAX_NUM_BOXES);
    ArrayList<ColorWisedGoal> colorWisedGoals;
    ArrayList<ApplicableAction[]> jointActions = new ArrayList<>(100);
    int initAgentSize;
    Coordinate coords = new Coordinate(-1, -1); // a dummy coordinates
    ApplicableAction dummyAction = new ApplicableAction(Action.NoOp, coords, coords);



    public SerialOrdering(State initialState) {
        this.initState = initialState;
        colorWisedGoals = new ArrayList<>(this.initState.boxes().length);
        this.initAgentSize = initState.agents().length;
    }


    public ApplicableAction[][] search() {

        StaticValKeeper staticValKeeper = new StaticValKeeper(
                State.goalsByCoords(), State.goalsByName(),
                State.goalsByColor(), State.agentGoals(), State.boxGoals(), State.goals()
        );

        //initState.printState("Original state");

        initColorWisedGoal();
        //State.solvedSubGoalStates = new ArrayList<>(colorWisedGoals.size());
        //State.solvedSubGoalStates.add(initState);


        State.currentWorld = Util.stateDeepCopy(initState);;


        for (ColorWisedGoal currGoal : colorWisedGoals) {
            if (currGoal.agents.size() == 0) continue;
            Print.print("Solving sub goal of color " + currGoal.color);
            State currState = creatSubGoalState(currGoal);
            ZobristHash.init(currState);
            State.addGoals(currState, currGoal.goals);
            State.currentWorld.removeAgentsAndBoxesFromCurrentWorldState(currState.agents(), currState.boxes());
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(currState));
            ApplicableAction[][] currPlan = GraphSearch.search(currState, frontier);
            if (currPlan == null) Assert.fail("Sub goal of color (" + currGoal.color + ") cannot be solved!");
            State solvedState = applyPlan(currState, currPlan);
            //this.initState = solvedState;
            //State.updateCurrentWorld(solvedState);
            State.currentWorld.addAgentsAndBoxesInCurrentWorldState(solvedState.agents(), solvedState.boxes());
            //solvedState.printState("Solved goal of color: " + currGoal.color);
            Assert.succeeded("Solved goal of color: " + currGoal.color);
        }

        //ZobristHash.init(initState);

        // TODO when there is no goal, there is no need solve it

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        return extractPlan(staticValKeeper);
    }


    void initColorWisedGoal() {
        EnumMap<Color, ArrayList<Box>> boxMap = new EnumMap<>(Color.class);
        Box[] boxes = initState.boxes();
        for (int i = 0; i < boxes.length; i++) {
            Box box = boxes[i];
            boxMap.computeIfAbsent(box.color(), k -> new ArrayList<>(8)).add(new Box(box));
        }


        EnumMap<Color, TreeSet<Agent>> agentMap = new EnumMap<>(Color.class);
        Agent[] agents = initState.agents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            agentMap.computeIfAbsent(agent.color(), k -> new TreeSet<>()).add(new Agent(agent));
        }

        for (Color color : Color.values()) {
            TreeSet<Agent> agentsToAdd = agentMap.get(color);
            if (agentsToAdd == null || agentsToAdd.isEmpty()) {
                continue;
            }
            ArrayList<Box> boxesToAdd = boxMap.get(color);
            ArrayList<Goal> goals = State.goals(color);
            colorWisedGoals.add(new ColorWisedGoal(color, agentsToAdd, boxesToAdd, goals));
        }

    }


    State creatSubGoalState(ColorWisedGoal subGoal) {
        Cell[][] oldCells = initState.cells();
        Cell[][] newCells = new Cell[oldCells.length][];
        ArrayList<Coordinate> walls = new ArrayList<>(Main.numOfWalls);

        for (int row = 0; row < oldCells.length; row++) {
            newCells[row] = new Cell[oldCells[row].length];
            for (int col = 0; col < oldCells[row].length; col++) {
                Cell oldCell = oldCells[row][col];
                newCells[row][col] = new Cell(oldCell.coords());
                if (oldCell.isWall()) {
                    walls.add(oldCell.coords());
                }
            }
        }

        for (Goal goal: subGoal.goals) {
            newCells[goal.row()][goal.col()].setGoal(goal.type());
        }

        return new State(newCells, subGoal.agents, subGoal.boxes, walls);
    }




    State applyPlan(State state, ApplicableAction[][] plan) {
        for (int i = 0; i < plan.length; i++) {
            ApplicableAction[] currPlane = plan[i];
            state = new State(state, currPlane);

            // Add to jointActions
            ApplicableAction[] joinActionToAdd = new ApplicableAction[initAgentSize];;
            for (int j = 0; j < currPlane.length; j++) {
                int agentNum = state.agents()[j].number();
                joinActionToAdd[agentNum] = currPlane[j];
            }

            for (int j = 0; j < initAgentSize; j++) {
                if (joinActionToAdd[j] == null) {
                    joinActionToAdd[j] = dummyAction;
                }
            }
            jointActions.add(joinActionToAdd);
        }

        return state;
    }

    ApplicableAction[][] extractPlan(StaticValKeeper initValues) {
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


        State finalState = initState;
        State.addStaticValues(initValues, initState);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }

        initState = finalState;
        return plan;
    }

    /*void addToSet(State state) {

        Agent[] agents = state.getAgents();
        for (int i = 0; i < agents.length; i++) {
            Agent agent = agents[i];
            //State.sets[agent.row()][agent.col()].add(state.g());
            State.sets[agent.row()][agent.col()].add(state.g() + 1);
        }


        HashMap<Color, ArrayList<Box>> boxesByColor = state.getAllBoxesByColor();
        for (ArrayList<Box> boxes : boxesByColor.values()) {
            for (Box box: boxes) {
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
    final TreeSet<Agent> agents;
    final ArrayList<Box> boxes;
    final ArrayList<Goal> goals;

    public ColorWisedGoal(Color color) {
        this.color = color;
        // TODO give an initial size
        agents = new TreeSet<>();
        boxes = new ArrayList<>();
        goals = new ArrayList<>();
    }

    /***
     *
     * @param color
     * @param agents Each agent must a new instance of Agent
     * @param boxes Each box must a new instance of Box
     * @param goals
     */
    public ColorWisedGoal(Color color, TreeSet<Agent> agents, ArrayList<Box> boxes, ArrayList<Goal> goals) {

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

    public void addAgent(Agent agent) {
        this.agents.add(agent);
    }

    /***
     * Equal contents check.
     * @param goal1
     * @return
     */
    public boolean containsGoal(Goal goal1) {
        for (Goal goal2 : goals) {
            if (goal2.equals(goal1)) return true;
        }
        return false;
    }

    /***
     * Equal check.
     * @param agent
     * @return
     */
    public boolean containsAgent(Agent agent) {
        for (Agent agent2: agents) {
            if (agent2.equals(agent)) return true;
        }
        return false;
    }

    public boolean containsBox(Box b) {
        for (Box box: boxes) {
            if (box.equals(b)) return true;
        }
        return false;
    }

}
