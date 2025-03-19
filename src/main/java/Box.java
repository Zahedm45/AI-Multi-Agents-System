public class Box {
    private Position pos;
    private char name;
    private Color color;
    /* ID is the starting position of the box in the init state, which is retruned by Position.toStr() method.
    */
    private final String id;

    public Box(Position pos, char name, Color color, String id) {
        this.pos = pos;
        this.name = name;
        this.color = color;
        this.id = id;
    }

    // Constructor for a dummy position
/*    public Box(char name, Color color) {
        this.name = name;
        this.color = color;
    }*/

    public void setPos(Position pos) {
        this.pos = pos;
    }

    public void setName(char name) {
        this.name = name;
    }

    public void setColor(Color color) {
        this.color = color;
    }


    public Position getPos() {
        return pos;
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
