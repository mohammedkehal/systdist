package ma.um5.smartcity.sensor.flux;

import jakarta.jws.WebService;
import ma.um5.smartcity.models.Vehicule;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@WebService(endpointInterface = "ma.um5.smartcity.sensor.flux.FluxWebService")
public class FluxWebServiceImpl implements FluxWebService {

    @Override
    public List<Vehicule> getFluxVehicules(String zone) {
        List<Vehicule> vehicules = new ArrayList<>();
        Random random = new Random();

        // Simule entre 10 et 50 véhicules détectés au moment de l'appel
        int nombreVehicules = 10 + random.nextInt(40);

        String[] types = {"Voiture", "Bus", "Camion", "Moto"};

        for (int i = 0; i < nombreVehicules; i++) {
            String id = UUID.randomUUID().toString().substring(0, 8);
            String type = types[random.nextInt(types.length)];
            vehicules.add(new Vehicule(id, type, zone));
        }

        System.out.println("Capteur [" + zone + "] : " + nombreVehicules + " véhicules détectés.");
        return vehicules;
    }
}