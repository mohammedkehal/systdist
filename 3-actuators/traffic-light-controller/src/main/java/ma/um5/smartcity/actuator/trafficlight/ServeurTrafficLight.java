package ma.um5.smartcity.actuator.trafficlight;

import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import java.net.URI;

public class ServeurTrafficLight {
    public static void main(String[] args) {
        // On utilise le port 8083 pour ne pas faire de conflit avec les capteurs
        String baseUri = "http://localhost:8083/";
        ResourceConfig config = new ResourceConfig(TrafficLightResource.class);

        System.out.println("Démarrage de l'actionneur : Contrôleur de Feux de Signalisation...");
        JdkHttpServerFactory.createHttpServer(URI.create(baseUri), config);

        System.out.println("🚦 Actionneur prêt ! En attente d'ordres sur : " + baseUri + "trafficlight");
    }
}