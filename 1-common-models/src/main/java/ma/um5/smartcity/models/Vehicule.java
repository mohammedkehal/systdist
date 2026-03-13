package ma.um5.smartcity.models;

import java.io.Serializable;
import java.util.Date;

public class Vehicule implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String type; // ex: Voiture, Bus
    private String routeActuelle;
    private Date timestamp;


    public Vehicule() {} // Requis par JAX-WS / JSON

    public Vehicule(String id, String type, String routeActuelle) {
        this.id = id;
        this.type = type;
        this.routeActuelle = routeActuelle;
        this.timestamp = new Date();
    }

    // Astuce IntelliJ : Fais un clic droit ici > Generate > Getter and Setter (et sélectionne tout)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getRouteActuelle() { return routeActuelle; }
    public void setRouteActuelle(String routeActuelle) { this.routeActuelle = routeActuelle; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}


