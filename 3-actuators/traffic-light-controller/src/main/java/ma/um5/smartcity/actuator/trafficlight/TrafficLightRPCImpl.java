package ma.um5.smartcity.actuator.trafficlight;

import jakarta.jws.WebService;

@WebService(endpointInterface = "ma.um5.smartcity.actuator.trafficlight.TrafficLightRPC")
public class TrafficLightRPCImpl implements TrafficLightRPC {

    private static String etatActuel = "VERT";

    @Override
    public String getStatus() {
        return etatActuel;
    }

    @Override
    public String setStatus(String nouvelEtat) {
        etatActuel = nouvelEtat.toUpperCase();
        System.out.println("🚨 [ACTIONNEUR] Ordre reçu via RPC ! Le feu passe au : " + etatActuel);
        return "Succès : le feu est maintenant " + etatActuel;
    }
}