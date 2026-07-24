package client;

import serobjs.RobotStatusDTO;

/**
 * App-side command boundary that routes user commands to distributed caller
 * and local pattern controller.
 */
public class CommandInput {

    private static final double[] DEFAULT_REGION = new double[]{1.0, 1.0, 3.0, 1.0, 3.0, 3.0, 1.0, 3.0};

    private final Caller caller;
    private final AppController appController;

    public CommandInput(Caller caller, AppController appController) {
        this.caller = caller;
        this.appController = appController;
    }

    public boolean handle(String rawInput) {
        String input = rawInput == null ? "" : rawInput.trim();
        if (input.isEmpty()) {
            return true;
        }

        if ("quit".equalsIgnoreCase(input)) {
            return false;
        }

        if ("help".equalsIgnoreCase(input)) {
            printHelp();
            return true;
        }

        if ("status".equalsIgnoreCase(input)) {
            RobotStatusDTO status = caller.getStatus();
            System.out.println("[Caller] Pull status: " + status);
            appController.onStatusSnapshot(status);
            return true;
        }

        if (input.toLowerCase().startsWith("room")) {
            String[] parts = input.split("\\s+", 2);
            String roomId = parts.length > 1 ? parts[1] : "r1";
            appController.onRoomModeSelected(roomId);
            return true;
        }

        if ("region".equalsIgnoreCase(input)) {
            appController.onRegionDefined(DEFAULT_REGION);
            return true;
        }

        if ("clear".equalsIgnoreCase(input)) {
            appController.clearMapDecorators();
            return true;
        }

        switch (input.toLowerCase()) {
            case "start" -> {
                caller.executeCommand("start_auto");
                return true;
            }
            case "pause" -> {
                caller.executeCommand("pause");
                return true;
            }
            case "resume" -> {
                caller.executeCommand("resume");
                return true;
            }
            case "home" -> {
                caller.executeCommand("return_home");
                return true;
            }
            default -> {
                System.out.println("[Caller] Unknown command: " + input);
                printHelp();
                return true;
            }
        }
    }

    public static void printHelp() {
        System.out.println("[Caller] Commands:");
        System.out.println("  start | pause | resume | home | status | quit");
        System.out.println("  room <id>   (apply RoomSelectionDecorator locally)");
        System.out.println("  region      (apply RegionDecorator locally)");
        System.out.println("  clear       (remove local decorators)");
        System.out.println("  help");
    }
}
