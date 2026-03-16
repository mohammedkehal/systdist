package ma.um5.smartcity.sensor.camera;

import ma.um5.smartcity.models.Alerte;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CameraService extends Remote {
    // Méthode que le service central appellera à distance pour obtenir une analyse d'image
    Alerte analyserImage(String zone) throws RemoteException;
}
