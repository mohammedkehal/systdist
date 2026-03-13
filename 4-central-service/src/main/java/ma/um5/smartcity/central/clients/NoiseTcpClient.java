package ma.um5.smartcity.central.clients;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class NoiseTcpClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int TCP_PORT = 9090;

    public void ecouterBruit() {
        System.out.println("Service Central : Connexion au capteur de bruit (TCP)...");

        try (Socket socket = new Socket(SERVER_ADDRESS, TCP_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("✅ Connecté ! Écoute des niveaux sonores (appuyez sur Stop pour quitter) :");

            String donnees;
            // On lit les 3 premières alertes pour le test, puis on arrête
            int compteur = 0;
            while ((donnees = in.readLine()) != null && compteur < 3) {
                System.out.println("   -> Nuisance sonore détectée : " + donnees);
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