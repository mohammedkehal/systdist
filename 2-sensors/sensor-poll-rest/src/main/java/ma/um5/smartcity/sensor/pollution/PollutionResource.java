package ma.um5.smartcity.sensor.pollution;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import ma.um5.smartcity.models.PollutionData;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Path("/pollution")
public class PollutionResource {
    private static final String DEFAULT_ZONE = "Centre";
    private static final double MIN_PPM = 330.0;
    private static final double MAX_PPM = 690.0;

    private static final Map<String, Double> PREVIOUS_VALUES = new ConcurrentHashMap<>();
    private static final Map<String, Integer> INCIDENT_TICKS = new ConcurrentHashMap<>();

    private static double gaussianPeak(int hour, double center, double width, double amplitude) {
        double distance = hour - center;
        return amplitude * Math.exp(-(distance * distance) / (2 * width * width));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public synchronized PollutionData getCurrentPollution(@QueryParam("zone") String zone) {
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        DayOfWeek day = now.getDayOfWeek();
        String normalizedZone = zone == null || zone.isBlank() ? DEFAULT_ZONE : zone.trim();

        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;

        double backgroundLevel;
        double morningAmplitude;
        double lunchAmplitude;
        double eveningAmplitude;

        if ("Centre".equalsIgnoreCase(normalizedZone)) {
            backgroundLevel = weekend ? 372.0 : 392.0;
            morningAmplitude = weekend ? 28.0 : 110.0;
            lunchAmplitude = weekend ? 18.0 : 44.0;
            eveningAmplitude = weekend ? 48.0 : 132.0;
        } else if ("Agdal".equalsIgnoreCase(normalizedZone)) {
            backgroundLevel = weekend ? 364.0 : 382.0;
            morningAmplitude = weekend ? 24.0 : 92.0;
            lunchAmplitude = weekend ? 28.0 : 52.0;
            eveningAmplitude = weekend ? 40.0 : 116.0;
        } else if ("Hay Riad".equalsIgnoreCase(normalizedZone)) {
            backgroundLevel = weekend ? 350.0 : 368.0;
            morningAmplitude = weekend ? 18.0 : 72.0;
            lunchAmplitude = weekend ? 16.0 : 34.0;
            eveningAmplitude = weekend ? 32.0 : 88.0;
        } else {
            backgroundLevel = weekend ? 345.0 : 360.0;
            morningAmplitude = weekend ? 16.0 : 58.0;
            lunchAmplitude = weekend ? 12.0 : 24.0;
            eveningAmplitude = weekend ? 28.0 : 70.0;
        }

        double morningRush = gaussianPeak(hour, 8.0, 1.6, morningAmplitude);
        double lunchTraffic = gaussianPeak(hour, 13.0, 1.8, lunchAmplitude);
        double eveningRush = gaussianPeak(hour, 18.0, 2.0, eveningAmplitude);
        double nightDrop = gaussianPeak(hour, 3.0, 2.2, 30.0);

        double structuralLevel = backgroundLevel + morningRush + lunchTraffic + eveningRush - nightDrop;

        int incidentTicksRemaining = INCIDENT_TICKS.getOrDefault(normalizedZone, 0);
        if (incidentTicksRemaining == 0 && ThreadLocalRandom.current().nextDouble() < 0.07) {
            incidentTicksRemaining = ThreadLocalRandom.current().nextInt(3, 7);
        }

        double incidentBoost = 0.0;
        if (incidentTicksRemaining > 0) {
            incidentBoost = ThreadLocalRandom.current().nextDouble(18.0, 42.0);
            incidentTicksRemaining--;
        }
        INCIDENT_TICKS.put(normalizedZone, incidentTicksRemaining);

        double sensorNoise = ThreadLocalRandom.current().nextDouble(-6.0, 6.0);
        double targetValue = structuralLevel + incidentBoost + sensorNoise;
        double previousValue = PREVIOUS_VALUES.getOrDefault(normalizedZone, backgroundLevel + 12.0);

        double smoothedValue = previousValue + ((targetValue - previousValue) * 0.38);
        double finalValue = clamp(smoothedValue, MIN_PPM, MAX_PPM);
        PREVIOUS_VALUES.put(normalizedZone, finalValue);

        return new PollutionData("CAPTEUR-" + normalizedZone.toUpperCase().replace(" ", "-"), finalValue);
    }
}
