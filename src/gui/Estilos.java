package gui;
import java.awt.Color;

public class Estilos {
    public static Color getColores(int tipo) {
        switch (tipo) {
            case 1: return new Color(0, 240, 240); // I
            case 2: return new Color(240, 240, 0); // O
            case 3: return new Color(160, 0, 240); // T
            case 4: return new Color(0, 240, 0);   // S
            case 5: return new Color(240, 0, 0);   // Z
            case 6: return new Color(0, 0, 240);   // J
            case 7: return new Color(240, 160, 0); // L
            default: return Color.DARK_GRAY;
        }
    }
}