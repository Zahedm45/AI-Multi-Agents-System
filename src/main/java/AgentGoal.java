

public class AgentGoal extends Agent {
    private boolean isCompleted = false;
    private final String id;

    public AgentGoal(Position pos, char name, Color color) {
        super(pos, name, color);
        this.id = Position.toStr(pos);
    }

/*    public AgentGoal(char name, Color color) {
        super(name, color);
    }*/

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public String getId() {
        return id;
    }
}
