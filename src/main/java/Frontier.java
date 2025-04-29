/*
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;

public interface Frontier {
    void add(StateToReplace stateToReplace);

    StateToReplace pop();

    boolean isEmpty();

    int size();

    boolean contains(StateToReplace stateToReplace);

    String getName();
}

class FrontierBFS implements Frontier {
    private final ArrayDeque<StateToReplace> queue = new ArrayDeque<>(65536);
    private final HashSet<StateToReplace> set = new HashSet<>(65536);

    @Override
    public void add(StateToReplace stateToReplace) {
        this.queue.addLast(stateToReplace);
        this.set.add(stateToReplace);
    }

    @Override
    public StateToReplace pop() {
        StateToReplace stateToReplace = this.queue.pollFirst();
        this.set.remove(stateToReplace);
        return stateToReplace;
    }

    @Override
    public boolean isEmpty() {
        return this.queue.isEmpty();
    }

    @Override
    public int size() {
        return this.queue.size();
    }

    @Override
    public boolean contains(StateToReplace stateToReplace) {
        return this.set.contains(stateToReplace);
    }

    @Override
    public String getName() {
        return "breadth-first search";
    }
}





class FrontierBestFirst implements Frontier {

    private final PriorityQueue<StateToReplace> queue;
    //private final HashSet<State> set = new HashSet<>(65536);;
    private final IntOpenHashSet set = new IntOpenHashSet(65536);

    private final Heuristic heuristic;

    public FrontierBestFirst(Heuristic heuristic) {
        this.heuristic = heuristic;

        // Priority queue ordered by heuristic value (lower is better)
        this.queue = new PriorityQueue<>(Comparator.comparingInt(heuristic::f));
    }

    @Override
    public void add(StateToReplace stateToReplace) {

        if (set.add(stateToReplace.hashCode())) {
            queue.add(stateToReplace);
*/
/*            int heuVal = heuristic.f(state); // this is for debugging
            System.err.format(heuVal + "");
            state.printState();*//*



        }
    }

    @Override
    public StateToReplace pop() {
        StateToReplace stateToReplace = queue.poll();
        if (stateToReplace != null) {
            set.remove(stateToReplace.hashCode());
        }
        return stateToReplace;
    }

    @Override
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    @Override
    public int size() {
        return queue.size();
    }

    @Override
    public boolean contains(StateToReplace stateToReplace) {
        return set.contains(stateToReplace.hashCode());
    }

    @Override
    public String getName() {
        return String.format("best-first search using %s", this.heuristic);
    }
}






class FrontierCBS implements Frontier {

    @Override
    public void add(StateToReplace stateToReplace) {
        throw new NotImplementedException();
    }

    @Override
    public StateToReplace pop() {
        throw new NotImplementedException();
    }

    @Override
    public boolean isEmpty() {
        throw new NotImplementedException();
    }

    @Override
    public int size() {
        throw new NotImplementedException();
    }

    @Override
    public boolean contains(StateToReplace stateToReplace) {
        throw new NotImplementedException();
    }

    @Override
    public String getName() {
        throw new NotImplementedException();
    }
}


class FrontierPOP implements Frontier {

    @Override
    public void add(StateToReplace stateToReplace) {
        throw new NotImplementedException();
    }

    @Override
    public StateToReplace pop() {
        throw new NotImplementedException();
    }

    @Override
    public boolean isEmpty() {
        throw new NotImplementedException();
    }

    @Override
    public int size() {
        throw new NotImplementedException();
    }

    @Override
    public boolean contains(StateToReplace stateToReplace) {
        throw new NotImplementedException();
    }

    @Override
    public String getName() {
        throw new NotImplementedException();
    }
}

*/
