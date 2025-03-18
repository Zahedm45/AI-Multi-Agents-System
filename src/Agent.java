package src;

import src.utils.Utils;

public class Agent {
    private Position pos;
    private char name;
    private Color color;

    public Agent(Position pos, char name, Color color) {
        this.pos = pos;
        this.name = name;
        this.color = color;
    }

    // Constructor for a dummy position
    public Agent(char name, Color color) {
        this.pos = Utils.DUMMY_POS;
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
