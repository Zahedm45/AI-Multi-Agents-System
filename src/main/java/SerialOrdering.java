import java.util.ArrayList;
import java.util.HashMap;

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

        for (ColorWisedGoals currGoal: colorWisedGoals) {
            for (Agent currAgent : currGoal.agents) {




            }
        }



        return null;
    }

    void initColorWisedBoxes() {
        Agent[] agents = state.getAgents();
        HashMap<Color, ArrayList<Box>> map = state.getAllBoxesByColor();

        map.forEach((color, boxes) -> {
            ArrayList<Agent> agentsToAdd = new ArrayList<>(8);

            for (int i = 0; i < agents.length; i++) {
                if (agents[i].color() == color) {
                    agentsToAdd.add(agents[i]);
                }
            }

            // Find the boxes that have no goal cells
            for (Box box: boxes) {
                if (State.getGoals(box.getName()) == null) {
                    SerialOrdering.boxesWithoutGoalCell.add(box);
                }
            }
            colorWisedGoals.add(new ColorWisedGoals(color, agentsToAdd, boxes));
        });
        System.out.println();
    }
}


class ColorWisedGoals {
    Color color;
    ArrayList<Agent> agents;
    ArrayList<Box> boxes;

    public ColorWisedGoals(Color color) {
        this.color = color;
        // TODO give an initial size
        agents = new ArrayList<>();
        boxes = new ArrayList<>();
    }

    public ColorWisedGoals(Color color, ArrayList<Agent> agents, ArrayList<Box> boxes) {
        this.color = color;
        this.agents = agents;
        this.boxes = boxes;
    }

    public void addAgent(Agent agent) {
        this.agents.add(agent);
    }
}