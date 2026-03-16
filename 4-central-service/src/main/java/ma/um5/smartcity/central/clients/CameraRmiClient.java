package ma.um5.smartcity.central.clients;

import ma.um5.smartcity.sensor.camera.CameraService;
import ma.um5.smartcity.models.Alerte;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class CameraRmiClient {

    public Alerte lireAlerteCamera(String zone) {
        try {
            System.out.println("Service Central : Connexion à la Caméra (RMI)...");

            // 1. On se connecte à l'annuaire RMI (sur le port par défaut 1099)
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            // 2. On cherche notre caméra par son nom ("CameraService")
            CameraService camera = (CameraService) registry.lookup("CameraService");

            // 3. On déclenche l'analyse à distance !
            return camera.analyserImage(zone);

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion RMI (Caméra) : " + e.getMessage());
            return null;
        }
    }

    // --- TEST IMMÉDIAT ---
    public static void main(String[] args) {
        CameraRmiClient client = new CameraRmiClient();
        Alerte alerte = client.lireAlerteCamera("Centre");

        if (alerte != null) {
            System.out.println("✅ Succès ! Alerte interceptée par le Service Central :");
            // On utilise les VRAIS getters de ta classe Alerte !
            System.out.println("   -> Situation : " + alerte.getTypeAlerte());
            System.out.println("   -> Action recommandée : " + alerte.getRecommandation());
            System.out.println("   -> Zone : " + alerte.getZone());
        }
    }
}
