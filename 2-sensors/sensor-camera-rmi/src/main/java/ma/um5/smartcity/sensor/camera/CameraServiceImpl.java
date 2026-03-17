package ma.um5.smartcity.sensor.camera;

import ma.um5.smartcity.models.Alerte;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Random;

public class CameraServiceImpl extends UnicastRemoteObject implements CameraService {

    public CameraServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public Alerte analyserImage(String zone) throws RemoteException {
        Random random = new Random();
        String normalizedZone = zone == null || zone.isBlank() ? "Centre" : zone;

        String[] scenarios;
        if ("Centre".equalsIgnoreCase(normalizedZone)) {
            scenarios = new String[]{"Embouteillage detecte", "Trafic fluide", "Accident mineur", "Vehicule arrete"};
        } else if ("Agdal".equalsIgnoreCase(normalizedZone)) {
            scenarios = new String[]{"Trafic fluide", "Embouteillage detecte", "Pietons nombreux", "Accident mineur"};
        } else if ("Hay Riad".equalsIgnoreCase(normalizedZone)) {
            scenarios = new String[]{"Trafic fluide", "Vehicule arrete", "Embouteillage detecte", "Livraison bloquante"};
        } else {
            scenarios = new String[]{"Trafic fluide", "Ralentissement ponctuel", "Embouteillage detecte", "Accident mineur"};
        }

        String detection = scenarios[random.nextInt(scenarios.length)];
        System.out.println("[Camera " + normalizedZone + "] Analyse : " + detection);

        if ("Trafic fluide".equals(detection)) {
            return new Alerte("INFO", "Aucune action", normalizedZone);
        }

        return new Alerte("URGENCE", "Alerte visuelle : " + detection, normalizedZone);
    }
}
