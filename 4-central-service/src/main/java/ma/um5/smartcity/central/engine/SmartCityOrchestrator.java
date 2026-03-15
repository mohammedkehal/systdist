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

public class SmartCityOrchestrator {

    public static void main(String[] args) {
        System.out.println("=== 🏙️ DÉMARRAGE DU CERVEAU GLOBAL DE LA SMART CITY ===");

        // 1. Initialisation de tous les clients
        PollutionRestClient clientPollution = new PollutionRestClient();
        CameraRmiClient clientCamera = new CameraRmiClient();
        FluxSoapClient clientFlux = new FluxSoapClient();
        NoiseTcpClient clientNoise = new NoiseTcpClient();

        // 2. Initialisation du tuyau Kafka
        KafkaDataProducer kafkaProducer = new KafkaDataProducer();

        System.out.println("✅ Architecture hétérogène prête. Lancement du cycle...\n");

        while (true) {
            try {
                System.out.println("\n--- [DÉBUT DU CYCLE DE COLLECTE] ---");

                // --- A. POLLUTION (REST) ---
                System.out.println("🌐 [REST] Requête au capteur de pollution...");
                PollutionData pollution = clientPollution.collecterDonnees();
                if (pollution != null) {
                    String msg = "Taux CO2 : " + String.format("%.2f", pollution.getTauxCO2()) + " ppm";
                    kafkaProducer.envoyerDonnee("smartcity-pollution", pollution.getCapteurId(), msg);
                }

                // --- B. ALERTES CAMÉRA (RMI) ---
                // Note: La classe CameraRmiClient a déjà son propre print interne,
                // mais on peut le garder pour la cohérence.
                Alerte alerte = clientCamera.lireAlerteCamera();
                if (alerte != null) {
                    String msg = "Urgence : " + alerte.getTypeAlerte() + " | Action : " + alerte.getRecommandation();
                    kafkaProducer.envoyerDonnee("smartcity-alertes", alerte.getZone(), msg);
                }

                // --- C. FLUX DE TRAFIC (SOAP) ---
                System.out.println("🧼 [SOAP] Appel du Web Service de trafic...");
                List<Vehicule> vehicules = clientFlux.collecterDonnees();
                if (vehicules != null) {
                    String msg = "Trafic : " + vehicules.size() + " véhicules détectés.";
                    kafkaProducer.envoyerDonnee("smartcity-traffic", "Zone-Rabat-Centre", msg);
                }

                // --- D. NUISANCE SONORE (TCP) ---
                System.out.println("🔌 [TCP] Lecture du flux audio/bruit...");
                String bruit = clientNoise.recevoirUneDonnee();
                if (bruit != null) {
                    kafkaProducer.envoyerDonnee("smartcity-noise", "Zone-Rabat-Bruit", "Niveau : " + bruit + " dB");
                }

                System.out.println("--- [FIN DU CYCLE - ATTENTE 5s] ---");

                Thread.sleep(5000);

            } catch (Exception e) {
                System.err.println("⚠️ Erreur d'orchestration : " + e.getMessage());
            }
        }
    }
}