package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import network.Cliente;
import logic.GameLoop;

public class VentanaPrincipal extends JFrame {
    private TableroGrafico miTablero;
    private TableroGrafico tableroOponente;
    private JLabel labelTuScore;
    private JLabel labelRivalScore;
    private Cliente red;
    private boolean juegoTerminado = false; 

    public VentanaPrincipal() {
        setTitle("TETRIS MULTIJUGADOR - LAO19");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new BorderLayout());

        // 1. Inicializar tableros
        miTablero = new TableroGrafico(false);
        tableroOponente = new TableroGrafico(true);

        // 2. Panel Central para los juegos
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 25, 0));
        panelCentral.setOpaque(false);
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panelCentral.add(crearSeccion(miTablero, "YO (LOCAL)"));
        panelCentral.add(crearSeccion(tableroOponente, "RIVAL (RED)"));

        add(panelCentral, BorderLayout.CENTER);

        // 3. Timer de vigilancia (Actualiza líneas y revisa final del juego)
        Timer monitor = new Timer(500, e -> verificarEstadoJuego());
        monitor.start();

        pack();
        setLocationRelativeTo(null);
        inicializarJuego();
    }

    private JPanel crearSeccion(TableroGrafico tab, String nombre) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        
        JLabel nameTag = new JLabel(nombre, SwingConstants.CENTER);
        nameTag.setForeground(new Color(225, 215, 190));
        nameTag.setFont(new Font("Monospaced", Font.BOLD, 20));
        
        JLabel scoreTag = new JLabel("Líneas: 0", SwingConstants.CENTER);
        scoreTag.setForeground(Color.WHITE);
        scoreTag.setFont(new Font("Monospaced", Font.PLAIN, 18));
        
        if (nombre.contains("YO")) labelTuScore = scoreTag;
        else labelRivalScore = scoreTag;

        p.add(nameTag, BorderLayout.NORTH);
        p.add(tab, BorderLayout.CENTER);
        p.add(scoreTag, BorderLayout.SOUTH);
        return p;
    }

    private void verificarEstadoJuego() {
        labelTuScore.setText("Líneas: " + miTablero.getLineasEliminadas());
        labelRivalScore.setText("Líneas: " + tableroOponente.getLineasEliminadas());

        if (juegoTerminado) return;

        if (miTablero.estaEnGameOver()) {
            juegoTerminado = true;
            JOptionPane.showMessageDialog(this, "GAME OVER - ¡Has perdido!", "Resultado", JOptionPane.ERROR_MESSAGE);
        } 
        else if (tableroOponente.estaEnGameOver()) {
            juegoTerminado = true;
            JOptionPane.showMessageDialog(this, "YOU WIN - ¡El oponente perdió!", "Resultado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void inicializarJuego() {
        // Solicitar IP al iniciar
        String ipServidor = JOptionPane.showInputDialog(
            this, 
            "Introduce la dirección IP del servidor:", 
            "Conexión de Red", 
            JOptionPane.QUESTION_MESSAGE
        );

        // Por defecto localhost si se cancela o está vacío
        if (ipServidor == null || ipServidor.isEmpty()) {
            ipServidor = "127.0.0.1";
        }

        red = new Cliente();
        try {
            red.conectar(ipServidor, 5000, tableroOponente);
            System.out.println("Conectado a: " + ipServidor);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "No se pudo conectar en " + ipServidor + ".\nJugando en modo solitario.", 
                "Aviso", 
                JOptionPane.WARNING_MESSAGE);
        }

        // Iniciar el motor del juego
        new Thread(new GameLoop(miTablero, red)).start();

        // Configurar controles de teclado
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (miTablero.estaEnGameOver() || juegoTerminado) return;
                
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> miTablero.moverIzquierda();
                    case KeyEvent.VK_RIGHT -> miTablero.moverDerecha();
                    case KeyEvent.VK_UP -> miTablero.rotar();
                    case KeyEvent.VK_DOWN -> miTablero.bajar();
                }
                // Enviar actualización después de cada movimiento
                if (red != null) red.enviarTablero(miTablero.serializar());
            }
        });
        
        setFocusable(true);
        requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}