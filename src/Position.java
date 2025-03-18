package src;

public class Position {
    private byte x;
    private byte y;

    public Position(byte x, byte y) {
        this.x = x;
        this.y = y;
    }

    public void updatePos(byte x, byte y) {
        this.x = x;
        this.y = y;
    }

    public byte getX() {
        return x;
    }
    public byte getY() {
        return y;
    }

}
