package ma.um5.smartcity.actuator.trafficlight;

import jakarta.jws.WebService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@WebService(endpointInterface = "ma.um5.smartcity.actuator.trafficlight.TrafficLightRPC")
public class TrafficLightRPCImpl implements TrafficLightRPC {

    private static final Map<String, String> ETATS_PAR_ZONE = new ConcurrentHashMap<>();

    private String normalizeZone(String zone) {
        return zone == null || zone.isBlank() ? "Centre" : zone.trim();
    }

    @Override
    public String getStatus(String zone) {
        String normalizedZone = normalizeZone(zone);
        return ETATS_PAR_ZONE.getOrDefault(normalizedZone, "VERT");
    }

    @Override
    public String setStatus(String zone, String nouvelEtat) {
        String normalizedZone = normalizeZone(zone);
        String nextState = (nouvelEtat == null || nouvelEtat.isBlank()) ? "VERT" : nouvelEtat.toUpperCase();
        ETATS_PAR_ZONE.put(normalizedZone, nextState);
        System.out.println("[ACTIONNEUR] Ordre RPC recu pour " + normalizedZone + " -> " + nextState);
        return "Succes : le feu de " + normalizedZone + " est maintenant " + nextState;
    }
}
