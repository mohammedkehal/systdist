package ma.um5.smartcity.sensor.noise;

import java.net.ServerSocket;
import java.net.Socket;

public class ServeurNoiseTCP {
    public static void main(String[] args) {
        int port = 9090; // Le port choisi pour notre capteur de bruit

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Démarrage du capteur de bruit (Sockets TCP)...");
            System.out.println("Capteur en écoute sur le port : " + port);

            // Le serveur tourne en boucle pour accepter d'éventuelles multiples connexions
            while (true) {
                Socket clientSocket = serverSocket.accept(); // Bloque jusqu'à ce qu'un client se connecte
                System.out.println("Nouvelle connexion établie avec le Service Central : " + clientSocket.getInetAddress());

                // On confie la tâche d'envoi des données à un nouveau Thread
                new Thread(new NoiseDataSender(clientSocket)).start();
            }
        } catch (Exception e) {
            System.err.println("Erreur sur le serveur TCP : " + e.getMessage());
            e.printStackTrace();
        }
    }
}