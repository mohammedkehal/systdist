package ma.um5.smartcity.sensor.flux;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import ma.um5.smartcity.models.Vehicule;

import java.util.List;

@WebService
public interface FluxWebService {

    @WebMethod
    List<Vehicule> getFluxVehicules(@WebParam(name = "zone") String zone);
}