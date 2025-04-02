public abstract class Goal {
    private final String id;
    private final Position pos;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    private final char name;
    private boolean isCompleted = false;

    public Goal(Position pos, char name) {
        this.id = Position.posAsStr(pos);
        this.pos = pos;
        this.name = name;
    }


    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public String getId() {
        return id;
    }

    public Position getPos() {
        return pos;
    }

    public char getName() {
        return name;
    }
}
