public class Agent {
    private Coordinate coordinate;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    private char name;
    private Color color;

    public Agent(Coordinate coords, char name, Color color) {
        this.coordinate = coords;
        this.name = name;
        this.color = color;
    }

    // This is for deep-copy
    public Agent(Agent agent) {
        this.coordinate = agent.coordinate;
        this.name = agent.name;
        this.color = agent.color;
    }



    public void setCoords(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    public void setName(char name) {
        this.name = name;
    }

    public void setColor(Color color) {
        this.color = color;
    }


    public Coordinate getCoords() {
        return coordinate;
    }

    public int row() {
        return coordinate.row();
    }

    public int col() {
        return coordinate.col();
    }

    public char getNameId() {
        return name;
    }

    public Color color() {
        return color;
    }

    @Override
    public int hashCode() {
        int prime = 11;
        int result = prime * coordinate.hashCode();
        result = prime * result + name;
        result = prime * result + color.hashCode();
        return  result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Agent agent = (Agent) obj;
        return name == agent.name &&
                color == agent.color &&
                coordinate.equals(agent.coordinate);
    }
}
