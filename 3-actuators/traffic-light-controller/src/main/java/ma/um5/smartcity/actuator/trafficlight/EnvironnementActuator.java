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

    private static final double SEUIL_MODERE = 430.0;
    private static final double SEUIL_CRITIQUE = 500.0;

    public static void main(String[] args) {
        System.out.println("=== DEMARRAGE DU MONITEUR ENVIRONNEMENTAL ===");

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-ecologie");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Collections.singletonList("smartcity-pollution"));

        System.out.println("Surveillance de la qualite de l'air activee.");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                String zone = record.key();
                String message = record.value();

                System.out.println("Donnee recue pour [" + zone + "] : " + message);

                try {
                    String valeurTexte = message.replace("Taux CO2 : ", "").replace(" ppm", "").replace(",", ".");
                    double taux = Double.parseDouble(valeurTexte);

                    if (taux >= SEUIL_CRITIQUE) {
                        System.out.println("[ALERTE POLLUTION] Niveau critique detecte.");
                        System.out.println("ACTION : Notification envoyee a la mairie de " + zone);
                        System.out.println("ACTION : Affichage sur les panneaux urbains : 'Limiter le trafic dans " + zone + "'");
                    } else if (taux >= SEUIL_MODERE) {
                        System.out.println("[SURVEILLANCE POLLUTION] Niveau eleve detecte.");
                        System.out.println("ACTION : Preparation de messages de sensibilisation pour " + zone);
                    } else {
                        System.out.println("Qualite de l'air stable.");
                    }
                } catch (Exception e) {
                    System.err.println("Erreur d'analyse des donnees : " + e.getMessage());
                }
                System.out.println("--------------------------------------------------");
            }
        }
    }
}
