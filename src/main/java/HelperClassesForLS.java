import it.unimi.dsi.fastutil.chars.Char2IntMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.*;

public class HelperClassesForLS {
}

class AgentWrapper {
    final TreeSet<AgentWithPos> agents;
    final BitSet set;
    final EnumMap<Color, ArrayList<AgentWithPos>> agentsByColor;
    final EnumMap<Color, Integer> agentsToGoToGoalCell;
    final BitSet isGoingToGoalCell;
    final EnumSet<Color> colors;

    public AgentWrapper() {
        agents = new TreeSet<>();
        set = new BitSet(10);
        agentsByColor = new EnumMap<Color, ArrayList<AgentWithPos>>(Color.class);
        agentsToGoToGoalCell = new EnumMap<Color, Integer>(Color.class);
        isGoingToGoalCell = new BitSet();
        this.colors = EnumSet.noneOf(Color.class);
    }

    public void add(AgentWithPos awp, boolean isGoingToGoalCell) {
        if (!set.get(awp.agent.number)) {
            agents.add(awp);
            set.set(awp.agent.number);
            agentsByColor.computeIfAbsent(awp.agent.color, k -> new ArrayList<>(8)).add(awp);
            colors.add(awp.agent.color);

        } //else if (!isGoingToGoalCell) { Assert.fail("Duplicate agent?"); }

        if (isGoingToGoalCell) {
            agentsToGoToGoalCell.merge(awp.agent.color, 1, Integer::sum);
            this.isGoingToGoalCell.set(awp.agent.number);
        }
    }



    public boolean contains(AgentWithPos awp) {
        return set.get(awp.agent.number);
    }

    public boolean isEmpty() {
        return set.isEmpty();
    }

    public int agentByColorSize(Color color) {
        ArrayList<AgentWithPos> val = agentsByColor.get(color);
        if (val == null) return 0;
        return val.size();
    }

    public int numAssignedAgent(Color color) {
        Integer val = agentsToGoToGoalCell.get(color);
        if (val == null) return 0;
        return val;
    }


}

class BoxWrapper {
    final ArrayList<BoxWithPos> boxes;
    final IntOpenHashSet set;
    final EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor;
    final EnumMap<Color, Integer> boxesToGoToGoalCell;
    final EnumSet<Color> colors;

    public BoxWrapper() {
        this.boxes = new ArrayList<>(State.boxes.length);
        this.set = new IntOpenHashSet(State.boxes.length);
        this.boxesByColor = new EnumMap<Color, ArrayList<BoxWithPos>>(Color.class);
        this.boxesToGoToGoalCell = new EnumMap<Color, Integer>(Color.class);
        this.colors = EnumSet.noneOf(Color.class);
    }

    public void add(BoxWithPos bwp, boolean isGoingToGoalCell) {
        if (!set.contains(bwp.box.hash)){
            boxes.add(bwp);
            set.add(bwp.box.hash);
            boxesByColor.computeIfAbsent(bwp.box.color, k -> new ArrayList<>()).add(bwp);
            colors.add(bwp.box.color);

        } else if (!isGoingToGoalCell) {
            Assert.warn("Adding duplicate box? " +  bwp.box);
        }

        if (isGoingToGoalCell) boxesToGoToGoalCell.merge(bwp.box.color, 1, Integer::sum);
    }

    public boolean contains(BoxWithPos bwp) {
        return set.contains(bwp.box.hash);
    }

    public boolean isEmpty() {
        return set.isEmpty();
    }


    public int boxesByColorSize(Color color) {
        ArrayList<BoxWithPos> val = boxesByColor.get(color);
        if (val == null) return 0;
        return val.size();
    }

    public int numAssignedBoxes(Color color) {
        Integer val = boxesToGoToGoalCell.get(color);
        if (val == null) return 0;
        return val;
    }
}

class GoalWrapper {
    final ArrayList<Goal> goals;
    final IntOpenHashSet flatIdxSet;

    //final Charset nameSet;

    public GoalWrapper() {
        this.goals = new ArrayList<>(State.boxes.length);
        this.flatIdxSet = new IntOpenHashSet(State.boxes.length);
        //this.nameSet = nameSet;
    }

    public void add(Goal goal) {
        if (flatIdxSet.contains(goal.flatIdx)) {
            //Print.warn("Adding duplicate goal");
            Assert.fail("Adding duplicate goal : " + goal);
            return;
            //Assert.fail("Adding duplicate goal");
        }
        goals.add(goal);
        flatIdxSet.add(goal.flatIdx);
    }

    public boolean contains(Goal goal) {
        return flatIdxSet.contains(goal.flatIdx);
    }

    public boolean containsFlatIdx(int flatIdx) {
        return flatIdxSet.contains(flatIdx);
    }

    public boolean isEmpty() {
        return goals.isEmpty();
    }

    public void addAllIfAbsent(GoalWrapper curGoals) {
        for (Goal goal: curGoals.goals) {
            if (!flatIdxSet.contains(goal.flatIdx)) {
                add(goal);

            } else Print.warn("Adding duplicate goal : " + goal);

        }
    }

    public void addAllIfAbsent(Goal[] goals) {
        for (Goal goal: goals) {
            if (!flatIdxSet.contains(goal.flatIdx)) {
                add(goal);

            } //else Print.warn("Adding duplicate goal : " + goal);

        }
    }

    public void addIfCompleted(GoalWrapper curGoals, State solvedSubState) {
        IntOpenHashSet completedGoalSet = solvedSubState.completedGoalSet();
        for (Goal goal : curGoals.goals) {
            if (completedGoalSet.contains(goal.flatIdx)) {
                add(goal);
            }
        }
    }

    public void clear() {
        this.goals.clear();
        this.flatIdxSet.clear();
    }
}