public class Position {
    private int row;
    private int col;
    public Position(int row, int col) {
        this.col = col;
        this.row = row;
    }

    public void updatePos(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getCol() {
        return col;
    }
    public int getRow() {
        return row;
    }

    // This just return the position in string form.
/*    public String toStr() {
        return row + "-" + col;
    }*/

    public static String toStr(Position pos) {
        return pos.getRow() + "-" + pos.getCol();
    }

    public static String toStr(int row, int col) {
        return row + "-" + col;
    }
}
