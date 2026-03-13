package ma.um5.smartcity.models;

import java.io.Serializable;
import java.util.Date;

public class Alerte implements Serializable {
    private static final long serialVersionUID = 1L;

    private String typeAlerte; // ex: "Congestion", "Pollution élevée" [cite: 67]
    private String recommandation; // ex: "Allonger feu vert", "Réduire trafic" [cite: 67]
    private String zone;
    private Date dateCreation;

    public Alerte() {}

    public Alerte(String typeAlerte, String recommandation, String zone) {
        this.typeAlerte = typeAlerte;
        this.recommandation = recommandation;
        this.zone = zone;
        this.dateCreation = new Date();
    }

    // Génère les Getters et Setters ici aussi !
    public String getTypeAlerte() { return typeAlerte; }
    public void setTypeAlerte(String typeAlerte) { this.typeAlerte = typeAlerte; }
    public String getRecommandation() { return recommandation; }
    public void setRecommandation(String recommandation) { this.recommandation = recommandation; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
}