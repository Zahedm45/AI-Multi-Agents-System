import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.TreeSet;

public class GoalAssigner {
    ArrayList<AgentCBS> agents;
    State state;
    StateVal stateVal;






    public GoalAssigner(State state, StateVal stateVal) {
        this.state = state;
        this.stateVal = stateVal;
        this.agents = new ArrayList<>(state.agentPos.length);

    }

    public void assignGoal(Goal goal) {

    }
}


class AgentCBS {
    AgentWithPos agentWithPos;
    ArrayList<Goal> goals;
    ArrayList<BoxWithPos> bwps;
    int totalCost;


}