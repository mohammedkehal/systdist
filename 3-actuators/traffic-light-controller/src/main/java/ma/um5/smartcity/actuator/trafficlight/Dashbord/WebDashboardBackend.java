package ma.um5.smartcity.actuator.trafficlight.Dashbord;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import org.json.JSONObject;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WebDashboardBackend extends WebSocketServer {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:[.,]\\d+)?)");
    private static final Pattern POLLUTION_PATTERN = Pattern.compile("Taux\\s*CO2\\s*:\\s*(\\d+(?:[.,]\\d+)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern NOISE_PATTERN = Pattern.compile("Niveau\\s*:\\s*(\\d+(?:[.,]\\d+)?)", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAFFIC_PATTERN = Pattern.compile("Trafic\\s*:\\s*(\\d+(?:[.,]\\d+)?)", Pattern.CASE_INSENSITIVE);

    public WebDashboardBackend(InetSocketAddress address) {
        super(address);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("Web client connected.");
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("Web client disconnected.");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // No message is expected from the frontend for now.
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("WebSocket server started on port: " + getPort());
    }

    public static void main(String[] args) {
        WebDashboardBackend server = new WebDashboardBackend(new InetSocketAddress("localhost", 8888));
        server.start();

        Properties props = new Properties();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ConsumerConfig.GROUP_ID_CONFIG, "groupe-web-dashboard");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props);
        consumer.subscribe(Arrays.asList("smartcity-pollution", "smartcity-alertes", "smartcity-traffic", "smartcity-noise"));

        System.out.println("Kafka to Web bridge active. Waiting for data...");

        while (true) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));

            for (ConsumerRecord<String, String> record : records) {
                String topic = record.topic();
                String message = record.value();
                double metricValue = extractMetricValue(topic, message);

                JSONObject json = new JSONObject();
                json.put("topic", topic);
                json.put("zone", record.key());
                json.put("message", message);
                json.put("timestamp", Instant.now().toString());
                json.put("metricValue", metricValue);
                json.put("severity", determineSeverity(topic, message, metricValue));
                json.put("kind", determineKind(topic, message));
                json.put("recommandation", determineRecommendation(topic, message, metricValue));

                server.broadcast(json.toString());
            }
        }
    }

    private static double extractMetricValue(String topic, String message) {
        Matcher typedMatcher;
        if ("smartcity-pollution".equals(topic)) {
            typedMatcher = POLLUTION_PATTERN.matcher(message);
            if (typedMatcher.find()) {
                return Double.parseDouble(typedMatcher.group(1).replace(',', '.'));
            }
        }

        if ("smartcity-noise".equals(topic)) {
            typedMatcher = NOISE_PATTERN.matcher(message);
            if (typedMatcher.find()) {
                return Double.parseDouble(typedMatcher.group(1).replace(',', '.'));
            }
        }

        if ("smartcity-traffic".equals(topic)) {
            typedMatcher = TRAFFIC_PATTERN.matcher(message);
            if (typedMatcher.find()) {
                return Double.parseDouble(typedMatcher.group(1).replace(',', '.'));
            }
        }

        Matcher matcher = NUMBER_PATTERN.matcher(message);
        if (!matcher.find()) {
            return 0.0;
        }

        return Double.parseDouble(matcher.group(1).replace(',', '.'));
    }

    private static String determineKind(String topic, String message) {
        if ("smartcity-pollution".equals(topic)) return "Pollution";
        if ("smartcity-traffic".equals(topic)) return "Traffic";
        if ("smartcity-noise".equals(topic)) return "Noise";

        String normalized = message.toLowerCase();
        if (normalized.contains("accident")) return "Accident";
        if (normalized.contains("embouteillage")) return "Congestion";
        if (normalized.contains("arret")) return "Stopped vehicle";
        return "Incident";
    }

    private static String determineSeverity(String topic, String message, double metricValue) {
        if ("smartcity-pollution".equals(topic)) {
            if (metricValue >= 500) return "critical";
            if (metricValue >= 420) return "high";
            if (metricValue >= 360) return "medium";
            return "low";
        }

        if ("smartcity-traffic".equals(topic)) {
            if (metricValue >= 45) return "critical";
            if (metricValue >= 35) return "high";
            if (metricValue >= 24) return "medium";
            return "low";
        }

        if ("smartcity-noise".equals(topic)) {
            if (metricValue >= 85) return "critical";
            if (metricValue >= 75) return "high";
            if (metricValue >= 65) return "medium";
            return "low";
        }

        String normalized = message.toLowerCase();
        if (normalized.contains("accident")) return "critical";
        if (normalized.contains("embouteillage") || normalized.contains("arrete")) return "high";
        if (normalized.contains("urgence")) return "medium";
        return "low";
    }

    private static String determineRecommendation(String topic, String message, double metricValue) {
        String severity = determineSeverity(topic, message, metricValue);
        String normalized = message.toLowerCase();

        if ("smartcity-traffic".equals(topic)) {
            if ("critical".equals(severity) || "high".equals(severity)) {
                return "Extend green lights and redirect flow to alternate corridors.";
            }
            if ("medium".equals(severity)) {
                return "Prepare adaptive signal timing for the next cycle.";
            }
            return "Traffic stays fluid. Keep the standard cycle.";
        }

        if ("smartcity-pollution".equals(topic)) {
            if ("critical".equals(severity) || "high".equals(severity)) {
                return "Reduce traffic density and activate air-quality warnings.";
            }
            if ("medium".equals(severity)) {
                return "Watch emissions closely and prepare mitigation messages.";
            }
            return "Air quality is acceptable.";
        }

        if ("smartcity-noise".equals(topic)) {
            if ("critical".equals(severity) || "high".equals(severity)) {
                return "Inspect the noise source and alert nearby operators.";
            }
            return "No acoustic escalation required.";
        }

        if (normalized.contains("accident")) {
            return "Dispatch emergency response and open a protected detour.";
        }
        if (normalized.contains("embouteillage")) {
            return "Retime signals and suggest alternate routes.";
        }
        if (normalized.contains("arrete")) {
            return "Secure the lane and notify road assistance.";
        }
        return "Keep monitoring the incident channel.";
    }
}
