package ma.um5.smartcity.sensor.flux;


import jakarta.xml.ws.Endpoint;

public class ServeurFluxWS {
    public static void main(String[] args) {
        String url = "http://0.0.0.0:8081/flux";

        System.out.println("Démarrage du capteur de flux de véhicules...");
        Endpoint.publish(url, new FluxWebServiceImpl());
        System.out.println("Capteur JAX-WS déployé avec succès !");
        System.out.println("WSDL disponible sur : " + url + "?wsdl");
    }
}