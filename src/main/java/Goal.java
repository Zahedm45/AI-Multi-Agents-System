
enum GoalType {
    non,   // non means the cell is not a goal cell
    agent,
    box,
}

public class Goal {

    final int row;
    final int col;
    final char name;
    final int flatIdx;
    //final int hash;
    /* We can assume that there are no multiple agents with the same name (0-9), hence name
       can be used as an ID.
    */
    final GoalType type;


    //private boolean isCompleted = false;

    public Goal(int row, int col, char name, GoalType type) {
        this.row = row;
        this.col = col;
        this.name = name;
        this.type = type;
        this.flatIdx = Util.flattenedIdx(row, col);

/*        int coords = Main.numberOfCells * row + col;
        int hash = 17;
        hash = 31 * hash + coords;
        hash = 31 * hash + name;
        this.hash = hash;*/
    }


    public Goal(int flatIdx, char name, GoalType type) {
        this.flatIdx = flatIdx;
        int[] rowCol = Util.unflattenedIdx(flatIdx);
        this.row = rowCol[0];
        this.col = rowCol[1];
        this.name = name;
        this.type = type;
    }

/*    public Goal(Goal goal) {
        this.coordinate = goal.coordinate;
        this.name = goal.name;
        this.type = goal.type;
    }*/


 /*   public Coordinate coords() {
        return coordinate;
    }

    public int row() {
        return coordinate.row();
    }

    public int col() {
        return coordinate.col();
    }

    public GoalType type() {
        return type;
    }

    public char name() {
        return name;
    }*/

    @Override
    public String toString() {
        return "Goal{" +
                "name=" + name +
                ", row=" + row +
                ", col=" + col +
                ", flatIdx=" + flatIdx +
                ", type=" + type + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Goal goal = (Goal) o;
        return name == goal.name &&
                row == goal.row &&
                col == goal.col &&
                type == goal.type;
    }

    @Override
    public int hashCode() {
        return flatIdx;
    }

}
