public class Coordinate {
    private final int row;
    private final int col;
    private final int hash;

    // TODO make sure Coordinates only created once
    public Coordinate(int row, int col) {
        this.col = col;
        this.row = row;
        this.hash = Main.numberOfCells * row + col;
    }

    // This constructor is main for deep-copy
/*    public Coordinate(Coordinate coords) {
        this.row = coords.row;
        this.col = coords.col;
        this.hash = coords.hash;
    }*/

    public int col() {
        return col;
    }
    public int row() {
        return row;
    }

    // This just return the position in string form.
/*    public String toStr() {
        return row + "-" + col;
    }*/

    public static String posAsStr(Coordinate coords) {
        return coords.row() + "-" + coords.col();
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
        Coordinate other = (Coordinate) obj;
        return row == other.row && col == other.col;
    }

    @Override
    public String toString() {
        return "Coordinate{" +
                "row=" + row +
                ", col=" + col +
                '}';
    }
}
