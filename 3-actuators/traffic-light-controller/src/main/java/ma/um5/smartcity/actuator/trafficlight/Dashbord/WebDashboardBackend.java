package ma.um5.smartcity.actuator.trafficlight.Dashbord;


import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.java_websocket.server.WebSocketServer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.json.JSONObject;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.Arrays;
import java.util.Properties;

public class WebDashboardBackend extends WebSocketServer {

    public WebDashboardBackend(InetSocketAddress address) {
        super(address);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("🌐 Navigateur Web Connecté !");
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("❌ Navigateur Web Déconnecté.");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {}

    @Override
    public void onError(WebSocket conn, Exception ex) { ex.printStackTrace(); }

    @Override
    public void onStart() {
        System.out.println("🚀 Serveur WebSocket démarré sur le port : " + getPort());
    }

    public static void main(String[] args) {
        // 1. Démarrer le serveur WebSocket (Port 8888)
        WebDashboardBackend server = new WebDashboardBackend(new InetSocketAddress("localhost", 8888));
        server.start();

        // 2. Configurer le consommateur Kafka
        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-web-dashboard");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Arrays.asList("smartcity-pollution", "smartcity-alertes", "smartcity-traffic", "smartcity-noise"));

        System.out.println("📡 Pont Kafka <-> Web activé. En attente de données...");

        // 3. Boucle infinie : Lire Kafka -> Pousser vers le Web
        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));

            for (ConsumerRecord<String, String> record : records) {
                String topic = record.topic();
                String message = record.value();

                // Formatage en JSON pour le Javascript
                JSONObject json = new JSONObject();
                json.put("topic", topic);
                json.put("zone", record.key());
                json.put("message", message);

                // Implémentation du système de recommandation selon le PDF
                String recommandation = "";
                if (topic.equals("smartcity-traffic") && (message.contains("4") || message.contains("5"))) {
                    recommandation = "Congestion détectée ➔ Recommandation : Allonger feu vert";
                } else if (topic.equals("smartcity-pollution") && message.contains("50")) {
                    recommandation = "Pollution élevée ➔ Recommandation : Réduire trafic";
                } else if (topic.equals("smartcity-alertes") && message.contains("Embouteillage")) {
                    recommandation = "Accident détecté ➔ Recommandation : Déviation";
                }
                json.put("recommandation", recommandation);

                // Envoi en temps réel au navigateur
                server.broadcast(json.toString());
            }
        }
    }
}