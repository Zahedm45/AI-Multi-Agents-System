import it.unimi.dsi.fastutil.ints.IntOpenHashSet;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;

public interface Frontier {
    void add(State state);

    State pop();

    boolean isEmpty();

    int size();

    boolean contains(State state);

    String getName();

    Heuristic heuristic();

}

class FrontierBFS implements Frontier {
    private final ArrayDeque<State> queue = new ArrayDeque<>(65536);
    private final HashSet<State> set = new HashSet<>(65536);

    @Override
    public void add(State state) {
        this.queue.addLast(state);
        this.set.add(state);
    }

    @Override
    public State pop() {
        State state = this.queue.pollFirst();
        this.set.remove(state);
        return state;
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
    public boolean contains(State state) {
        return this.set.contains(state);
    }

    @Override
    public String getName() {
        return "breadth-first search";
    }

    @Override
    public Heuristic heuristic() {
        return null;
    }
}





class FrontierBestFirst implements Frontier {
    int initCap = 100000;
    private final PriorityQueue<State> queue;
    //private final HashSet<State> set = new HashSet<>(65536);;
    private final IntOpenHashSet set = new IntOpenHashSet(initCap);

    private final Heuristic heuristic;

    public FrontierBestFirst(Heuristic heuristic) {
        this.heuristic = heuristic;

        // Priority queue ordered by heuristic value (lower is better)
        //this.queue = new PriorityQueue<>(Comparator.comparingInt(heuristic::f));
        //this.queue = new PriorityQueue<>(initCap, Comparator.comparingInt(heuristic::f));
        this.queue = new PriorityQueue<>(initCap, Comparator.comparingInt(state -> state.heuristicVal(heuristic)));


    }


    @Override
    public void add(State state) {

        if (set.add(state.hashCode())) {
            queue.add(state);
        }
    }

    @Override
    public State pop() {
        State state = queue.poll();
        if (state != null) {
            set.remove(state.hashCode());
        }
        return state;
    }

    @Override
    public Heuristic heuristic() {
        return heuristic;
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
    public boolean contains(State state) {
        return set.contains(state.hashCode());
    }

    @Override
    public String getName() {
        return String.format("best-first search using %s", this.heuristic);
    }
}




class FrontierCBS implements Frontier {

    @Override
    public void add(State state) {
        throw new NotImplementedException();
    }

    @Override
    public State pop() {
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
    public boolean contains(State state) {
        throw new NotImplementedException();
    }

    @Override
    public String getName() {
        throw new NotImplementedException();
    }

    @Override
    public Heuristic heuristic() {
        return null;
    }
}


class FrontierPOP implements Frontier {

    @Override
    public void add(State stateToReplace) {
        throw new NotImplementedException();
    }

    @Override
    public State pop() {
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
    public boolean contains(State state) {
        throw new NotImplementedException();
    }

    @Override
    public String getName() {
        throw new NotImplementedException();
    }

    @Override
    public Heuristic heuristic() {
        return null;
    }
}

