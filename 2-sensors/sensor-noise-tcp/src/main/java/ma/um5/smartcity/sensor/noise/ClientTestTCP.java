package ma.um5.smartcity.sensor.noise;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class ClientTestTCP {
    public static void main(String[] args) {
        String serverAddress = "localhost";
        int port = 9090;

        System.out.println("Tentative de connexion au capteur de bruit...");

        // 1. On se connecte au port 9090
        try (Socket socket = new Socket(serverAddress, port);
             // 2. On prépare un "lecteur" pour lire le flux de texte entrant
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("✅ Connecté avec succès ! En attente des données (appuyez sur le carré rouge pour stopper)...\n");

            String donneesRecues;
            // 3. Boucle infinie : on lit chaque ligne envoyée par le serveur
            while ((donneesRecues = in.readLine()) != null) {
                System.out.println("📡 Flux entrant : " + donneesRecues);
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion : " + e.getMessage());
            System.err.println("Avez-vous bien lancé le ServeurNoiseTCP en premier ?");
        }
    }
}