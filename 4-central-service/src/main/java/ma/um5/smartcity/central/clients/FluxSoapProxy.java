package ma.um5.smartcity.central.clients;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import ma.um5.smartcity.models.Vehicule;
import java.util.List;

// L'espace de noms doit correspondre exactement au package inversé de ton serveur SOAP
@WebService(targetNamespace = "http://flux.sensor.smartcity.um5.ma/", name = "FluxWebService")
public interface FluxSoapProxy {

    @WebMethod
    List<Vehicule> getFluxVehicules(@WebParam(name = "zone") String zone);
}
