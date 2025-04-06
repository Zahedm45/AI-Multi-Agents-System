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

    // Constructor for a dummy position
/*
    public Agent(char name, Color color) {
        this.pos = Util.DUMMY_POS;
        this.name = name;
        this.color = color;
    }
*/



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

    public Color getColor() {
        return color;
    }
}
