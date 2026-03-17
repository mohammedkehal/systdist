package ma.um5.smartcity.central.clients;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import ma.um5.smartcity.models.PollutionData;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class PollutionRestClient {
    // L'adresse exacte de ton capteur REST
    private static final String REST_URI = "http://localhost:8082/pollution";

    public PollutionData collecterDonnees(String zone) {
        try {
            // 1. Création du client HTTP
            Client client = ClientBuilder.newClient();
            WebTarget target = client.target(REST_URI)
                    .queryParam("zone", URLEncoder.encode(zone, StandardCharsets.UTF_8));

            // 2. Requête GET et transformation magique du JSON en objet PollutionData
            return target.request(MediaType.APPLICATION_JSON).get(PollutionData.class);

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion au capteur de pollution (REST) : " + e.getMessage());
            return null;
        }
    }

    // --- TEST IMMÉDIAT ---
    public static void main(String[] args) {
        System.out.println("Service Central : Tentative de lecture de la pollution...");

        PollutionRestClient client = new PollutionRestClient();
        PollutionData data = client.collecterDonnees("Centre");

        if (data != null) {
            System.out.println("✅ Succès ! Données intégrées dans la mémoire centrale :");
            System.out.println("   -> Capteur : " + data.getCapteurId());
            System.out.println("   -> Taux CO2 : " + String.format("%.2f", data.getTauxCO2()) + " ppm");
        }
    }
}
