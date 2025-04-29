public class Box {
    final Coordinate startCoords;
    final char name;
    final Color color;
    // Hash is unique as it combines the starting coordinates.
    final int hash;
    //private Coordinate goalCoords;

    public Box(Coordinate startCoords, char name, Color color) {
        this.startCoords = startCoords;
        this.name = name;
        this.color = color;
        this.hash = 31 * startCoords.hashCode() + 31 * name + color.hashCode();
    }

    public Box(Box box) {
        this.startCoords = box.startCoords;
        this.name = box.name;
        this.color = box.color;
        this.hash = box.hash;
    }

/*    @Override
    public int compareTo(Box other) {
        int cmp = Character.compare(this.name, other.name);
        if (cmp != 0) return cmp;
        cmp = this.color.compareTo(other.color);
        if (cmp != 0) return cmp;
        return Integer.compare(this.coordinate.hashCode(), other.coordinate.hashCode());
    }*/

    public void setCoords(Coordinate coordinate) {
        //this.startCoords = coordinate;
    }


    public Coordinate coords() {
        return startCoords;
    }

    public char name() {
        return name;
    }

    public Color color() {
        return color;
    }

    public int row() {
        return startCoords.row();
    }

    public int col() {
        return startCoords.col();
    }


/*    public void setGoalCoords(Coordinate goalCoords) {
        if (this.goalCoords != null){
            Assert.fail("Goal coordinates is not null");
            return;
        }
        this.goalCoords = goalCoords
    }
    public Coordinate goalCoords() {
        return goalCoords;
    }*/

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
    }
}
