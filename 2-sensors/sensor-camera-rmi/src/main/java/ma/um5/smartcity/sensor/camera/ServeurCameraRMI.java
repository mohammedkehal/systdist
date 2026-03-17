package ma.um5.smartcity.sensor.camera;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class ServeurCameraRMI {
    public static void main(String[] args) {
        try {
            // 1. Démarrer l'annuaire RMI sur le port standard 1099
            LocateRegistry.createRegistry(1099);

            // 2. Créer l'objet caméra (le capteur)
            CameraServiceImpl cameraSensor = new CameraServiceImpl();

            // 3. Publier la caméra dans l'annuaire avec une URL
            String url = "rmi://localhost:1099/CameraService";
            Naming.rebind(url, cameraSensor);

            System.out.println("Démarrage du capteur Caméra (RMI)...");
            System.out.println("Capteur RMI prêt et en attente sur : " + url);

            // Keep the server process alive so the registry and remote object remain reachable.
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Erreur au démarrage du serveur RMI : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
