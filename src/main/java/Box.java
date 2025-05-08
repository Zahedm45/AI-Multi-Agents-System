import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.TreeSet;

public class Box {
    final char name;
    final Color color;
    final int ROW;
    final int COL;
    // Hash is unique as it combines the starting coordinates.
    final int hash;

    public Box(char name, Color color, int row, int col) {
        this.name = name;
        this.color = color;
        this.ROW = row;
        this.COL = col;
        int coords = Main.numberOfCells * row + col;
        int hash = 17;
        hash = 31 * hash + coords;
        hash = 31 * hash + name;
        hash = 31 * hash + color.hashCode();
        this.hash = hash;

    }

    public Box(Box box) {
        this.name = box.name;
        this.color = box.color;
        this.hash = box.hash;
        this.ROW = 0;
        this.COL = 0;
    }

    @Override
    public String toString() {
        return "Box{" +
                "name=" + name +
                ", color=" + color +
                '}';
    }
}


class BoxAgent {
    final BoxWithPos bwp;
    final AgentWithPos awp;

    public BoxAgent(BoxWithPos bwp, AgentWithPos awp) {
        this.bwp = bwp;
        this.awp = awp;
    }
}


class BoxWithPos implements Comparable<BoxWithPos>{
    final Box box;
    int flatIdx;
    int row;
    int col;

    public BoxWithPos(Box box, int flatIdx) {
        this.box = box;
        this.flatIdx = flatIdx;
        int[] rowCol = Util.unflattenedIdx(flatIdx);
        this.row = rowCol[0];
        this.col = rowCol[1];
    }

    @Override
    public int compareTo(BoxWithPos o) {
        return Integer.compare(this.box.hash, o.box.hash);

    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BoxWithPos other = (BoxWithPos) obj;
        return flatIdx == other.flatIdx &&
                java.util.Objects.equals(box, other.box);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(box, flatIdx);
    }

    @Override
    public String toString() {
        return "{" + "box=" + box + ", flatIdx=" + flatIdx + ", row=" + row + ", col=" + col +
                '}';
    }
}

class BoxByColorAndName {
    final EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor;
    final Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName;

    public BoxByColorAndName(EnumMap<Color, ArrayList<BoxWithPos>> boxesByColor,
                             Char2ObjectOpenHashMap<ArrayList<BoxWithPos>> boxesByName) {
        this.boxesByColor = boxesByColor;
        this.boxesByName = boxesByName;
    }
}

class AgentsAndBoxesWithoutGoal {
    final Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal;
    final TreeSet<AgentWithPos> agentsWithoutGoal;
    final Char2ObjectOpenHashMap<AgentWithPos> agentByName;
    final Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx;
    final Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx;
    final TreeSet<AgentWithPos> agentWithPos;
    final ArrayList<BoxWithPos> boxWithPos;

    public AgentsAndBoxesWithoutGoal(
                                     Int2ObjectOpenHashMap<BoxWithPos> boxesWithoutGoal,
                                     TreeSet<AgentWithPos> agentsWithoutGoal,
                                     Char2ObjectOpenHashMap<AgentWithPos> agentByName,
                                     Int2ObjectOpenHashMap<AgentWithPos> agentsByFlatIdx,
                                     Int2ObjectOpenHashMap<BoxWithPos> boxesByFlatIdx,
                                     TreeSet<AgentWithPos> agentWithPos,
                                     ArrayList<BoxWithPos> boxWithPos) {

        this.boxesWithoutGoal = boxesWithoutGoal;
        this.agentsWithoutGoal = agentsWithoutGoal;
        this.agentByName = agentByName;
        this.agentsByFlatIdx = agentsByFlatIdx;
        this.boxesByFlatIdx = boxesByFlatIdx;
        this.agentWithPos = agentWithPos;
        this.boxWithPos = boxWithPos;
    }
}












