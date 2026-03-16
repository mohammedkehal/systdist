package ma.um5.smartcity.sensor.noise;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class NoiseDataSender implements Runnable {
    private final Socket clientSocket;

    public NoiseDataSender(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            Random random = new Random();
            String zone = in.readLine();
            String normalizedZone = zone == null || zone.isBlank() ? "Centre" : zone.trim();

            int baseLevel;
            if ("Centre".equalsIgnoreCase(normalizedZone)) {
                baseLevel = 74;
            } else if ("Agdal".equalsIgnoreCase(normalizedZone)) {
                baseLevel = 68;
            } else if ("Hay Riad".equalsIgnoreCase(normalizedZone)) {
                baseLevel = 63;
            } else {
                baseLevel = 58;
            }

            int decibels = Math.max(42, Math.min(98, baseLevel + random.nextInt(12) - 4));
            String data = String.format(
                "{\"capteurId\":\"BRUIT-%s\",\"zone\":\"%s\",\"decibels\":%d}",
                normalizedZone.toUpperCase().replace(" ", "-"),
                normalizedZone,
                decibels
            );

            out.println(data);
            System.out.println("Transmis : " + data);
        } catch (Exception e) {
            System.out.println("Connexion terminee avec le client.");
        }
    }
}
