package client;

import common.IRobotStatusObservable;
import common.IRobotStatusObserver;
import common.RobotStatusDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * MapScreenClient — Remote-capable Observer hosted on the CLIENT (App) side.
 *
 * Lab 5 — distributed version of Lab 4's MapScreen. To receive RMI callbacks
 * from the Robot (server), this class must itself be exported as a remote
 * object: it extends UnicastRemoteObject and implements the Remote interface
 * IRobotStatusObserver — exactly the same trick as PrintObserver in the
 * lecture's RMI_ObserverPattern-packages/client example: public class
 * PrintObserver extends UnicastRemoteObject implements Observer, Serializable
 *
 * Design pattern preserved (Lab 4 requirement point 2): this is still the
 * Observer pattern's "Observer" role — only the transport is remote now.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class MapScreenClient extends UnicastRemoteObject
        implements IRobotStatusObserver {

    /**
     * Remote reference to the robot's observable subject.
     */
    private transient IRobotStatusObservable robot;

    private String currentStatus = "Idle";
    private String voiceStatusText = "No voice command yet";

    public MapScreenClient(IRobotStatusObservable robot) throws RemoteException {
        super();
        this.robot = robot;
        robot.addObserver(this); // self-registration, as in PrintObserver constructor
    }

    /**
     * Called REMOTELY by RobotStatusServer.notifyObservers() whenever the
     * robot's state changes — this is the RMI callback (server -> client).
     * After the first command from the client triggers a server-side state
     * change, this update() call is what changes the client-side state too —
     * fulfilling Lab 5 complexity requirement #3.
     */
    @Override
    public void update(RobotStatusDTO status) throws RemoteException {
        this.currentStatus = status.mode;
        System.out.println("[MapScreenClient] RMI callback received -"
                + " mode: " + status.mode
                + " | battery: " + status.batteryLevel + "%"
                + " | position: (" + status.positionX + ", " + status.positionY + ")");

        // Keep Lab4 pattern behavior active in distributed runtime.
        PatternAppController.getInstance().onStatusSnapshot(status);

        if (status.activeError != null) {
            System.out.println("[MapScreenClient] ERROR displayed: " + status.activeError);
        }
        if (!"none".equals(status.lastVoiceCommand)
                && !status.lastVoiceCommand.equals(extractCommand(voiceStatusText))) {
            this.voiceStatusText = "Last voice cmd: " + status.lastVoiceCommand
                    + " @ " + status.lastVoiceTimestamp;
            System.out.println("[MapScreenClient] " + voiceStatusText
                    + "  (processed on-board the robot, no cloud)");
        }
    }

    private String extractCommand(String text) {
        return text.contains(":") ? text.split(":")[1].trim().split(" @ ")[0] : "";
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public String getVoiceStatusText() {
        return voiceStatusText;
    }
}
