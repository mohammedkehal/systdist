package ma.um5.smartcity.sensor.pollution;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ma.um5.smartcity.models.PollutionData;

import java.util.Random;

@Path("/pollution")
public class PollutionResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public PollutionData getCurrentPollution() {
        Random r = new Random();
        // Simule un taux de CO2 entre 300 et 600 ppm
        double taux = 300 + (300 * r.nextDouble());
        return new PollutionData("CAPTEUR-RABAT-01", taux);
    }
}