package ma.um5.smartcity.sensor.pollution;

import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import java.net.URI;

public class ServeurPollutionRest {
    public static void main(String[] args) {
        String baseUri = "http://localhost:8082/";
        ResourceConfig config = new ResourceConfig(PollutionResource.class);

        System.out.println("Démarrage du capteur de pollution (REST)...");
        JdkHttpServerFactory.createHttpServer(URI.create(baseUri), config);

        System.out.println("Capteur REST opérationnel sur : " + baseUri + "pollution");
        System.out.println("Format de sortie : JSON");
    }
}