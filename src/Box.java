package src;

public class Box {
    private Position pos;
    private char name;
    private Color color;

    public Box(Position pos, char name, Color color) {
        this.pos = pos;
        this.name = name;
        this.color = color;
    }

    // Constructor for a dummy position
    public Box(char name, Color color) {
        this.name = name;
        this.color = color;
    }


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
}
