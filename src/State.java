package src;

import java.util.ArrayList;
import java.util.HashMap;

public class State {
    private Cell[][] cells;
    private HashMap<Character, Agent> agents;
    private HashMap<String, Box> boxes;
    //private Wall[] walls;


    public State(Cell[][] cells, HashMap<Character, Agent> agents, HashMap<String, Box> boxes) {
        this.cells = cells;
        this.agents = agents;
        this.boxes = boxes;
    }

    public State(Cell[][] cells) {
        this.cells = cells;
    }



}
