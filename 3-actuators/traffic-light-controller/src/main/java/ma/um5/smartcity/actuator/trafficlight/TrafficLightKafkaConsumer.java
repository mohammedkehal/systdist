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
        System.out.println("=== DEMARRAGE DE L'ACTIONNEUR DES FEUX DE CIRCULATION (KAFKA) ===");

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-feux-circulation");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        TrafficLightRpcClient rpcClient = new TrafficLightRpcClient();

        consumer.subscribe(Collections.singletonList("smartcity-alertes"));
        System.out.println("Feux de circulation en ecoute sur le reseau d'urgence.");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));

            for (ConsumerRecord<String, String> record : records) {
                String zone = record.key();
                String message = record.value();

                System.out.println("[ALERTE RECU PAR LES FEUX]");
                System.out.println("   Zone : " + zone);
                System.out.println("   Details : " + message);

                try {
                    String nextState = message != null && message.toLowerCase().contains("aucune action") ? "VERT" : "ROUGE";
                    String response = rpcClient.setStatus(zone, nextState);
                    System.out.println("   ACTION RPC : " + response);
                } catch (Exception e) {
                    System.err.println("   ERREUR RPC : " + e.getMessage());
                }

                System.out.println("--------------------------------------------------");
            }
        }
    }
}
