package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RemoteServer;
import java.rmi.RemoteException;

/**
 * RobotServer — starts the RMI registry and exports/binds the
 * RobotStatusServer remote object under the logical name "RobotStatus".
 *
 * Lab 5 — equivalent to LaborkursServer.java in the lecture example:
 *   Registry registry = LocateRegistry.getRegistry();
 *   Laborkurs kurs = new Laborkurs(5);
 *   registry.rebind("Laborkurs", kurs);
 *
 * Robot Firmware = SERVER because:
 *  - it hosts the persistent robot state (RobotStatus) that the lab
 *    sheet says exists "even without an app running and even without WIFI"
 *  - it is the single source of truth other parties (the App) connect to
 *  - the lab sheet states status updates are "sent to the app via the
 *    cloud", i.e. server -> client direction of data flow
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RobotServer {

    public static void startRegistry() throws RemoteException {
        LocateRegistry.createRegistry(Registry.REGISTRY_PORT);
        RemoteServer.setLog(System.err);
    }

    public static void main(String[] args) {
        try {
            startRegistry();
            Registry registry = LocateRegistry.getRegistry();
            RobotStatusServer robot = new RobotStatusServer();
            registry.rebind("RobotStatus", robot);
            System.out.println("[RobotServer] RobotStatus bound to RMI registry on port "
                + Registry.REGISTRY_PORT + ".");
            System.out.println("[RobotServer] Waiting for App client connections...");

            // Simulate an autonomous on-board voice command a few seconds
            // after startup, demonstrating the unique feature (no cloud):
            new Thread(() -> {
                try {
                    Thread.sleep(8000);
                    robot.onVoiceCommandExecuted("start cleaning");
                } catch (InterruptedException ignored) { }
            }).start();

        } catch (Exception e) {
            System.err.println("[RobotServer] Server exception: " + e);
            e.printStackTrace();
        }
    }
}
