public class Box {
    private Coordinate coordinate;
    private char name;
    private Color color;
    /* ID is the starting position of the box in the init state, which is retruned by Position.toStr() method.
    */
    private final String id;

    public Box(Coordinate coords, char name, Color color, String id) {
        this.coordinate = coords;
        this.name = name;
        this.color = color;
        this.id = id;
    }

    // Constructor for a dummy position
/*    public Box(char name, Color color) {
        this.name = name;
        this.color = color;
    }*/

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

    public char getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public String getId() {
        return id;
    }
}
