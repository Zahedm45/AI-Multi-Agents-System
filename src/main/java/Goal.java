public class Goal {

    private final Position pos;
    private final char name;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    private final GoalType type;

    //private boolean isCompleted = false;

    public Goal(Position pos, char name, GoalType type) {
        this.pos = pos;
        this.name = name;
        this.type = type;
    }


    public Position pos() {
        return pos;
    }

    public GoalType type() {
        return type;
    }

    public char name() {
        return name;
    }

}
