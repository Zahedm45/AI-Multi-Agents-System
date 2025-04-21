
enum GoalType {
    non,   // non means the cell is not a goal cell
    agent,
    box,
}

public class Goal {

    private final Coordinate coordinate;
    private final char name;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    private final GoalType type;

    //private boolean isCompleted = false;

    public Goal(Coordinate coordinate, char name, GoalType type) {
        this.coordinate = coordinate;
        this.name = name;
        this.type = type;
    }

    public Goal(Goal goal) {
        this.coordinate = goal.coordinate;
        this.name = goal.name;
        this.type = goal.type;
    }


    public Coordinate coords() {
        return coordinate;
    }

    public GoalType type() {
        return type;
    }

    public char name() {
        return name;
    }

    @Override
    public String toString() {
        return "Goal{" +
                "name=" + name +
                ", type=" + type +
                ", coordinate=" + coordinate +
                '}';
    }
}
