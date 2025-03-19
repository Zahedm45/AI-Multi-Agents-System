package src.main.java;
import java.util.Locale;

public enum Color {
    Blue,
    Red,
    Cyan,
    Purple,
    Green,
    Orange,
    Pink,
    Grey,
    Lightblue,
    Brown;

    public static Color fromString(String s) {
        switch (s.toLowerCase(Locale.ROOT)) {
            case "blue":
                return Blue;
            case "red":
                return Red;
            case "cyan":
                return Cyan;
            case "purple":
                return Purple;
            case "green":
                return Green;
            case "orange":
                return Orange;
            case "pink":
                return Pink;
            case "grey":
                return Grey;
            case "lightblue":
                return Lightblue;
            case "brown":
                return Brown;
            default:
                return null;
        }
    }

    public static char toChar(Color c) {
        switch (c) {
            case Blue: return '1';
            case Red: return '2';
            case Cyan: return '3';
            case Purple: return '4';
            case Green: return '5';
            case Orange: return '6';
            case Pink: return '7';
            case Grey: return '8';
            case Lightblue: return '9';
            case Brown: return '0';
            default:
                throw new IllegalArgumentException("Unknown color: " + c);
        }
    }


}

