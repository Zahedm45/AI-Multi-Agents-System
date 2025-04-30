/*
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.TreeSet;

public class SerialOrdering {
    State initState;
    int initAgentSize;
    ArrayList<ColorWisedGoal> colorWisedGoals;
    ArrayList<ApplicableAction[]> jointActions = new ArrayList<>(100);
    Coordinate coords = new Coordinate(-1, -1); // a dummy coordinates
    ApplicableAction dummyAction = new ApplicableAction(Action.NoOp, coords, coords);
    static EnumMap<Color, ArrayList<Goal>> goalByColor;




    public SerialOrdering(State initialState) {
        this.initState = initialState;
        colorWisedGoals = new ArrayList<>(Color.values().length);
        this.initAgentSize = initState.agentPos.length;
    }


    public ApplicableAction[][] search() {
        StaticValueKeeper initStaticValues = new StaticValueKeeper();


        initColorWisedGoal();
        //State.solvedSubGoalStates = new ArrayList<>(colorWisedGoals.size());
        //State.solvedSubGoalStates.add(initState);


        StateToReplace.currentWorld = Util.stateDeepCopy(initState);;


        for (ColorWisedGoal currGoal : colorWisedGoals) {
            if (currGoal.agents.size() == 0) continue;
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

        //ZobristHash.init(initState);

        // TODO when there is no goal, there is no need solve it

        Print.printSearchStatus(GraphSearch.totalExpended, GraphSearch.totalFrontier);
        return extractPlan(staticValKeeper);
    }


    void initColorWisedGoal() {
        EnumMap<Color, ArrayList<Goal>> goalByColor = new EnumMap<>(Color.class);
        Goal[] goals = State.goals;
        for (int i = 0; i < goals.length; i++) {
            for (int j = 0; j < ; j++) {

            }
        }




        EnumMap<Color, ArrayList<BoxWithPos>> boxMap = new EnumMap<>(Color.class);
        int[] boxPos = initState.boxPos;
        for (int i = 0; i < boxPos.length; i++) {
            int flatIdx = boxPos[i];
            Box box = State.boxes[i];
            BoxWithPos boxWithPos = new BoxWithPos(box, flatIdx);
            boxMap.computeIfAbsent(box.color, k -> new ArrayList<>(8)).add(boxWithPos);
        }

        EnumMap<Color, TreeSet<AgentWithPos>> agentMap = new EnumMap<>(Color.class);
        int[] agentPos = initState.agentPos;
        for (int i = 0; i < agentPos.length; i++) {
            int flatIdx = agentPos[i];
            Agent agent = State.agents[i];
            agentMap.computeIfAbsent(agent.color, k -> new TreeSet<>()).add(new AgentWithPos(agent, flatIdx));
        }


        for (Color color: Color.values()) {
            TreeSet<AgentWithPos> agents = agentMap.get(color);
            if (agents == null || agents.isEmpty()) {
                continue;
            }
            ArrayList<BoxWithPos> boxesToAdd = boxMap.get(color);
            ArrayList<Goal> goals = StateToReplace.goals(color);

        }


        for (Color color : Color.values()) {
            TreeSet<Agent> agentsToAdd = agentMap.get(color);
            if (agentsToAdd == null || agentsToAdd.isEmpty()) {
                continue;
            }
            ArrayList<Box> boxesToAdd = boxMap.get(color);
            ArrayList<Goal> goals = StateToReplace.goals(color);
            colorWisedGoals.add(new ColorWisedGoal(color, agentsToAdd, boxesToAdd, goals));
        }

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
            ArrayList<Goal> goals = StateToReplace.goals(color);
            colorWisedGoals.add(new ColorWisedGoal(color, agentsToAdd, boxesToAdd, goals));
        }

    }


    StateToReplace creatSubGoalState(ColorWisedGoal subGoal) {
        CellToReplace[][] oldCellToReplaces = initState.cellToReplaces();
        CellToReplace[][] newCellToReplaces = new CellToReplace[oldCellToReplaces.length][];
        ArrayList<Coordinate> walls = new ArrayList<>(Main.numOfWalls);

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

        for (Goal goal: subGoal.goals) {
            newCellToReplaces[goal.row()][goal.col()].setGoal(goal.type());
        }

        return new StateToReplace(newCellToReplaces, subGoal.agents, subGoal.boxes, walls);
    }




    StateToReplace applyPlan(StateToReplace stateToReplace, ApplicableAction[][] plan) {
        for (int i = 0; i < plan.length; i++) {
            ApplicableAction[] currPlane = plan[i];
            stateToReplace = new StateToReplace(stateToReplace, currPlane);

            // Add to jointActions
            ApplicableAction[] joinActionToAdd = new ApplicableAction[initAgentSize];;
            for (int j = 0; j < currPlane.length; j++) {
                int agentNum = stateToReplace.agents()[j].number();
                joinActionToAdd[agentNum] = currPlane[j];
            }

            for (int j = 0; j < initAgentSize; j++) {
                if (joinActionToAdd[j] == null) {
                    joinActionToAdd[j] = dummyAction;
                }
            }
            jointActions.add(joinActionToAdd);
        }

        return stateToReplace;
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
            for (Box box: boxes) {
                State.sets[box.row()][box.col()].add(state.g());
            }
        }
    }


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
    final ArrayList<BoxWithPos> boxes;
    final ArrayList<Goal> goals;

    public ColorWisedGoal(Color color) {
        this.color = color;
        // TODO give an initial size
        agents = new TreeSet<>();
        boxes = new ArrayList<>();
        goals = new ArrayList<>();
    }


    public ColorWisedGoal(Color color, TreeSet<Agent> agents, ArrayList<BoxWithPos> boxes, ArrayList<Goal> goals) {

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



    public boolean containsGoal(Goal goal1) {
        for (Goal goal2 : goals) {
            if (goal2.equals(goal1)) return true;
        }
        return false;
    }


    public boolean containsAgent(Agent agent) {
        for (Agent agent2: agents) {
            if (agent2.equals(agent)) return true;
        }
        return false;
    }

    public boolean containsBox(BoxWithPos b) {
        for (BoxWithPos box: boxes) {
            if (box.equals(b)) return true;
        }
        return false;
    }

}
*/
