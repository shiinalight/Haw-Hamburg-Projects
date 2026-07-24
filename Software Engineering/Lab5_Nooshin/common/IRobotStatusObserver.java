package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * «interface» IRobotStatusObserver — Remote Interface
 *
 * Lab 5 — C-S Contract Interface #1 (implemented by the APP / client side).
 *
 * This is the distributed version of Lab 4's IRobotStatusObserver.
 * It now extends java.rmi.Remote so the Robot (server) can call back
 * into App-side observer objects across the network — exactly the
 * callback mechanism shown in the lecture's Observer interface
 * (common/Observer.java in RMI_ObserverPattern-packages), where
 * Observer extends Remote and declares
 * update(IObservable o, Object arg) throws RemoteException.
 *
 * Every method must throw RemoteException (SE_08 lecture: "All methods
 * in a remote interface must be declared to throw RemoteException").
 *
 * Who implements it: the App side (MapScreenClient, NotificationHandlerClient).
 * Who calls it: the Robot side (RobotStatusServer), via notifyObservers().
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public interface IRobotStatusObserver extends Remote {

    /**
     * Called remotely by RobotStatusServer when its state changes.
     * This is the RMI callback — it is the App (client) that
     * implements this method, but it is *invoked from the Robot (server)*.
     *
     * @param status DTO snapshot of the robot's current state
     */
    void update(RobotStatusDTO status) throws RemoteException;
}
