package ma.um5.smartcity.actuator.trafficlight;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class EnvironnementActuator {

    // Seuil de pollution critique
    private static final double SEUIL_CRITIQUE = 50.0;

    public static void main(String[] args) {
        System.out.println("=== 🌿 DÉMARRAGE DU MONITEUR ENVIRONNEMENTAL ===");

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-ecologie");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList("smartcity-pollution"));

        System.out.println("✅ Surveillance de la qualité de l'air activée...\n");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                String zone = record.key();
                String message = record.value();

                System.out.println("📊 Donnée reçue pour [" + zone + "] : " + message);

                // Extraction du taux (on cherche le nombre dans la chaîne "Taux CO2 : XX.XX ppm")
                try {
                    String valeurTexte = message.replace("Taux CO2 : ", "").replace(" ppm", "").replace(",", ".");
                    double taux = Double.parseDouble(valeurTexte);

                    if (taux > SEUIL_CRITIQUE) {
                        System.out.println("⚠️ [ALERTE POLLUTION] Niveau critique détecté !");
                        System.out.println("📢 ACTION : Notification envoyée à la mairie de " + zone);
                        System.out.println("📢 ACTION : Affichage sur les panneaux urbains : 'Réduisez votre vitesse'");
                    } else {
                        System.out.println("✅ Qualité de l'air stable.");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erreur d'analyse des données : " + e.getMessage());
                }
                System.out.println("--------------------------------------------------");
            }
        }
    }
}