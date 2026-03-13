package ma.um5.smartcity.actuator.trafficlight;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

@WebService
@SOAPBinding(style = SOAPBinding.Style.RPC) // <-- C'est cette ligne qui fait le JAX-RPC !
public interface TrafficLightRPC {

    @WebMethod
    String getStatus();

    @WebMethod
    String setStatus(String nouvelEtat);
}