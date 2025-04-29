public class Box {
    //final Coordinate startCoords;
    final char name;
    final Color color;
    final int row;
    final int col;
    // Hash is unique as it combines the starting coordinates.
    final int hash;
    //private Coordinate goalCoords;

    public Box(char name, Color color, int row, int col) {
        this.name = name;
        this.color = color;
        this.row = row;
        this.col = col;
        int coords = Main.numberOfCells * row + col;
        this.hash = 31 * coords + 31 * name + color.hashCode();
    }

    public Box(Box box) {
        //this.startCoords = box.startCoords;
        this.name = box.name;
        this.color = box.color;
        this.hash = box.hash;

        this.row = 0;
        this.col = 0;
    }



/*    @Override
    public int compareTo(Box other) {
        int cmp = Character.compare(this.name, other.name);
        if (cmp != 0) return cmp;
        cmp = this.color.compareTo(other.color);
        if (cmp != 0) return cmp;
        return Integer.compare(this.coordinate.hashCode(), other.coordinate.hashCode());
    }*/

/*    public void setCoords(Coordinate coordinate) {
        //this.startCoords = coordinate;
    }


    public Coordinate coords() {
        return startCoords;
    }


    public int row() {
        return startCoords.row();
    }

    public int col() {
        return startCoords.col();
    }


*//*    public void setGoalCoords(Coordinate goalCoords) {
        if (this.goalCoords != null){
            Assert.fail("Goal coordinates is not null");
            return;
        }
        this.goalCoords = goalCoords
    }
    public Coordinate goalCoords() {
        return goalCoords;
    }*//*

    @Override
    public int hashCode() {
        return this.hash;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Box box = (Box) obj;
        return name == box.name &&
                color == box.color &&
                startCoords == box.startCoords;
    }

    @Override
    public String toString() {
        return "Box{" +
                "name=" + name +
                ", color=" + color +
                ", coordinate=" + startCoords +
                '}';
    }*/
}
