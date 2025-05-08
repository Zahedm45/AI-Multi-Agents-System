public class Agent implements Comparable<Agent> {
    //private Coordinate coordinate;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    final int number;
    final int ROW;
    final int COL;
    final Color color;
    final char numChar;

    public Agent(int number, Color color, int row, int col) {
        this.number = number;
        this.color = color;
        this.ROW = row;
        this.COL = col;
        this.numChar = Util.intToChar(number);
    }

    // This is for deep-copy
    public Agent(Agent agent) {
        this.number = agent.number;
        this.color = agent.color;
        this.ROW = agent.ROW;
        this.COL = agent.COL;
        this.numChar = agent.numChar;
    }

    @Override
    public int compareTo(Agent other) {
        return Integer.compare(this.number, other.number);
    }

    @Override
    public String toString() {
        return "Agent{" +
                "number=" + number +
                ", color=" + color +
                '}';
    }
}


class AgentWithPos implements Comparable<AgentWithPos> {
    final Agent agent;
    int flatIdx;


    public AgentWithPos(Agent agent, int flatIdx) {
        this.agent = agent;
        this.flatIdx = flatIdx;
    }

    // For sorting
    @Override
    public int compareTo(AgentWithPos other) {
        return Integer.compare(this.agent.number, other.agent.number);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AgentWithPos that = (AgentWithPos) o;
        return this.agent.number == that.agent.number;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(agent.number);
    }


    @Override
    public String toString() {
        return "{" + agent + ", flatIdx=" + flatIdx + '}';
    }
}