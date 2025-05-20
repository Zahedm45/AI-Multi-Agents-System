import java.util.*;


public class Util {
    public static boolean haveSamePrefix(String s1, String s2, int n) {
        if (s1.length() < n || s2.length() < n) {
            return false;
        }
        return s1.substring(0, n).equals(s2.substring(0, n));
    }

    public static int flattenedIdx(int row, int col) {
        return row * Main.numCols + col;
    }

    public static int[] unflattenedIdx(int index) {
        int row = index / Main.numCols;
        int col = index % Main.numCols;
        return new int[]{row, col};
    }


    public int coordsHash(int row, int col) {
        return Main.numberOfCells * row + col;
    }

    public static char intToChar(int num) {
        if (num < 0 || num > 9) throw new IllegalArgumentException("int must be between 0 and 9, but got " + num);
        return (char) (num + '0');
    }

    public static int charToInt(char c) {
        if (c < '0' || c > '9') throw new IllegalArgumentException("char must be a digit between '0' and '9', but got " + c);
        return c - '0';
    }


    public static Cell[] makeDuplicateCell(Cell[] oldCells) {
        Cell[] newCells = new Cell[oldCells.length];
        for (int i = 0; i < newCells.length; i++) {
            newCells[i] = new Cell(oldCells[i].isWall(), oldCells[i].goal());
        }
        return newCells;
    }

    public static boolean inBounds(int row, int col) {
        return row >= 0 && row < Main.numRows && col >= 0 && col < Main.numCols;
    }


    public static Cell[] makeDuplicateCellsGoalsReplacedByWalls(Cell[] oldCells) {
        Cell[] newCells = new Cell[oldCells.length];
        for (int i = 0; i < newCells.length; i++) {
            Cell newCell;
            if (oldCells[i].isGoal()) {
                newCell = new Cell(true, null);
            } else newCell = new Cell(false, null);

            newCells[i] = newCell;
        }
        return newCells;
    }

    public static Cell[] duplicateCellsWithoutGoals(Cell[] oldCells) {
        Cell[] cellsWithoutGoals = new Cell[oldCells.length];
        for (int i = 0; i < oldCells.length; i++) {
            cellsWithoutGoals[i] = new Cell(oldCells[i].isWall(), null);
        }
        return cellsWithoutGoals;
    }

    public static List<int[]> getSubLevelSizes(int minRowSize, int minColSize) {
        int initRow = Main.numRows;
        int initCol = Main.numCols;

        List<int[]> val = manualLevelSize(Main.levelName);
        if (val != null) return val;

        if (minRowSize == 0 || minColSize == 0) Assert.fail("Min size is 0");

        List<int[]> subLevels = new ArrayList<>();

        int r = 0;
        while (r < initRow) {
            int nextRow = r + minRowSize;

            if (initRow - nextRow < minRowSize) {
                nextRow = initRow;
            }

            int c = 0;
            while (c < initCol) {
                int nextCol = c + minColSize;
                if (initCol - nextCol < minColSize) {
                    nextCol = initCol;
                }

                //subLevels.add(new int[]{r, c, nextRow, nextCol});
                subLevels.add(new int[]{r, c, nextRow - 1, nextCol - 1});


                c = nextCol;
            }

            r = nextRow;
        }


/*        for (int[] level : subLevels) {
            int startRow = level[0];
            int startCol = level[1];
            int endRow = level[2];
            int endCol = level[3];
            Print.succeeded("Starts: (" + startRow + ", " + startCol + ") ends: (" + endRow + ", " + endCol + ")");
        }*/


        return subLevels;
    }


    static String levelStr(int startRow, int startCol, int endRow, int endCol) {
       return  "Starts: (" + startRow + ", " + startCol + ") ends: (" + endRow + ", " + endCol + ")";
    }


    static void printSubLevels(Cell[] cells, List<int[]> levelSizes) {
        StringBuilder str = new StringBuilder();

        for (int[] levelSize : levelSizes) {
            int startRow = levelSize[0];
            int startCol = levelSize[1];
            int endRow = levelSize[2];
            int endCol = levelSize[3];

            for (int row = startRow; row < endRow; row++) {   // exclusive end
                for (int col = startCol; col < endCol; col++) {   // exclusive end
                    int i = Util.flattenedIdx(row, col);
                    if (cells[i].isWall()) str.append("+");
                    else str.append(" ");
                }
                str.append("\n");  // newline after each row
            }

        }
        Print.print(str.toString());
    }

    static AgentWithPos getAWithPos(TreeSet<AgentWithPos> agentWithPos, char numChar) {
        for (AgentWithPos a : agentWithPos) {
            if (a.agent.numChar == numChar) return a;
        }
        return null;
    }

    static boolean contains(TreeSet<AgentWithPos> agentWithPos, char numChar) {
        for (AgentWithPos a : agentWithPos) {
            if (a.agent.numChar == numChar) return true;
        }
        return false;
    }


    public static void printCell(Cell[] cells, TreeSet<AgentWithPos> agents, ArrayList<BoxWithPos> boxes) {
        StringBuilder str = new StringBuilder();
        for (int col = 0; col < Main.numCols; col++) {
            str.append(col % 10);
        }
        str.append("\n");
        for (int idx = 0; idx < cells.length; idx++) {
            int[] rowCol = Util.unflattenedIdx(idx);
            int row = rowCol[0];
            int col = rowCol[1];

            if (col == 0) {
                str.append(row % 10).append(" ");
            }

            boolean obj = false;
            for (AgentWithPos a : agents) {
                if (a.flatIdx == idx) {
                    str.append(a.agent.numChar);
                    obj = true;
                }
            }
            if (!obj) {
                for (BoxWithPos b: boxes) {
                    if (b.flatIdx == idx) {
                        str.append(b.box.name);
                        obj = true;
                    }
                }
            }


            if (!obj) {
                Cell cell = cells[idx];
                if (cell.isGoal()) {
                    str.append("\033[33m").append(cell.goal().name).append("\033[0m");

                } else if (cell.isWall()) str.append("+");
                else str.append(" ");
            }

            if ((idx + 1) % Main.numCols == 0) {
                str.append("\n");
            }


        }

        str.append("\n");
        System.err.format(str.toString());
    }



    static Cw definedLevelSizes(String levelName) {
        int row = Main.numRows - 1;
        int col = Main.numCols - 1;
        int lim = 500000;
        Cds df1 = new Cds(6, 6);
        Cds df2 = new Cds(10, 10);

        switch (levelName) {
            case "dash":
                return new Cw(8, 4, df2);
            case "spiraling":
                return new Cw(4, 8, 8, 8, 2000000);
            case "doggy":
                return new Cw(new Cds(7, 20), df2);
            case "thegate":
                return new Cw(0, 0, 0, 0, 200000, false);
            case "aimas7":
                return new Cw(14, 17, 0, 0, 100000, false);
            case "amc":
                return new Cw(0, 0, 0, 0, 500000, false, false);
            case "warehouse":
                return new Cw(11, 10, 10, 10, 10000, false);
            case "closedai":
                return new Cw(6, 6, 6, 6, lim, true);
            case "craycray":
                return new Cw(0, 0, 0, 0, 300000, false, false);
            case "donkeyk":
                return new Cw(0, 0, 0, 0, 20000000, false, false);
            case "ghanddirt":
                return new Cw(17, row, 0, 0, 2000000, false, false);
            case "jail":
                return new Cw(0, row, 0, 0, 2000000, false, false);
            case "literalai":
                return new Cw(0, row, 0, 0, 2000000, false, false);
            case "roomba":
                return new Cw(0, row, 0, 0, 2000000, false, false);
            case "cphairprt":
                return new Cw(0, row, 0, 0, 2000000, false, false);


        /*
        case "tbstans1":
        case "qrscammer":
        case "namehere":
        case "mosaic":
        case "minchia":
        case "medibots":
        case "iso":
            return new Cw(4, 4, 8, 8, 100000);
        case "help":
            return new Cw(6, 6, 8, 8, 4000000);
        case "decrunchy":
            return new Cw(7, 7, 7, 7, 4000000, false);
        */
            default:
                return new Cw(df1, df2);
        }
    }





    static boolean relaxedList() {
        switch (Main.levelName) {
            case "donkeyk":
            case "thegate":
            case "ghanddirt":
            case "martians":
            case "medibots":
            case "namehere":
            case "qrscammer":
            case "tbstans1":
            case "bigsplit":
            case "cphairprt":
            case "datzcrazy":
            case "zoom":
            case "help":
            case "decrunchy":
                return true;
            default:
                return false;
        }
    }



    static private List<int[]> manualLevelSize(String levelName) {
        int row = Main.numRows - 1;
        int col = Main.numCols - 1;

        List<int[]> sl = new ArrayList<>();

        switch (levelName) {
            case "thegate":
                sl.add(new int[]{0, 0, 7, 7});
                sl.add(new int[]{0, 8, 7, 15});
                sl.add(new int[]{0, 31, 7, 39});
                sl.add(new int[]{0, 34, 18, col});
                sl.add(new int[]{34, 0, row, col});
                return sl;
            case "amc":
                sl.add(new int[]{9, 24, 13, col});
                return sl;
            case "craycray":
                sl.add(new int[]{0, 0, 14, 4});
                sl.add(new int[]{0, 0, row, col});
                return sl;
            case "donkeyk":
                sl.add(new int[]{7, 1, 9, 3});
                sl.add(new int[]{10, 1, 12, 3});
                sl.add(new int[]{7, row - 2, 9, row});
                sl.add(new int[]{10, row - 2, col, row});
                sl.add(new int[]{29, 7, row, 11});
                sl.add(new int[]{29, 7, row, 12});
                sl.add(new int[]{8, 11, 9, 14});
                sl.add(new int[]{8, 11, 9, 14});
                return sl;
            case "jail":
                sl.add(new int[]{0, 34, 7, col});
                sl.add(new int[]{0, 0, 7, 33});
                sl.add(new int[]{0, 33, 7, col});
                sl.add(new int[]{0, 30, 7, col});
                return sl;
            case "literalai":
                sl.add(new int[]{1, 40, 29, col});
                sl.add(new int[]{30, 40, row, col});
                return sl;
            case "roomba":
                sl.add(new int[]{0, 0, 10, 18});
                sl.add(new int[]{12, 20, row, col});
                sl.add(new int[]{row-1, 0, row-1, 5});
                return sl;

            case "cphairprt":
                sl.add(new int[]{1, 28, 16, col});
                sl.add(new int[]{10, 14, 27, col});
                sl.add(new int[]{1, 1, 17, 7});
                sl.add(new int[]{21, 1, 22, 3});
                return sl;
        }

        return null;
    }
}



class Cw {
    final Cds cds1;
    final Cds cds2;
    int expLimit = 50000;
    boolean sr1 = true;
    boolean sr2 = true;

    public Cw(Cds cds1, Cds cds2) {
        this.cds1 = cds1;
        this.cds2 = cds2;
    }


    public Cw(int mr1, int mc1, Cds cds2) {
        this.cds1 = new Cds(mr1, mc1);
        this.cds2 = cds2;
    }

    public Cw(int mr1, int mc1, int mr2, int mc2) {
        this.cds1 = new Cds(mr1, mc1);
        this.cds2 = new Cds(mr2, mc2);
    }

    public Cw(int mr1, int mc1, int mr2, int mc2, int expLimit) {
        this(mr1, mc1, mr2, mc2);
        this.expLimit = expLimit;
    }

    public Cw(int mr1, int mc1, int mr2, int mc2, int expLimit, boolean sr1) {
        this(mr1, mc1, mr2, mc2, expLimit);
        this.sr1 = sr1;
    }


    public Cw(int mr1, int mc1, int mr2, int mc2, int expLimit, boolean sr1, boolean sr2) {
        this(mr1, mc1, mr2, mc2, expLimit, sr1);
        this.sr2 = sr2;
    }

}


class Cds {
    final int rowSize;
    final int colSize;

    public Cds(int rowSize, int colSize) {
        this.rowSize = rowSize;
        this.colSize = colSize;
    }
}







/*
    static Cw definedLevelSizes(String levelName) {
        int row = Main.numRows - 1;
        int col = Main.numCols - 1;
        int lim = 500000;
        Cds df1 = new Cds(6, 6);
        Cds df2 = new Cds(10, 10);
        HashMap<String, Cw> map = new HashMap<>();
        map.put("dash", new Cw(8, 4, df2));
        map.put("spiraling", new Cw(4, 8,8, 8, 2000000));
        map.put("doggy", new Cw(new Cds(7, 20), df2));
        //map.put("thegate", new Cw(new Cds(8, 8), new Cds(10, 10),20000));
        map.put("thegate", new Cw(0, 0,0, 0,200000, false));
        map.put("aimas7", new Cw(14, 17,0, 0, 100000, false));
        map.put("amc", new Cw(0, 0,0, 0, 500000, false, false));
        map.put("warehouse", new Cw(11, 10,10, 10, 10000, false));
        map.put("closedai", new Cw(6, 6,6,  6, lim, true));         // does not improve, it is like default
        map.put("craycray", new Cw(0, 0,0,  0, 300000, false, false));
        map.put("donkeyk", new Cw(0, 0,0,  0, 20000000, false, false));


// does not work
*/
/*        map.put("tbstans1", new Cw(4, 8,4, 4, 100000));
        map.put("qrscammer", new Cw(4, 4,8, 8, 100000));

        map.put("namehere", new Cw(4, 4,8, 8, 100000));
        map.put("mosaic", new Cw(4, 4,8, 8, 100000));
        map.put("minchia", new Cw(4, 4,8, 8, 100000));
        map.put("medibots", new Cw(4, 4,8, 8, 100000));
        map.put("iso", new Cw(4, 4,8, 8, 100000));

        map.put("help", new Cw(6, 6,8, 8, 4000000));
        map.put("decrunchy", new Cw(7, 7,7, 7, 4000000, false));*//*




        Cw val = map.get(levelName);
        if (val == null) return new Cw(df1, df2);
        return val;
    }*/
