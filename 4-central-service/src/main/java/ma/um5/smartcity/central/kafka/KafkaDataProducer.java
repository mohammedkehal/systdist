package ma.um5.smartcity.central.kafka;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class KafkaDataProducer {

    private final Producer<String, String> producer;

    public KafkaDataProducer() {
        Properties props = new Properties();
        // L'adresse de ton serveur Kafka local (le port par défaut est 9092)
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        // Comment sérialiser la clé et la valeur du message (en texte simple)
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        this.producer = new KafkaProducer<>(props);
    }

    // Méthode pour envoyer n'importe quelle donnée vers un Topic spécifique
    public void envoyerDonnee(String topic, String cle, String valeur) {
        ProducerRecord<String, String> record = new ProducerRecord<>(topic, cle, valeur);
        producer.send(record, (metadata, exception) -> {
            if (exception == null) {
                System.out.println("📤 [KAFKA] Message envoyé au topic '" + topic + "' | Partition: " + metadata.partition());
            } else {
                System.err.println("❌ [KAFKA] Erreur d'envoi : " + exception.getMessage());
            }
        });
    }

    public void fermer() {
        producer.close();
    }

}