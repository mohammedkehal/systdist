package ma.um5.smartcity.actuator.trafficlight;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/trafficlight")
public class TrafficLightResource {

    // Variable statique pour simuler l'état actuel de l'intersection en mémoire
    private static String etatActuel = "VERT";

    // Méthode pour consulter l'état actuel du feu (GET)
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public String getStatus() {
        return "{\"intersection\":\"Avenue Hassan II - Rabat\", \"etat_feu\":\"" + etatActuel + "\"}";
    }

    // Méthode pour forcer le changement d'état du feu (POST)
    @POST
    @Path("/commande")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    public Response setStatus(String nouvelEtat) {
        nouvelEtat = nouvelEtat.toUpperCase();

        // On met à jour l'état du feu
        etatActuel = nouvelEtat;

        // Affichage console pour voir l'actionneur réagir en temps réel
        System.out.println("🚨 [ACTIONNEUR] Ordre d'urgence reçu ! L'intersection passe au : " + etatActuel);

        return Response.ok("{\"status\":\"success\", \"nouveau_feu\":\"" + etatActuel + "\"}").build();
    }
}