package ma.um5.smartcity.models;

import java.io.Serializable;
import java.util.Date;

public class PollutionData implements Serializable {
    private static final long serialVersionUID = 1L;

    private String capteurId;
    private double tauxCO2;
    private Date timestamp;

    public PollutionData() {}

    public PollutionData(String capteurId, double tauxCO2) {
        this.capteurId = capteurId;
        this.tauxCO2 = tauxCO2;
        this.timestamp = new Date();
    }

    // N'oublie pas de générer les Getters et Setters !
    public String getCapteurId() { return capteurId; }
    public void setCapteurId(String capteurId) { this.capteurId = capteurId; }
    public double getTauxCO2() { return tauxCO2; }
    public void setTauxCO2(double tauxCO2) { this.tauxCO2 = tauxCO2; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}