package ma.um5.smartcity.central.clients;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class NoiseTcpClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int TCP_PORT = 9090;

    public String recevoirUneDonnee(String zone) {
        try (Socket socket = new Socket(SERVER_ADDRESS, TCP_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            out.println(zone);
            return in.readLine();

        } catch (Exception e) {
            return null;
        }
    }

    public void ecouterBruit() {
        System.out.println("Service Central : Connexion au capteur de bruit (TCP)...");

        try (Socket socket = new Socket(SERVER_ADDRESS, TCP_PORT);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            System.out.println("Connecte. Ecoute des niveaux sonores :");
            out.println("Centre");

            String donnees;
            int compteur = 0;
            while ((donnees = in.readLine()) != null && compteur < 3) {
                System.out.println("   -> Nuisance sonore detectee : " + donnees);
                compteur++;
            }

        } catch (Exception e) {
            System.err.println("Erreur de connexion au capteur TCP : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        NoiseTcpClient client = new NoiseTcpClient();
        client.ecouterBruit();
    }
}
