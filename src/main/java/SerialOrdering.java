import java.util.ArrayList;
import java.util.HashMap;
import java.util.TreeSet;

public class SerialOrdering {
    State state;
    public static ArrayList<Box> boxesWithoutGoalCell = new ArrayList<>(Main.MAX_NUM_BOXES);
    ArrayList<ColorWisedGoals> colorWisedGoals;
    Frontier frontier;

    public SerialOrdering(State initialState, Frontier frontier) {
        this.state = initialState;
        this.frontier = frontier;
        colorWisedGoals = new ArrayList<>(this.state.getAllBoxesByColor().size());
    }

    public ApplicableAction[][] search() {
        state.printState("Serial Ordering");
        initColorWisedBoxes();


        StaticValKeeper staticValKeeper = new StaticValKeeper(State.getGoalsByCoords(), State.getGoalByName(),
                State.goalsByColor(), State.agentGoals(), State.boxGoals(), State.goals());


        state.printState("SO");
        ColorWisedGoals subGoal1 = colorWisedGoals.get(0);
        State state1 = creatSubGoalState(subGoal1);
        state1.printState("SO");






        return null;
    }

    State creatSubGoalState(ColorWisedGoals subGoal) {
        Cell[][] cells = state.getCells();
        Cell[][] newCells = new Cell[cells.length][];
        ArrayList<Coordinate> walls = new ArrayList<>(Main.numOfWalls);

        for (int row = 0; row < cells.length; row++) {
            newCells[row] = new Cell[cells[row].length];
            for (int col = 0; col < cells[row].length; col++) {
                Cell cell = cells[row][col];
                newCells[row][col] = new Cell(cell.coords());
                if (cell.isWall()) {
                    //newCell.setWall();
                    walls.add(cell.coords());
                }
            }
        }

        return new State(newCells, subGoal.agents, subGoal.boxes, walls, subGoal.goals);

    }

    void initColorWisedBoxes() {
        Agent[] agents = state.getAgents();
        HashMap<Color, ArrayList<Box>> map = state.getAllBoxesByColor();

        map.forEach((color, boxes) -> {
            TreeSet<Agent> agentsToAdd = new TreeSet<>();

            for (int i = 0; i < agents.length; i++) {
                if (agents[i].color() == color) {
                    agentsToAdd.add(agents[i]);
                }
            }

            // Find the boxes that have no goal cells
            for (Box box: boxes) {
                if (State.getGoals(box.name()) == null) {
                    SerialOrdering.boxesWithoutGoalCell.add(box);
                }
            }
            ArrayList<Goal> goals = State.goals(color);
            colorWisedGoals.add(new ColorWisedGoals(color, agentsToAdd, boxes, goals));
        });
        System.out.println();
    }


    void initColorWisedBoxes2() {
        Agent[] agents = state.getAgents();
        HashMap<Color, ArrayList<Box>> boxMap = state.getAllBoxesByColor();
        Goal[] agentGoals = State.agentGoals();
        Goal[] boxGoals = State.boxGoals();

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
        this.color = color;
        this.agents = agents;
        this.boxes = boxes;
        this.goals = goals;
    }

    public void addAgent(Agent agent) {
        this.agents.add(agent);
    }
}






/*                // TODO use sets for comparison for better performance
                Agent agent1 = cell.getAgent();
                if (agent1 != null) {
                    for (Agent agent2: subGoal1.agents) {
                        if (agent1 == agent2) {
                            Agent agentToAdd = new Agent(agent1.coords(), agent1.number(), agent1.color());
                            newCell.setAgent(agentToAdd);
                            break;
                        }
                    }
                    continue;
                }

                Box box1 = cell.getBox();
                if (box1 != null) {
                    for (Box box2 : subGoal1.boxes) {
                        if (box1 == box2) {
                            Box boxToAdd = new Box(box1.coords(), box1.name(), box1.color());
                            newCell.setBox(boxToAdd);
                            break;
                        }
                    }
                }*/