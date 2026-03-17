package ma.um5.smartcity.actuator.trafficlight;

import jakarta.xml.ws.Endpoint;

public class ServeurTrafficLightRPC {
    public static void main(String[] args) {
        String url = "http://localhost:8083/trafficlight";

        System.out.println("Démarrage de l'actionneur : Contrôleur de Feux (JAX-RPC)...");
        Endpoint.publish(url, new TrafficLightRPCImpl());

        System.out.println("🚦 Actionneur prêt ! En attente d'ordres sur : " + url + "?wsdl");
    }
}