import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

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


class FrontierBestFirst implements Frontier {
    int initCap = 100000;
    private final PriorityQueue<State> queue;
    //private final HashSet<State> set = new HashSet<>(65536);;
    //private final IntOpenHashSet set = new IntOpenHashSet(initCap);
    ObjectOpenHashSet<State> set = new ObjectOpenHashSet<>(initCap);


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

        if (set.add(state)) {
            queue.add(state);
        }
    }

    @Override
    public State pop() {
        State state = queue.poll();
        if (state != null) {
            set.remove(state);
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
        return set.contains(state);
    }

    @Override
    public String getName() {
        return String.format("best-first search using %s", this.heuristic);
    }
}


