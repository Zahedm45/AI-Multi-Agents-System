public class Agent implements Comparable<Agent> {
    private Coordinate coordinate;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    private final int number;
    private final Color color;

    public Agent(Coordinate coords, int number, Color color) {
        this.coordinate = coords;
        this.number = number;
        this.color = color;
    }

    // This is for deep-copy
    public Agent(Agent agent) {
        this.coordinate = agent.coordinate;
        this.number = agent.number;
        this.color = agent.color;
    }

    @Override
    public int compareTo(Agent other) {
        return Integer.compare(this.number, other.number);
    }


    public void setCoords(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

/*    public void setNumber(char number) {
        this.number = number;
    }*/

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

/*    public char getNameId() {
        return number;
    }*/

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
                coordinate.equals(agent.coordinate);
    }


    @Override
    public String toString() {
        return "Agent{" +
                "number=" + number +
                ", color=" + color +
                ", coordinate=" + coordinate +
                '}';
    }
}
