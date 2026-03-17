package ma.um5.smartcity.sensor.camera;

import ma.um5.smartcity.models.Alerte;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CameraService extends Remote {
    Alerte analyserImage(String zone) throws RemoteException;
}
