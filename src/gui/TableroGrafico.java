package gui;

import javax.swing.*;
import java.awt.*;
import logic.Pieza;

public class TableroGrafico extends JPanel {
    private int[][] matriz = new int[20][10];
    private Pieza piezaActiva;
    private boolean esOponente;
    private boolean gameOver = false;
    private int lineasEliminadas = 0;

    // --- NUEVO MÉTODO DE REINICIO ---
    public void reiniciar() {
        matriz = new int[20][10];
        lineasEliminadas = 0;
        gameOver = false;
        if (!esOponente) generarNuevaPieza();
        repaint();
    }

    public TableroGrafico(boolean esOponente) {
        this.esOponente = esOponente;
        this.setPreferredSize(new Dimension(300, 600));
        this.setBackground(new Color(225, 215, 190)); 
        if (!esOponente) generarNuevaPieza();
    }

    public int getLineasEliminadas() { return lineasEliminadas; }
    public boolean estaEnGameOver() { return gameOver; }

    public void generarNuevaPieza() {
        if (gameOver) return;
        piezaActiva = new Pieza((int) (Math.random() * 7) + 1);
        piezaActiva.x = 3; 
        piezaActiva.y = 0;
        
        if (verificarColision()) {
            gameOver = true;
            piezaActiva = null;
            repaint(); // Redibuja para mostrar el mensaje de Game Over
        }
    }

    public boolean verificarColision() {
        if (piezaActiva == null) return false;
        int[][] f = piezaActiva.getForma();
        for (int i = 0; i < f.length; i++) {
            for (int j = 0; j < f[i].length; j++) {
                if (f[i][j] != 0) {
                    int nx = piezaActiva.x + j;
                    int ny = piezaActiva.y + i;
                    if (nx < 0 || nx >= 10 || ny >= 20) return true;
                    if (ny >= 0 && matriz[ny][nx] != 0) return true;
                }
            }
        }
        return false;
    }

    public void moverIzquierda() {
        if (!gameOver && !esOponente && piezaActiva != null) {
            piezaActiva.x--;
            if (verificarColision()) piezaActiva.x++;
            repaint();
        }
    }

    public void moverDerecha() {
        if (!gameOver && !esOponente && piezaActiva != null) {
            piezaActiva.x++;
            if (verificarColision()) piezaActiva.x--;
            repaint();
        }
    }

    public void rotar() {
        if (!gameOver && !esOponente && piezaActiva != null) {
            piezaActiva.rotar();
            if (verificarColision()) piezaActiva.revertirRotacion();
            repaint();
        }
    }

    public void bajar() {
        if (gameOver || esOponente || piezaActiva == null) return;
        piezaActiva.y++;
        if (verificarColision()) {
            piezaActiva.y--;
            fijarPieza();
            revisarLineas();
        }
        repaint();
    }

    private void fijarPieza() {
        int[][] f = piezaActiva.getForma();
        for (int i = 0; i < f.length; i++) {
            for (int j = 0; j < f[i].length; j++) {
                if (f[i][j] != 0) {
                    matriz[piezaActiva.y + i][piezaActiva.x + j] = piezaActiva.getTipo();
                }
            }
        }
        generarNuevaPieza();
    }

    private void revisarLineas() {
        for (int i = 0; i < 20; i++) {
            boolean completa = true;
            for (int j = 0; j < 10; j++) {
                if (matriz[i][j] == 0) { completa = false; break; }
            }
            if (completa) {
                lineasEliminadas++;
                eliminarLinea(i);
            }
        }
    }

    private void eliminarLinea(int fila) {
        for (int i = fila; i > 0; i--) {
            matriz[i] = matriz[i - 1].clone();
        }
        matriz[0] = new int[10];
    }

    public String serializar() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 10; j++) {
                sb.append(matriz[i][j]).append(",");
            }
        }
        sb.append(lineasEliminadas).append(","); 
        sb.append(gameOver); 
        return sb.toString();
    }

    public void deserializar(String datos) {
        try {
            String[] v = datos.split(",");
            int k = 0;
            for (int i = 0; i < 20; i++) {
                for (int j = 0; j < 10; j++) {
                    matriz[i][j] = Integer.parseInt(v[k++]);
                }
            }
            if (v.length > 200) this.lineasEliminadas = Integer.parseInt(v[200]);
            if (v.length > 201) this.gameOver = Boolean.parseBoolean(v[201]);
            repaint();
        } catch (Exception e) {}
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        g.setColor(new Color(210, 200, 175));
        for (int i = 0; i <= 10; i++) g.drawLine(i * 30, 0, i * 30, 600);
        for (int i = 0; i <= 20; i++) g.drawLine(0, i * 30, 300, i * 30);

        for (int i = 0; i < 20; i++) {
            for (int j = 0; j < 10; j++) {
                if (matriz[i][j] != 0) dibujarBloque(g, j, i, matriz[i][j]);
            }
        }

        if (piezaActiva != null) {
            int[][] f = piezaActiva.getForma();
            for (int i = 0; i < f.length; i++) {
                for (int j = 0; j < f[i].length; j++) {
                    if (f[i][j] != 0) dibujarBloque(g, piezaActiva.x + j, piezaActiva.y + i, piezaActiva.getTipo());
                }
            }
        }

        if (gameOver) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 30));
            g.drawString("GAME OVER", 65, 300);
        }
    }

    private void dibujarBloque(Graphics g, int x, int y, int tipo) {
        Color colorPieza;
        switch (tipo) {
            case 1: colorPieza = new Color(0, 200, 200); break;
            case 2: colorPieza = new Color(220, 220, 0); break;
            case 3: colorPieza = new Color(160, 0, 200); break;
            case 4: colorPieza = new Color(0, 200, 0); break;
            case 5: colorPieza = new Color(200, 0, 0); break;
            case 6: colorPieza = new Color(0, 0, 200); break;
            case 7: colorPieza = new Color(200, 100, 0); break;
            default: colorPieza = Color.GRAY;
        }
        g.setColor(colorPieza);
        g.fillRect(x * 30, y * 30, 30, 30);
        g.setColor(new Color(50, 50, 50));
        g.drawRect(x * 30, y * 30, 30, 30);
    }
}