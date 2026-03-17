package ma.um5.smartcity.central.engine;

import ma.um5.smartcity.central.clients.CameraRmiClient;
import ma.um5.smartcity.central.clients.FluxSoapClient;
import ma.um5.smartcity.central.clients.NoiseTcpClient;
import ma.um5.smartcity.central.clients.PollutionRestClient;
import ma.um5.smartcity.central.kafka.KafkaDataProducer;
import ma.um5.smartcity.models.Alerte;
import ma.um5.smartcity.models.PollutionData;
import ma.um5.smartcity.models.Vehicule;

import java.util.List;
import java.util.Locale;

public class SmartCityOrchestrator {
    private static final String[] ZONES = {"Centre", "Agdal", "Hay Riad", "Souissi"};

    public static void main(String[] args) {
        System.out.println("=== DEMARRAGE DU CERVEAU GLOBAL DE LA SMART CITY ===");

        PollutionRestClient clientPollution = new PollutionRestClient();
        CameraRmiClient clientCamera = new CameraRmiClient();
        FluxSoapClient clientFlux = new FluxSoapClient();
        NoiseTcpClient clientNoise = new NoiseTcpClient();
        KafkaDataProducer kafkaProducer = new KafkaDataProducer();

        System.out.println("Architecture heterogene prete. Lancement du cycle multi-zones.");

        while (true) {
            try {
                System.out.println("\n--- [DEBUT DU CYCLE DE COLLECTE] ---");

                for (String zone : ZONES) {
                    System.out.println(">>> Zone active : " + zone);

                    PollutionData pollution = clientPollution.collecterDonnees(zone);
                    if (pollution != null) {
                        String msg = "Taux CO2 : " + String.format(Locale.US, "%.2f", pollution.getTauxCO2()) + " ppm";
                        kafkaProducer.envoyerDonnee("smartcity-pollution", zone, msg);
                    }

                    Alerte alerte = clientCamera.lireAlerteCamera(zone);
                    if (alerte != null) {
                        String msg = "Urgence : " + alerte.getTypeAlerte() + " | Action : " + alerte.getRecommandation();
                        kafkaProducer.envoyerDonnee("smartcity-alertes", zone, msg);
                    }

                    List<Vehicule> vehicules = clientFlux.collecterDonnees(zone);
                    if (vehicules != null) {
                        String msg = "Trafic : " + vehicules.size() + " vehicules detectes.";
                        kafkaProducer.envoyerDonnee("smartcity-traffic", zone, msg);
                    }

                    String bruit = clientNoise.recevoirUneDonnee(zone);
                    if (bruit != null) {
                        kafkaProducer.envoyerDonnee("smartcity-noise", zone, bruit);
                    }
                }

                System.out.println("--- [FIN DU CYCLE - ATTENTE 5s] ---");
                Thread.sleep(5000);

            } catch (Exception e) {
                System.err.println("Erreur d'orchestration : " + e.getMessage());
            }
        }
    }
}
