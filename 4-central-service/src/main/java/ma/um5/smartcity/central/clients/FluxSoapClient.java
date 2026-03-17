package ma.um5.smartcity.central.clients;


import jakarta.xml.ws.Service;
import ma.um5.smartcity.models.Vehicule;

import javax.xml.namespace.QName;
import java.net.URL;
import java.util.List;

public class FluxSoapClient {

    public List<Vehicule> collecterDonnees(String zone) {
        try {
            // 1. L'adresse du contrat WSDL
            URL url = new URL("http://localhost:8081/flux?wsdl");

            // 2. Identification du service (Namespace + Nom généré par défaut par JAX-WS)
            QName qname = new QName("http://flux.sensor.smartcity.um5.ma/", "FluxWebServiceImplService");

            // 3. Création de la connexion SOAP
            Service service = Service.create(url, qname);

            // 4. On utilise notre Proxy pour appeler la méthode à distance
            FluxSoapProxy proxy = service.getPort(FluxSoapProxy.class);
            return proxy.getFluxVehicules(zone);

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion au capteur de flux (SOAP) : " + e.getMessage());
            return null;
        }
    }

    // --- TEST IMMÉDIAT ---
    public static void main(String[] args) {
        System.out.println("Service Central : Interrogation du capteur de flux (SOAP)...");

        FluxSoapClient client = new FluxSoapClient();
        List<Vehicule> vehicules = client.collecterDonnees("Centre");

        if (vehicules != null && !vehicules.isEmpty()) {
            System.out.println("✅ Succès ! Flux de trafic récupéré :");
            System.out.println("   -> Nombre de véhicules : " + vehicules.size());

        } else {
            System.out.println("⚠️ Aucun véhicule détecté ou erreur de connexion.");
        }
    }
}
