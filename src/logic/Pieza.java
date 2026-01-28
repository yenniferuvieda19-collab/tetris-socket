package logic;

public class Pieza {
    public int x, y;
    private int tipo;
    private int[][] forma;

    // Definición de formas exactas para Tetris (Sincronizado con los colores de Lao19)
    private static final int[][][] FORMAS = {
        {}, // 0: Vacío
        {{1, 1, 1, 1}},           // 1: I (Cian)
        {{2, 2}, {2, 2}},         // 2: O (Amarillo)
        {{0, 3, 0}, {3, 3, 3}},   // 3: T (Púrpura)
        {{0, 4, 4}, {4, 4, 0}},   // 4: S (Verde)
        {{5, 5, 0}, {0, 5, 5}},   // 5: Z (Rojo)
        {{6, 0, 0}, {6, 6, 6}},   // 6: J (Azul)
        {{0, 0, 7}, {7, 7, 7}}    // 7: L (Naranja)
    };

    public Pieza(int tipo) {
        this.tipo = tipo;
        this.forma = FORMAS[tipo];
    }

    public int[][] getForma() {
        return forma;
    }

    public int getTipo() {
        return tipo;
    }

    // Gira la matriz de la pieza 90 grados
    public void rotar() {
        int filas = forma.length;
        int columnas = forma[0].length;
        int[][] nuevaForma = new int[columnas][filas];

        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                nuevaForma[j][filas - 1 - i] = forma[i][j];
            }
        }
        forma = nuevaForma;
    }

    // Revierte la rotación si hay colisión (gira 270 grados)
    public void revertirRotacion() {
        rotar();
        rotar();
        rotar();
    }
}