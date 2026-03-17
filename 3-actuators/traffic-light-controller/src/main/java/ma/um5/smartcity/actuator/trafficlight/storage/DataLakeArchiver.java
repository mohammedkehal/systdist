package ma.um5.smartcity.actuator.trafficlight.storage;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Properties;

public class DataLakeArchiver {

    // Le fichier où toutes les données de la ville seront sauvegardées
    private static final String FICHIER_ARCHIVE = "archives_smartcity.csv";

    public static void main(String[] args) {
        System.out.println("=== 🗄️ DÉMARRAGE DU DATA LAKE (ARCHIVAGE CENTRAL) ===");

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-archivage-global");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);

        // Magie : Ce consommateur s'abonne à TOUS les topics de la ville en même temps !
        consumer.subscribe(Arrays.asList(
                "smartcity-pollution",
                "smartcity-alertes",
                "smartcity-traffic",
                "smartcity-noise"
        ));

        System.out.println("✅ Système d'archivage connecté. Écriture dans : " + FICHIER_ARCHIVE + "\n");

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(2000));

            for (ConsumerRecord<String, String> record : records) {
                String timestamp = dtf.format(LocalDateTime.now());
                String topic = record.topic();
                String zone = record.key();
                String valeur = record.value();

                // Format CSV : Date;Topic;Zone;Valeur
                String ligneCsv = timestamp + ";" + topic + ";" + zone + ";" + valeur;

                // Sauvegarde physique dans le fichier
                sauvegarderDansFichier(ligneCsv);
                System.out.println("💾 Enregistré : " + ligneCsv);
            }
        }
    }

    private static void sauvegarderDansFichier(String ligne) {
        // Le paramètre 'true' permet d'ajouter à la fin du fichier sans écraser le contenu précédent
        try (FileWriter fw = new FileWriter(FICHIER_ARCHIVE, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println(ligne);
        } catch (IOException e) {
            System.err.println("❌ Erreur d'écriture dans les archives : " + e.getMessage());
        }
    }
}