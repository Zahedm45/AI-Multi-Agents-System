import java.util.ArrayList;
import java.util.Collections;

public class TestHelper {

    Cell[][] createCells(int rowSize, int colSize, ArrayList<Coordinate> walls) {
        Cell[][] cells = new Cell[rowSize][colSize];
        for (int row = 0; row < rowSize; row++) {
            for (int col = 0; col < colSize; col++) {
                cells[row][col] = new Cell(new Coordinate(row, col));
            }
        }

        // Add top and bottom borders
        for (int col = 0; col < colSize; col++) {
            walls.add(new Coordinate(0, col)); // Top row
            walls.add(new Coordinate(rowSize - 1, col)); // Bottom row
        }

        // Add left and right borders (excluding corners already added)
        for (int row = 1; row < rowSize - 1; row++) {
            walls.add(new Coordinate(row, 0)); // Left column
            walls.add(new Coordinate(row, colSize - 1)); // Right column
        }

        return cells;
    }

    private State createSimpleState() {
        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(4, 6, walls);

        ArrayList<Agent> agents = new ArrayList<>();
        agents.add(new Agent(new Coordinate(2, 3), 0, Color.Red));


        ArrayList<Goal> goals = new ArrayList<>();
        goals.add(new Goal(new Coordinate(1, 1), 'A', GoalType.agent));

        ArrayList<Box> boxes = new ArrayList<>();
        boxes.add(new Box(new Coordinate(1, 0), 'A', Color.Red));




        return new State(cells, agents, boxes, walls, goals);
    }

    void stateHashMethodTestHelper() {
        State s1 = createSimpleState();
        s1.printState();
        State s2 = Util.StateDeepCopy(s1);  // deep copy

        // Get original agent
        Agent agent = s1.getAgent(0);
        // Check if agent is placed correctly
        Assert.equal(s1.getCells()[2][3].getAgent(), agent);

        // Check equality and hashCode between identical states
        Assert.equal(s1.equals(s2), true);
        Assert.equal(s1.hashCode(), s2.hashCode());

        // Modify s2: move agent to (0, 1)
        Agent copiedAgent = s2.getAgent(0);
        Cell newCell = s2.getCells()[0][1];
        s2.updateAgentCell(copiedAgent, newCell);

        // Now s2 should not equal s1
        Assert.equal(s1.equals(s2), false);
        Assert.equal(s1.hashCode() == s2.hashCode(), false);

        // Test HashSet behavior
        java.util.HashSet<State> stateSet = new java.util.HashSet<>();
        stateSet.add(s1);

        Assert.equal(true, stateSet.contains(s1));
        Assert.equal(true, stateSet.contains(Util.StateDeepCopy(s1)));  // logically equal
        Assert.equal(false, stateSet.contains(s2));            // modified

    }

    void isConflictingTest() {

    }

}
