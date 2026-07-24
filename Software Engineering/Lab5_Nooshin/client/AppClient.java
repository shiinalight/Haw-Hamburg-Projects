package client;

import common.IRobotStatusObservable;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * AppClient — looks up the remote RobotStatusServer in the RMI registry and
 * drives the UC-cluster demonstrator from the App side.
 *
 * Lab 5 — equivalent to TexteingabeClient.java in the lecture example: Registry
 * registry = LocateRegistry.getRegistry("127.0.0.1"); kursReferenz =
 * (LaborkursInterface) registry.lookup("Laborkurs");
 *
 * App = CLIENT because: - it does not hold the authoritative robot state, it
 * only displays it - the lab sheet says the app "discovers" / connects to the
 * robot, not the other way round - the app issues commands (UC-04..UC-07/09/10)
 * and reacts to server-pushed status (UC-08/13/14) — the classic client role
 *
 * Note on Singleton (Lab 4 pattern kept, see lecture remark): "The proxy object
 * looked-up in the examples is automatically kind of singleton object." The
 * RobotStatusServer stub returned by registry.lookup() is effectively a single
 * shared remote reference for all clients - we do not additionally need a local
 * getInstance() here, since RMI's registry already enforces "only one
 * server-side instance, globally addressable" which was the intent of our Lab 4
 * AppController singleton in a local context.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class AppClient {

    private static final double[] DEFAULT_REGION = new double[]{1.0, 1.0, 3.0, 1.0, 3.0, 3.0, 1.0, 3.0};

    private static void printCommands() {
        System.out.println("Commands: start | pause | resume | home | status | room <id> | region | clear | help | quit");
    }

    public static void main(String[] args) {
        try {
            String host = args.length > 0 ? args[0] : "127.0.0.1";
            Registry registry = LocateRegistry.getRegistry(host);
            IRobotStatusObservable robot
                    = (IRobotStatusObservable) registry.lookup("RobotStatus");
            System.out.println("[AppClient] Connected to remote RobotStatus: " + robot);

            // Register both Lab 4 observers as remote callback objects
            MapScreenClient mapScreen = new MapScreenClient(robot);
            NotificationHandlerClient notificationHandler
                    = new NotificationHandlerClient(robot);
            PatternAppController patternController = PatternAppController.getInstance();

            System.out.println("[AppClient] Initial status: " + robot.getStatus());
            System.out.println();
            System.out.println("=== UC Cluster Demonstrator (RMI-distributed) ===");
            printCommands();

            Scanner sc = new Scanner(System.in);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim().toLowerCase();
                if (line.equals("quit")) {
                    break;
                }

                if (line.equals("help")) {
                    printCommands();
                    continue;
                }

                if (line.startsWith("room")) {
                    String[] parts = line.split("\\s+", 2);
                    String roomId = parts.length > 1 ? parts[1] : "r1";
                    patternController.onRoomModeSelected(roomId);
                    continue;
                }

                if (line.equals("region")) {
                    patternController.onRegionDefined(DEFAULT_REGION);
                    continue;
                }

                if (line.equals("clear")) {
                    patternController.clearDecorators();
                    continue;
                }

                switch (line) {
                    case "start" ->
                        robot.executeCommand("start_auto");
                    case "pause" ->
                        robot.executeCommand("pause");
                    case "resume" ->
                        robot.executeCommand("resume");
                    case "home" ->
                        robot.executeCommand("return_home");
                    case "status" -> {
                        common.RobotStatusDTO status = robot.getStatus();
                        System.out.println("[AppClient] " + status);
                        patternController.onStatusSnapshot(status);
                    }
                    default ->
                        System.out.println("[AppClient] Unknown command: " + line);
                }
            }
            System.out.println("[AppClient] Closing.");

        } catch (NotBoundException nbe) {
            System.err.println("[AppClient] RobotStatus not bound yet - start RobotServer first.");
        } catch (RemoteException re) {
            System.err.println("[AppClient] Remote exception: " + re);
        } catch (Exception e) {
            System.err.println("[AppClient] Error: " + e);
        }
    }
}
