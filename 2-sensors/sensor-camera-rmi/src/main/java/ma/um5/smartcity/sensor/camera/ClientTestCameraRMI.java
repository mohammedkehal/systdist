package ma.um5.smartcity.sensor.camera;

import ma.um5.smartcity.models.Alerte;
import java.rmi.Naming;

public class ClientTestCameraRMI {
    public static void main(String[] args) {
        try {
            System.out.println("Recherche de la caméra sur le réseau...");

            // 1. On cherche l'objet distant via l'annuaire
            CameraService camera = (CameraService) Naming.lookup("rmi://localhost:1099/CameraService");

            // 2. On appelle la méthode COMME SI elle était locale ! (C'est la magie de RMI)
            System.out.println("Déclenchement de l'analyse d'image à distance...\n");
            Alerte alerteRecue = camera.analyserImage("Centre");

            // 3. On affiche le résultat désérialisé
            System.out.println("=== ALERTE REÇUE DEPUIS LA CAMÉRA ===");
            System.out.println("Type    : " + alerteRecue.getTypeAlerte());
            System.out.println("Message : " + alerteRecue.getRecommandation());
            System.out.println("Zone    : " + alerteRecue.getZone());

        } catch (Exception e) {
            System.err.println("Erreur côté client : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
