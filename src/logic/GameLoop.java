package logic;

import gui.TableroGrafico;
import network.Cliente;

public class GameLoop implements Runnable {
    private TableroGrafico tablero;
    private Cliente clienteRed;

    public GameLoop(TableroGrafico tablero, Cliente clienteRed) {
        this.tablero = tablero;
        this.clienteRed = clienteRed;
    }

    @Override
    public void run() {
        while (true) {
            try {
                // Velocidad de caída constante (800ms)
                Thread.sleep(800); 

                if (!tablero.estaEnGameOver()) {
                    // 1. Mueve la pieza hacia abajo en el juego local
                    tablero.bajar(); 
                    
                    // 2. Notifica al servidor el nuevo estado para que el rival lo vea
                    if (clienteRed != null) {
                        clienteRed.enviarTablero(tablero.serializar());
                    }
                }
            } catch (InterruptedException e) { 
                // Detiene el hilo si el juego se cierra o se interrumpe
                break; 
            }
        }
    }
}