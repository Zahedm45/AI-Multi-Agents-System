import java.util.ArrayList;
import java.util.HashMap;

public class SerialOrdering {
    State initS;
    public static ArrayList<Box> boxesWithoutGoalCell = new ArrayList<>(Main.MAX_NUM_BOXES);

    public SerialOrdering(State initialState) {
        this.initS = initialState;
    }

    public Action[][] search() {
        initS.printState();

        Agent[] agents = initS.getAgents();
        HashMap<Color, ArrayList<Box>> allBoxesByColor = initS.getAllBoxesByColor();
        ArrayList<ColorWisedGoals> colorWisedGoals = new ArrayList<>(allBoxesByColor.size());

        allBoxesByColor.forEach((color, boxes) -> {
            ArrayList<Agent> agentsToAdd = new ArrayList<>(8);
            for (int i = 0; i < agents.length; i++) {
                if (agents[i].color() == color) {
                    agentsToAdd.add(agents[i]);
                }
            }

            // Find the boxes that have no goal cells
            for (Box box: boxes) {
                Goal goal = State.getGoal(box.getName());
                if (goal == null) {
                    SerialOrdering.boxesWithoutGoalCell.add(box);
                }
            }
            colorWisedGoals.add(new ColorWisedGoals(color, agentsToAdd, boxes));
        });


        return null;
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