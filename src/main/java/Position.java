public class Position {
    private final int row;
    private final int col;
    private final int hash;
    public Position(int row, int col) {
        this.col = col;
        this.row = row;
        this.hash = Main.NUM_CELLS * row + col;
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

    public static String posAsStr(Position pos) {
        return pos.getRow() + "-" + pos.getCol();
    }

    public static String posAsStr(int row, int col) {
        return row + "-" + col;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Position other = (Position) obj;
        return row == other.row && col == other.col;
    }

}
