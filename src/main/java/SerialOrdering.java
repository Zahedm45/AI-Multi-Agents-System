import java.util.ArrayList;

public class SerialOrdering {
    State initialState;

    public SerialOrdering(State initialState) {
        this.initialState = initialState;
    }

    public Action[][] search() {
        Agent[] agents = initialState.getAgents();
        ArrayList<Box> boxesWithGoal = new ArrayList<>(Main.numOfTotalGoals);

        for (Goal goal: State.goalsByCoordinate.values()) {
            if (goal.type() == GoalType.box) {


/*                ArrayList<Box> boxes = initialState.getBoxes(goal.);
                for (Box box: boxes) {
                    if (goal.name() != box.getName()) continue;
                }*/
            }

        }

        return null;
    }
}
