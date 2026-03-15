package ma.um5.smartcity.actuator.trafficlight;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

public class TrafficLightKafkaConsumer {

    public static void main(String[] args) {
        System.out.println("=== 🚦 DÉMARRAGE DE L'ACTIONNEUR DES FEUX DE CIRCULATION (KAFKA) ===");

        // 1. Configuration du Consommateur Kafka
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-feux-circulation");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);

        // 2. On s'abonne au topic des alertes d'urgence
        consumer.subscribe(Collections.singletonList("smartcity-alertes"));
        System.out.println("✅ Feux de circulation en écoute sur le réseau d'urgence...\n");

        // 3. Boucle infinie pour écouter les alertes
        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                System.out.println("🚨 [ALERTE REÇUE PAR LES FEUX DE CIRCULATION]");
                System.out.println("   📍 Zone concernée : " + record.key());
                System.out.println("   📄 Détails : " + record.value());

                // Action métier (simulation de changement des feux)
                System.out.println("   🔴 ACTION IMMÉDIATE : Passage de tous les feux au ROUGE dans la " + record.key() + " pour bloquer le trafic !");
                System.out.println("--------------------------------------------------");
            }
        }
    }
}