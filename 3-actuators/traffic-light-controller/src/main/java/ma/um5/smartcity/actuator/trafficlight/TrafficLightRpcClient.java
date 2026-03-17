package ma.um5.smartcity.actuator.trafficlight;

import jakarta.xml.ws.Service;

import javax.xml.namespace.QName;
import java.net.URL;

public class TrafficLightRpcClient {
    private static final String RPC_URL = "http://localhost:8083/trafficlight?wsdl";

    public TrafficLightRPC connect() throws Exception {
        URL url = new URL(RPC_URL);
        QName qname = new QName("http://trafficlight.actuator.smartcity.um5.ma/", "TrafficLightRPCImplService");
        Service service = Service.create(url, qname);
        return service.getPort(TrafficLightRPC.class);
    }

    public String setStatus(String zone, String status) throws Exception {
        return connect().setStatus(zone, status);
    }

    public String getStatus(String zone) throws Exception {
        return connect().getStatus(zone);
    }
}
