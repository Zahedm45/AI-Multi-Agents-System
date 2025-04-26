import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

public class SerialOrdering {
    State initState;
    public static ArrayList<Box> boxesWithoutGoalCell = new ArrayList<>(Main.MAX_NUM_BOXES);
    ArrayList<ColorWisedGoals> colorWisedGoals;
    //Frontier frontier;
    ArrayList<ApplicableAction[]> jointActions = new ArrayList<>(100);
    int initAgentSize;
    Coordinate coords = new Coordinate(-1, -1); // a dummy coordinates

    public SerialOrdering(State initialState, Frontier frontier) {
        this.initState = initialState;
        //this.frontier = frontier;
        colorWisedGoals = new ArrayList<>(this.initState.getAllBoxesByColor().size());
        this.initAgentSize = initState.getAgents().length;
    }

    public ApplicableAction[][] search() {



        State.initializeSets(initState.getCells());

        StaticValKeeper staticValKeeper = new StaticValKeeper(State.getGoalsByCoords(), State.getGoalByName(),
                State.goalsByColor(), State.agentGoals(), State.boxGoals(), State.goals());
        initState.printState("Original");

        for (Agent a : initState.getAgents()) {
            State.sets[a.row()][a.col()].add(1);
        }
        for (ArrayList<Box> list : initState.getAllBoxesByColor().values()) {
            for (Box b : list) {
                State.sets[b.row()][b.col()].add(1);
            }
        }

        IntOpenHashSet[][] sets = State.sets;

        initColorWisedGoal();
        State.solvedSubGoalStates = new ArrayList<>(colorWisedGoals.size());


        for (ColorWisedGoals currSubGoal : colorWisedGoals) {
            //if (currSubGoal.goals )
            State currSubGoalState = creatSubGoalState(currSubGoal);
            Frontier frontier = new FrontierBestFirst(new HeuristicAStar(currSubGoalState));
            ApplicableAction[][] currSubGoalPlan = GraphSearch.search(currSubGoalState, frontier);
            if (currSubGoalPlan == null) {
                Assert.fail("Sub goal of color " + currSubGoal.color + " cannot be solved!");
            }

            IntOpenHashSet[][] set1 = State.sets;
            State currSolvedState = applyPlan(currSubGoalState, currSubGoalPlan);
            State.solvedSubGoalStates.add(currSolvedState);
            IntOpenHashSet[][] set2 = State.sets;
            currSolvedState.printState("Sub goal color: " + currSubGoal.color );
        }





        ApplicableAction[][] plan = new ApplicableAction[jointActions.size()][];
        for (int i = 0; i < jointActions.size(); i++) {
            ApplicableAction[] jointAction = jointActions.get(i);
            for (int j = 0; j < initAgentSize ; j++) {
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
        State.addStaticValues(staticValKeeper);

        for (int i = 0; i < plan.length; i++) {
            finalState = new State(finalState, plan[i]);
        }
        finalState.printState("Final state");


        // TODO when there is no goal, there is no need solve it




        return plan;
    }

    State creatSubGoalState(ColorWisedGoals subGoal) {
        Cell[][] oldCells = initState.getCells();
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

        return new State(newCells, subGoal.agents, subGoal.boxes, walls, subGoal.goals);

    }

    void initColorWisedGoal() {
        Agent[] agents = initState.getAgents();
        HashMap<Color, ArrayList<Box>> map = initState.getAllBoxesByColor();

        for (Color color: Color.values()) {
            ArrayList<Box> boxes = map.get(color);
            TreeSet<Agent> agentsToAdd = new TreeSet<>();
            for (int i = 0; i < agents.length; i++) {
                if (agents[i].color() == color) {
                    agentsToAdd.add(agents[i]);
                }
            }
            if (boxes == null && agentsToAdd.isEmpty()) {
                continue;
            }
            ArrayList<Goal> goals = State.goals(color);
            colorWisedGoals.add(new ColorWisedGoals(color, agentsToAdd, boxes, goals));
        }

    }


    State applyPlan(State s, ApplicableAction[][] plan) {
        State updatedState = s;
        for (int i = 0; i < plan.length; i++) {
            ApplicableAction[] joinActionToAdd;

            if (i >= jointActions.size()) {
                joinActionToAdd = new ApplicableAction[initAgentSize];
                jointActions.add(joinActionToAdd);

            } else {
                joinActionToAdd = jointActions.get(i);
            }

            ApplicableAction[] currPlane = plan[i];
            updatedState = new State(updatedState, currPlane);

            for (int j = 0; j < currPlane.length; j++) {
                ApplicableAction currAction = currPlane[j];
                int agentNumber = updatedState.getAgents()[j].number();
                if (joinActionToAdd[agentNumber] != null) {
                    updatedState.printState("State color: ");
                    Assert.fail("Action: " );
                }
                joinActionToAdd[agentNumber] = currAction;
            }

            addToSet(updatedState);

        }



        return updatedState;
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
}


class ColorWisedGoals {
    final Color color;
    final TreeSet<Agent> agents;
    final ArrayList<Box> boxes;
    final ArrayList<Goal> goals;

    public ColorWisedGoals(Color color) {
        this.color = color;
        // TODO give an initial size
        agents = new TreeSet<>();
        boxes = new ArrayList<>();
        goals = new ArrayList<>();
    }

    public ColorWisedGoals(Color color, TreeSet<Agent> agents, ArrayList<Box> boxes, ArrayList<Goal> goals) {

        if(Main.DEBUG) {
            if (agents == null || boxes == null || goals == null) {
                //Assert.fail("Boxes, agents, or goals is null for color " + color);
                System.err.println("Boxes, agents, or goals is null for color " + color);
            }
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
}
