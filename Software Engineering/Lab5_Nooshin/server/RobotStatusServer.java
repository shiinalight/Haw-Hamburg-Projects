package server;

import common.IRobotStatusObservable;
import common.IRobotStatusObserver;
import common.RobotStatusDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * RobotStatusServer — Remote Object hosted on the SERVER (Robot Firmware) side.
 *
 * Lab 5 — this is the distributed version of Lab 4's RobotStatus.
 * It is now a true remote object: extends UnicastRemoteObject and
 * implements the Remote interface IRobotStatusObservable
 * (SE_08 lecture: "Most often this class also extends
 * java.rmi.server.UnicastRemoteObject... your remote object classes
 * just have to extend it").
 *
 * Design pattern preserved (Lab 4 requirement point 2): this class still
 * plays the Observer-pattern Subject role exactly as RobotStatus did in
 * Lab 4 — it just notifies *remote* observers (IRobotStatusObserver
 * proxies looked up via the RMI registry) instead of local ones.
 *
 * Equivalent to server/Observable.java in the lecture's
 * RMI_ObserverPattern-packages example.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RobotStatusServer extends UnicastRemoteObject
        implements IRobotStatusObservable {

    /** Registered remote observers — App-side callback proxies. */
    private List<IRobotStatusObserver> observers = new ArrayList<>();

    private String mode = "DOCKED";
    private int batteryLevel = 100;
    private double positionX = 0.0;
    private double positionY = 0.0;
    private String activeError = null;
    private String lastVoiceCommand = "none";
    private String lastVoiceTimestamp = "-";

    /**
     * Constructor exports the object to the RMI system
     * (UnicastRemoteObject's constructor does this), so it must
     * declare RemoteException (SE_08 lecture).
     */
    public RobotStatusServer() throws RemoteException {
        super();
    }

    // ── IRobotStatusObservable (Remote interface) ──────────────────────────

    @Override
    public void addObserver(IRobotStatusObserver observer) throws RemoteException {
        observers.add(observer);
        System.out.println("[RobotStatusServer] Remote observer registered: " + observer);
    }

    @Override
    public void removeObserver(IRobotStatusObserver observer) throws RemoteException {
        observers.remove(observer);
        System.out.println("[RobotStatusServer] Remote observer removed: " + observer);
    }

    @Override
    public RobotStatusDTO getStatus() throws RemoteException {
        return toDTO();
    }

    @Override
    public void executeCommand(String commandType) throws RemoteException {
        System.out.println("[RobotStatusServer] Received remote command: " + commandType);

        switch (commandType) {
            case "start_auto" -> {
                if (batteryLevel <= 10) {
                    activeError = "Battery too low to start";
                } else {
                    mode = "AUTO_MODE";
                    activeError = null;
                }
            }
            case "pause"  -> mode = "PAUSED";
            case "resume" -> mode = "AUTO_MODE";
            case "return_home" -> mode = "RETURNING";
            default -> System.out.println("[RobotStatusServer] Unknown command: " + commandType);
        }

        // Simulate sensor update accompanying the command
        if ("AUTO_MODE".equals(mode)) {
            positionX += 0.5;
            positionY += 0.3;
            batteryLevel = Math.max(0, batteryLevel - 1);
        }
        if ("RETURNING".equals(mode)) {
            mode = "DOCKED"; // simplified: arrives immediately for demo purposes
        }

        // State changed on the SERVER -> push update to all remote observers
        // -> this is what triggers the state change on the CLIENT side too,
        // fulfilling Lab 5 complexity requirement #3.
        notifyObservers();
    }

    // ── Unique feature: embedded voice command arrives via firmware ────────

    /**
     * Called locally on the robot when its on-board microphone + firmware
     * speech recognition (no cloud, no app) executes a voice command.
     * Mirrors UC-13 from Lab 2/3/4: voice is processed entirely on-board;
     * here we just record the result and push it out via RMI so the App
     * can display it — the App never participates in voice recognition.
     */
    public void onVoiceCommandExecuted(String command) {
        this.lastVoiceCommand = command;
        this.lastVoiceTimestamp = java.time.LocalTime.now()
            .truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString();
        System.out.println("[RobotStatusServer] On-board voice command executed: " + command);
        try {
            notifyObservers();
        } catch (RemoteException e) {
            System.err.println("[RobotStatusServer] Notify failed: " + e.getMessage());
        }
    }

    // ── Observer-pattern notification (kept from Lab 4 design) ─────────────

    private void notifyObservers() throws RemoteException {
        RobotStatusDTO snapshot = toDTO();
        System.out.println("[RobotStatusServer] Notifying " + observers.size()
            + " remote observer(s) with " + snapshot);
        // Iterate over a copy: a remote call might trigger removeObserver
        for (IRobotStatusObserver obs : new ArrayList<>(observers)) {
            try {
                obs.update(snapshot); // <-- RMI callback to the App (client)
            } catch (RemoteException e) {
                System.err.println("[RobotStatusServer] Observer unreachable, removing: " + e.getMessage());
                observers.remove(obs);
            }
        }
    }

    private RobotStatusDTO toDTO() {
        return new RobotStatusDTO(mode, batteryLevel, positionX, positionY,
            activeError, lastVoiceCommand, lastVoiceTimestamp);
    }
}
