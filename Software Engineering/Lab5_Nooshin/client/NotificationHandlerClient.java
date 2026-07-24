package client;

import common.IRobotStatusObservable;
import common.IRobotStatusObserver;
import common.RobotStatusDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * NotificationHandlerClient — Remote-capable Observer on the CLIENT (App) side.
 *
 * Lab 5 — distributed version of Lab 4's NotificationHandler.
 * Same callback mechanism as MapScreenClient: it extends
 * UnicastRemoteObject and implements IRobotStatusObserver so the
 * Robot (server) can invoke update() on it across the network.
 *
 * Design pattern preserved (Lab 4 requirement point 2): still the second
 * concrete Observer for the same Subject — demonstrating that an
 * Observable can have multiple independent remote Observers, exactly
 * as in the non-distributed Lab 4 version.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class NotificationHandlerClient extends UnicastRemoteObject
        implements IRobotStatusObserver {

    public NotificationHandlerClient(IRobotStatusObservable robot) throws RemoteException {
        super();
        robot.addObserver(this);
    }

    @Override
    public void update(RobotStatusDTO status) throws RemoteException {
        if ("DOCKED".equals(status.mode)) {
            showNotification("JOB_COMPLETE",
                "Cleaning complete - robot docked. Battery: " + status.batteryLevel + "%");
        } else if (status.activeError != null) {
            showNotification("ERROR", "Robot error: " + status.activeError);
        }
    }

    private void showNotification(String type, String message) {
        System.out.println("[NotificationHandlerClient] Push (" + type + "): " + message);
    }
}
