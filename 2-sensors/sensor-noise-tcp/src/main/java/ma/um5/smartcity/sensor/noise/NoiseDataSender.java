package ma.um5.smartcity.sensor.noise;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class NoiseDataSender implements Runnable {
    private Socket clientSocket;

    public NoiseDataSender(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        // PrintWriter permet d'écrire du texte facilement dans le flux réseau
        try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {
            Random random = new Random();

            System.out.println("Début de la transmission des données de bruit...");

            // Boucle infinie : le capteur envoie des données tant que la connexion est ouverte
            while (!clientSocket.isClosed()) {
                // Simule un niveau sonore entre 40 et 100 dB (décibels) à Rabat
                int decibels = 40 + random.nextInt(60);

                // On formate la donnée en un petit JSON simple à la main
                String data = String.format("{\"capteurId\":\"BRUIT-RABAT-AGDAL\", \"decibels\":%d}", decibels);

                out.println(data); // Envoi sur le réseau
                System.out.println("Transmis : " + data);

                // Pause de 2 secondes avant la prochaine lecture
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            System.out.println("Connexion terminée avec le client.");
        }
    }
}