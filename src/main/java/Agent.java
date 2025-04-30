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
        //this.coordinate = agent.coordinate;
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

/*
    public void setCoords(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

*//*    public void setNumber(char number) {
        this.number = number;
    }*//*

    public int number() {
        return number;
    }

    public char getNumberChar() {
        return (char) (number + '0');
    }


    public Coordinate coords() {
        return coordinate;
    }

    public int row() {
        return coordinate.row();
    }

    public int col() {
        return coordinate.col();
    }

*//*    public char getNameId() {
        return number;
    }*//*

    public Color color() {
        return color;
    }

    @Override
    public int hashCode() {
        int prime = 11;
        int result = prime * coordinate.hashCode();
        result = prime * result + number;
        result = prime * result + color.hashCode();
        return  result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Agent agent = (Agent) obj;
        return number == agent.number &&
                color == agent.color &&
                coordinate == agent.coordinate;
    }


    @Override
    public String toString() {
        return "Agent{" +
                "number=" + number +
                ", color=" + color +
                ", coordinate=" + coordinate +
                '}';
    }*/
}


class AgentWithPos implements Comparable<AgentWithPos> {
    final Agent agent;
    final int flatIdx;

    public AgentWithPos(Agent agent, int flatIdx) {
        this.agent = agent;
        this.flatIdx = flatIdx;
    }



    @Override
    public int compareTo(AgentWithPos other) {
        int cmp = Integer.compare(this.agent.number, other.agent.number);
        if (cmp != 0) return cmp;
        Assert.fail("Adding two agents with the same number.");
        return Integer.compare(this.flatIdx, other.flatIdx);
    }


}