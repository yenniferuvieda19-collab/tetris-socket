package network;

import java.io.*;
import java.net.*;
import gui.TableroGrafico;

public class Cliente {
    private PrintWriter out;
    private Socket socket;

    public void conectar(String ip, int puerto, TableroGrafico tableroOponente) throws IOException {
        this.socket = new Socket(ip, puerto);
        this.out = new PrintWriter(socket.getOutputStream(), true);
        
        // ESTE HILO ES EL QUE HACE QUE LAS FICHAS DEL RIVAL BAJEN
        new Thread(() -> {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String linea;
                while ((linea = in.readLine()) != null) {
                    // Cuando llega un mensaje del servidor, actualizamos el tablero de la derecha
                    tableroOponente.deserializar(linea);
                }
            } catch (IOException e) {
                System.err.println("Conexión con el rival perdida.");
            }
        }).start();
    }

    public void enviarTablero(String datos) {
        if (out != null) {
            out.println(datos);
        }
    }
}