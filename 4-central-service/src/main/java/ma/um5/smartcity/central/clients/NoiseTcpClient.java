package ma.um5.smartcity.central.clients;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class NoiseTcpClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int TCP_PORT = 9090;

    /**
     * Méthode utilisée par l'Orchestrateur pour lire une seule donnée
     * sans bloquer tout le système.
     */
    public String recevoirUneDonnee() {
        try (Socket socket = new Socket(SERVER_ADDRESS, TCP_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // On lit la première ligne envoyée par le serveur TCP
            return in.readLine();

        } catch (Exception e) {
            // On ne print pas l'erreur complète pour ne pas polluer la console de l'orchestrateur
            return null;
        }
    }

    /**
     * Ta méthode originale pour tester en continu (Boucle de test)
     */
    public void ecouterBruit() {
        System.out.println("Service Central : Connexion au capteur de bruit (TCP)...");

        try (Socket socket = new Socket(SERVER_ADDRESS, TCP_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("✅ Connecté ! Écoute des niveaux sonores :");

            String donnees;
            int compteur = 0;
            // On lit les 3 premières lignes pour le test
            while ((donnees = in.readLine()) != null && compteur < 3) {
                System.out.println("   -> Nuisance sonore détectée : " + donnees + " dB");
                compteur++;
            }

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion au capteur TCP : " + e.getMessage());
        }
    }

    // --- TEST IMMÉDIAT ---
    public static void main(String[] args) {
        NoiseTcpClient client = new NoiseTcpClient();
        client.ecouterBruit();
    }
}