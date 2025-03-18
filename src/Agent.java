package src;

public class Agent {
    private Position pos;
    private String name;
    private Color color;

    public Agent(Position pos, String name, Color color) {
        this.pos = pos;
        this.name = name;
        this.color = color;
    }

    public void setPos(Position pos) {
        this.pos = pos;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setColor(Color color) {
        this.color = color;
    }


    public Position getPos() {
        return pos;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }
}
