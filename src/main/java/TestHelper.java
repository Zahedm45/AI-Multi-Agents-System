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



    /*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +    C      +
    +    2      +
    +++++++++++++

     */
    void getExtendedStateTestHelper() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(7, 13, walls);
        ArrayList<Agent> agentsToAdd = new ArrayList<>();
        ArrayList<Box> boxes = new ArrayList<>();

        agentsToAdd.add(new Agent(new Coordinate(1, 5), 0, Color.Red));
        boxes.add(new Box(new Coordinate(2, 5), 'A', Color.Red));

        //agents.add(new Agent(new Coordinate(2, 10), 2, Color.Blue));

        agentsToAdd.add(new Agent(new Coordinate(5, 5), 2, Color.Brown));
        boxes.add(new Box(new Coordinate(4, 5), 'C', Color.Brown));

        agentsToAdd.add(new Agent(new Coordinate(2, 6), 1, Color.Cyan));
        boxes.add(new Box(new Coordinate(3, 6), 'B', Color.Cyan));

        ArrayList<Goal> goals = new ArrayList<>();

        State state = new State(cells, agentsToAdd, boxes, walls, goals);
        state.printState();

        int numAgents = state.getAgents().length;
        @SuppressWarnings("unchecked")
        ArrayList<ApplicableAction>[] allAppActions = new ArrayList[numAgents];
        Agent[] agents = state.getAgents();

        for (int i = 0; i < numAgents; i++) {
            ArrayList<ApplicableAction> agentAppActions = new ArrayList<>();
            Agent agent = agents[i];
            for (Action action: Action.values()) {
                ApplicableAction appAction = state.isApplicable(agent, action);
                if (appAction != null) {
                    agentAppActions.add(appAction);
                }
            }
            allAppActions[i] = agentAppActions;
        }


        Assert.equal(allAppActions[0].size(), 7);
        Agent agent0 = agents[0];
        Coordinate agent0DestPullWN = cells[agent0.row()][agent0.col()-1].coords();

        ApplicableAction a = new ApplicableAction(Action.PullWN, agent0DestPullWN);
        Assert.equal(applicableActionContain(allAppActions, a), true);

        Assert.equal(allAppActions[1].size(), 8);
        Assert.equal(allAppActions[2].size(), 8);

        ArrayList<State> states = state.getExtendedStates();
        Assert.equal(states.size(), 388);

        String filePath = "../resources/Conflict_Free_Joint_Actions_388_.csv";
        ArrayList<Action[]> actionListFromFile = Util.readJointActionsFromCSV(filePath);
        Assert.equal(actionListFromFile.size(), states.size());

        Assert.equal(areSameJointActions(states, actionListFromFile), true);



    }

    private boolean areSameJointActions(ArrayList<State> states, ArrayList<Action[]> actionListFromFile) {
        int counter = 0;
        for (Action[] jointAct1: actionListFromFile) {
            for (State currState: states) {
                ApplicableAction[] jointAct2 = currState.jointAction;
                if (jointAct1[0] == jointAct2[0].action &&
                        jointAct1[1] == jointAct2[1].action &&
                        jointAct1[2] == jointAct2[2].action) {
                    counter++;
                }

            }
        }
        return counter == states.size();
    }


    private boolean applicableActionContain(
            ArrayList<ApplicableAction>[] allAppActions,
            ApplicableAction a)
    {
        for (int i = 0; i < allAppActions.length; i++) {
            for (ApplicableAction applicableAction: allAppActions[i]) {
                if (sameApplicableActions(applicableAction, a)) return true;
            }
        }
        return false;
    }


    private boolean sameApplicableActions(ApplicableAction appA1, ApplicableAction appA2) {
        if (appA1.destCoords != appA2.destCoords) {
            return false;
        }
        return appA1.action.type == appA2.action.type;
    }


        /*

7x13 it is similar to level AAA.
    +++++++++++++
    +    0      +
    +    A1     +
    +     B     +
    +           +
    +           +
    +++++++++++++

     */

    void getExtendedStateTestHelper2() {

        ArrayList<Coordinate> walls = new ArrayList<>();
        Cell[][] cells = createCells(7, 13, walls);
        ArrayList<Agent> agentsToAdd = new ArrayList<>();
        ArrayList<Box> boxes = new ArrayList<>();

        agentsToAdd.add(new Agent(new Coordinate(2, 6), 1, Color.Cyan));
        boxes.add(new Box(new Coordinate(3, 6), 'B', Color.Cyan));

        agentsToAdd.add(new Agent(new Coordinate(1, 5), 0, Color.Red));
        boxes.add(new Box(new Coordinate(2, 5), 'A', Color.Red));

        ArrayList<Goal> goals = new ArrayList<>();

        State state = new State(cells, agentsToAdd, boxes, walls, goals);
        state.printState();
    }
}
