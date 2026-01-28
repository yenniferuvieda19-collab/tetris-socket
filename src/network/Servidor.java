package network;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Servidor {
    // CopyOnWriteArrayList evita errores si un jugador se sale mientras enviamos datos
    private static List<PrintWriter> clientes = new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        int puerto = 5000;
        try (ServerSocket server = new ServerSocket(puerto)) {
            System.out.println("--- Servidor Tetris Fusion (Lao19) ---");
            System.out.println("Esperando jugadores en el puerto " + puerto + "...");

            while (true) {
                Socket s = server.accept();
                PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                clientes.add(out);
                
                // Creamos un hilo para cada cliente que se conecta
                Thread t = new Thread(new Manejador(s, out));
                t.start();
                
                System.out.println("Jugador conectado desde: " + s.getInetAddress());
                System.out.println("Total de jugadores: " + clientes.size());
            }
        } catch (IOException e) {
            System.err.println("Error fatal en el servidor: " + e.getMessage());
        }
    }

    // Esta clase interna maneja la comunicación de cada jugador de forma independiente
    private static class Manejador implements Runnable {
        private Socket socket;
        private PrintWriter miOut;

        public Manejador(Socket s, PrintWriter out) {
            this.socket = s;
            this.miOut = out;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String linea;
                // Leemos lo que envía este jugador (su tablero serializado)
                while ((linea = in.readLine()) != null) {
                    // Reenviamos esos datos a TODOS los demás jugadores conectados
                    for (PrintWriter receptor : clientes) {
                        if (receptor != miOut) {
                            receptor.println(linea);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Conexión finalizada con un jugador.");
            } finally {
                // Si el jugador se desconecta, lo quitamos de la lista
                clientes.remove(miOut);
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Jugador removido. Quedan: " + clientes.size());
            }
        }
    }
}