import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.*;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.TreeSet;

public class CBS {
    State __initState;
    StaticValueKeeper __initStaticVal;
    int initAgentSize;

    public CBS(State initState) {
        this.__initState = initState;
        initAgentSize = initState.agentPos.length;
        __initStaticVal = new StaticValueKeeper();
    }




    public Action[][] search() {
        State givenState = __initState
        BoxByColorAndName obj1 = State.boxesByColorAndName(givenState, State.boxes);
        Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName = obj1.boxesByName;
        EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor = obj1.boxesByColor;
        EnumMap<Color, TreeSet<AgentWithPos>> agentsByColor = State.agentsByColor(givenState, State.agents);
        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(givenState, State.boxes, State.agents, State.goals);
        Char2ObjectOpenHashMap<AgentWithPos> agentByName = obj2.agentByName;
        Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal = obj2.boxesWithoutGoal;
        TreeSet<AgentWithPos> agentsWithoutGoal = obj2.agentsWithoutGoal;
        Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx = obj2.agentsByFlatIdx;
        Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx = obj2.boxesByFlatIdx;
        Goal[] goals = State.goals;
        TreeSet<AgentWithPos> agentsWithPos = obj2.agentWithPos;
        ArrayList<BoxWithPos> boxesWithPos = obj2.boxWithPos;
        Int2ObjectMap<Int2IntMap> distances = DistFlat.computeShortestPath(State.cells, Main.numRows, Main.numCols);


        //sortGoalsByDist(State.boxGoals, distances);

        Int2ObjectOpenHashMap<AssignedAgent> curAssigned = new Int2ObjectOpenHashMap<>();


        Goal[] boxGoals = State.boxGoals;
        for (int i = 0; i < boxGoals.length; i++) {
            Goal goal = boxGoals[i];
            ArrayList<BoxWithPos> boxesOfGoal = boxesByName.get(goal.name);
            TreeSet<AgentWithPos> agentsOfBoxes = agentsByColor.get(boxesOfGoal.get(0).box.color);
            if (boxesOfGoal.size() > 2) {

                AssignedAgent boxAgent = findShortesBoxAgent(goal.flatIdx, boxesOfGoal, agentsOfBoxes, curAssigned, distances);
            }
        }


    }

/*    private void sortGoalsByDist(Goal[] goals, Int2ObjectMap<Int2IntMap> distances) {
        Int2ObjectSortedMap<Goal> map = new Int2ObjectAVLTreeMap<>();
        Int2IntMap outer = distances.get(0);

        for (int i = 0; i < goals.length; i++) {
            Goal goal = goals[i];
            int dist = outer.get(goal.flatIdx);
            if ()

        }
    }*/

    private AssignedAgent findShortesBoxAgent(int flatIdx, ArrayList<BoxWithPos> boxesOfGoal,
                                              TreeSet<AgentWithPos> agentsOfBoxes,
                                              Int2ObjectOpenHashMap<AssignedAgent> curAssigned,
                                              Int2ObjectMap<Int2IntMap> distances) {
        int dist = Integer.MAX_VALUE;
        BoxWithPos bestBox;
        AgentWithPos bestAgent;

        Int2IntMap mapFromGoal = distances.get(flatIdx);
        for (BoxWithPos bwp: boxesOfGoal) {
            int distFromGoToBox = mapFromGoal.get(bwp.flatIdx);
            //if (distFromGoToBox == 0)  already on it
            if (distFromGoToBox == Integer.MAX_VALUE) continue;

            Int2IntMap mapFromBox = distances.get(bwp.flatIdx);
            for (AgentWithPos awp: agentsOfBoxes) {
                int curDist = dist;

                AssignedAgent assignedAgent = curAssigned.get(awp.agent.number);
                if (assignedAgent != null) curDist = mapFromBox.get(assignedAgent.curPosFlatIdx);
                else curDist = mapFromBox.get(awp.flatIdx);

                curDist = curDist + distFromGoToBox;
                if (curDist < dist) {
                    dist = curDist;
                    bestBox = bwp;
                    bestAgent = awp;
                }


            }
        }
        return null;
    }

    private void solve(State state) {

    }


}



class AssignedAgent {
    final AgentWithPos agentWithPos;
    int curPosFlatIdx;

    public AssignedAgent(AgentWithPos agentWithPos, int curPosFlatIdx) {
        this.agentWithPos = agentWithPos;
        this.curPosFlatIdx = curPosFlatIdx;
    }
}