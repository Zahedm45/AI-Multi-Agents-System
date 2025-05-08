import java.util.ArrayList;
import java.util.TreeSet;

public class SingleAgent {

    State initState;


    public SingleAgent(State initState) {
        this.initState = initState;
    }


    void doloop(State givenState) {


        AgentsAndBoxesWithoutGoal obj2 = State.boxesWithoutGoal(givenState, State.boxes, State.agents, State.goals);
        TreeSet<AgentWithPos> agentsWithPos = obj2.agentWithPos;
        ArrayList<BoxWithPos> boxesWithPos = obj2.boxWithPos;
        Goal[] goals = State.goals;

        for (Goal goal: goals) {
            switch (goal.type) {

                case box:





            }
        }





    }
}
