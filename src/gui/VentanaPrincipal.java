package gui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import logic.GameLoop;
import network.Cliente;

public class VentanaPrincipal extends JFrame {
    private CardLayout pantallas;
    private JPanel contenedorPrincipal;
    
    private TableroGrafico miTablero;
    private TableroGrafico tableroOponente;
    private Cliente red;
    private boolean juegoTerminado = false;

    public VentanaPrincipal() {
        this.setTitle("Tetris Multijugador ");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(750, 800); 
        
        pantallas = new CardLayout();
        contenedorPrincipal = new JPanel(pantallas);
        
        // Añadimos las pantallas al mazo
        contenedorPrincipal.add(crearPantallaMenu(), "MENU");
        contenedorPrincipal.add(crearPantallaJuego(), "JUEGO");
        
        this.add(contenedorPrincipal);
        this.setLocationRelativeTo(null);
        pantallas.show(contenedorPrincipal, "MENU");
    }

    private JPanel crearPantallaMenu() {
        // Panel con dibujo de imagen de fondo
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Intenta cargar la imagen desde la carpeta resources
                ImageIcon fondo = new ImageIcon("resources/fondo.jpg"); 
                if (fondo.getImage() != null) {
                    g.drawImage(fondo.getImage(), 0, 0, getWidth(), getHeight(), this);
                    // Capa oscura para legibilidad
                    g.setColor(new Color(0, 0, 0, 130)); 
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        GridBagConstraints gbc = new GridBagConstraints();
        
        // Título
        JLabel titulo = new JLabel("TETRIS MULTIJUGADOR");
        titulo.setFont(new Font("Monospaced", Font.BOLD, 45));
        titulo.setForeground(Color.WHITE);
        gbc.gridy = 0; gbc.insets = new Insets(0, 0, 40, 0);
        panel.add(titulo, gbc);

        // Botón Jugar
        JButton btnPlay = new JButton(" JUGAR AHORA ");
        btnPlay.setFont(new Font("Monospaced", Font.BOLD, 25));
        btnPlay.setBackground(new Color(225, 215, 190));
        btnPlay.setFocusable(false);
        btnPlay.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btnPlay.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Animación simple al pasar el mouse
        btnPlay.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnPlay.setBackground(Color.WHITE); }
            public void mouseExited(MouseEvent e) { btnPlay.setBackground(new Color(225, 215, 190)); }
        });

        btnPlay.addActionListener(e -> iniciarTodoElJuego());
        
        gbc.gridy = 1;
        panel.add(btnPlay, gbc);

        return panel;
    }

    private JPanel crearPantallaJuego() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 25, 25));

        this.miTablero = new TableroGrafico(false);
        this.tableroOponente = new TableroGrafico(true);

        JPanel panelTableros = new JPanel(new GridLayout(1, 2, 10, 0));
        panelTableros.setOpaque(false);
        
        panelTableros.add(crearSeccionJuego(this.miTablero, "TÚ"));
        panelTableros.add(crearSeccionJuego(this.tableroOponente, "OPONENTE"));
        
        panel.add(panelTableros, BorderLayout.CENTER);

        // Botón de reinicio en la parte inferior
        JButton btnReiniciar = new JButton("REINICIAR PARTIDA");
        btnReiniciar.setFont(new Font("Monospaced", Font.BOLD, 14));
        btnReiniciar.setBackground(new Color(225, 215, 190));
        btnReiniciar.setFocusable(false);
        btnReiniciar.addActionListener(e -> reiniciarTodo());
        
        JPanel panelSur = new JPanel();
        panelSur.setOpaque(false);
        panelSur.add(btnReiniciar);
        panel.add(panelSur, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearSeccionJuego(TableroGrafico tab, String nombre) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel l = new JLabel(nombre, 0);
        l.setForeground(new Color(225, 215, 190));
        l.setFont(new Font("Monospaced", Font.BOLD, 20));
        
        // Contenedor FlowLayout para evitar que el tablero se estire
        JPanel contenedorTablero = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        contenedorTablero.setOpaque(false);
        contenedorTablero.add(tab);
        
        p.add(l, BorderLayout.NORTH);
        p.add(contenedorTablero, BorderLayout.CENTER);
        return p;
    }

    private void iniciarTodoElJuego() {
        inicializarRed();
        pantallas.show(contenedorPrincipal, "JUEGO");
        
        new Thread(new GameLoop(this.miTablero, this.red)).start();
        
        this.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { manejarControles(e); }
        });
        
        this.setFocusable(true);
        this.requestFocusInWindow();
        new Timer(500, e -> verificarEstado()).start();
    }

    private void inicializarRed() {
        String ip = JOptionPane.showInputDialog(this, "IP del servidor:", "127.0.0.1");
        if (ip == null || ip.isEmpty()) ip = "127.0.0.1";
        this.red = new Cliente();
        try { this.red.conectar(ip, 5000, this.tableroOponente); } 
        catch (Exception e) { System.err.println("Modo Local."); }
    }

    private void manejarControles(KeyEvent e) {
        if (juegoTerminado || miTablero.estaEnGameOver()) return;
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> miTablero.moverIzquierda();
            case KeyEvent.VK_RIGHT -> miTablero.moverDerecha();
            case KeyEvent.VK_UP -> miTablero.rotar();
            case KeyEvent.VK_DOWN -> miTablero.bajar();
        }
        actualizarEstadoRed();
    }

    private void actualizarEstadoRed() {
        if (this.red != null) this.red.enviarTablero(this.miTablero.serializar());
        this.miTablero.repaint();
    }

    private void verificarEstado() {
        if (juegoTerminado) return;
        if (miTablero.estaEnGameOver()) {
            juegoTerminado = true;
            JOptionPane.showMessageDialog(this, "GAME OVER");
        } else if (tableroOponente.estaEnGameOver()) {
            juegoTerminado = true;
            JOptionPane.showMessageDialog(this, "¡VICTORIA!");
        }
    }

    private void reiniciarTodo() {
        this.miTablero.reiniciar();
        this.tableroOponente.reiniciar();
        this.juegoTerminado = false;
        actualizarEstadoRed();
        this.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}