
enum GoalType {
    non,   // non means the cell is not a goal cell
    agent,
    box,
}

public class Goal {

    final int row;
    final int col;
    final char name;
    final int flattenedIdx;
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
        this.flattenedIdx = Util.flattenedIdx(row, col);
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
                ", type=" + type +
                ", coordinate=" + row + ", " + col + '}';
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
        int result = 31 * row + col;
        result = 31 * result + (int) name;
        result = 31 * result + type.hashCode();
        return result;
    }

}
