package ma.um5.smartcity.actuator.trafficlight;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC)
public interface TrafficLightRPC {

    @WebMethod
    String getStatus(@WebParam(name = "zone") String zone);

    @WebMethod
    String setStatus(
        @WebParam(name = "zone") String zone,
        @WebParam(name = "nouvelEtat") String nouvelEtat
    );
}
