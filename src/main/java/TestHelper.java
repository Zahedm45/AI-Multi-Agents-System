import java.util.ArrayList;
import java.util.Collections;

public class TestHelper {

    private State createSimpleState() {
        Cell[][] grid = new Cell[2][2];
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 2; col++) {
                grid[row][col] = new Cell(new Coordinate(row, col));
            }
        }

        State state = new State(grid);

        Agent agent = new Agent(new Coordinate(0, 0), 0, Color.Red);
        state.addAgents(new ArrayList<>(Collections.singletonList(agent)));

        Goal goal = new Goal(new Coordinate(1, 1), 'A', GoalType.agent);
        state.addGoal(goal);

        Box box = new Box(new Coordinate(1, 0), 'A', Color.Red);
        state.addBox(box);

        return state;
    }

    void stateHashMethodTestHelper() {
        State s1 = createSimpleState();
        State s2 = new State(s1);  // deep copy

        // Get original agent
        Agent agent = s1.getAgent(0);
        // Check if agent is placed correctly
        Assert.equal(s1.getCells()[0][0].getAgent(), agent);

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
        Assert.equal(true, stateSet.contains(new State(s1)));  // logically equal
        Assert.equal(false, stateSet.contains(s2));            // modified

    }


}
