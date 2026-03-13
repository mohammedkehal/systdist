package ma.um5.smartcity.sensor.camera;

import ma.um5.smartcity.models.Alerte;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Random;

public class CameraServiceImpl extends UnicastRemoteObject implements CameraService {

    // Le constructeur doit déclarer la RemoteException
    public CameraServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public Alerte analyserImage() throws RemoteException {
        String[] scenarios = {"Trafic fluide", "Embouteillage détecté", "Accident mineur", "Véhicule arrêté"};
        String detection = scenarios[new Random().nextInt(scenarios.length)];

        System.out.println("[Caméra locale] Traitement d'image... Résultat : " + detection);

        // On crée une alerte géolocalisée à Rabat pour le projet
        if (detection.equals("Trafic fluide")) {
            return new Alerte("INFO", "Aucune action", "Avenue Mohammed V - Rabat");
        } else {
            return new Alerte("URGENCE", "Alerte visuelle : " + detection, "Avenue Mohammed V - Rabat");
        }
    }
}