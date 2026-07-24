package common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * «interface» IRobotStatusObservable — Remote Interface
 *
 * Lab 5 — C-S Contract Interface #2 (implemented by the ROBOT / server side).
 *
 * Distributed version of Lab 4's IRobotStatusObservable. The Robot
 * Firmware hosts the one RobotStatus object on the server; the App
 * looks this object up via the RMI registry and registers itself
 * (or its proxy observers) as an observer.
 *
 * Equivalent to common/IObservable.java + IObservableValue.java in the
 * lecture's RMI_ObserverPattern-packages example:
 *   IObservable.addObserver/deleteObserver/countObservers
 *   IObservableValue.setValue/getValue (state mutator/accessor)
 *
 * Here getStatus()/executeCommand() play the role of the state
 * mutator/accessor, and addObserver/removeObserver manage the
 * remote-callback list exactly as in the lecture example.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public interface IRobotStatusObservable extends Remote {

    /**
     * Register a remote observer (App-side callback object).
     * Equivalent to UC-08/UC-13: app subscribes to live status + voice updates.
     */
    void addObserver(IRobotStatusObserver observer) throws RemoteException;

    /**
     * Remove a previously registered remote observer.
     */
    void removeObserver(IRobotStatusObserver observer) throws RemoteException;

    /**
     * Return the current robot status as a DTO (pull-style access,
     * complements the push-style notifyObservers() callback).
     * Used e.g. right after registration to get an initial snapshot.
     */
    RobotStatusDTO getStatus() throws RemoteException;

    /**
     * Execute a command on the robot — UC-04/05/06/07.
     * This is the second C-S contract method: App (client) calls this
     * remotely on the Robot (server); afterwards the Robot's state
     * changes and, via notifyObservers(), the App's state changes too
     * — satisfying Lab 5 complexity point 3 (bidirectional state change
     * triggered by RMI after the first call).
     *
     * @param commandType one of "start_auto","pause","resume","return_home"
     */
    void executeCommand(String commandType) throws RemoteException;
}
