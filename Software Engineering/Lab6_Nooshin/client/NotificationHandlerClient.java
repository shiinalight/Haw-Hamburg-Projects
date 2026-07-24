package client;

import common.IRobotStatusObserver;
import serobjs.RobotStatusDTO;
import serobjs.RobotStatusDTO.RobotMode;

/**
 * App-side notification observer for UC-14 style alerts.
 */
public class NotificationHandlerClient implements IRobotStatusObserver {

    @Override
    public void update(RobotStatusDTO status) {
        if (status.notificationMessage != null && !status.notificationMessage.isBlank()) {
            showNotification("INFO", status.notificationMessage);
        }

        if (status.mode == RobotMode.DOCKED) {
            showNotification("JOB_COMPLETE", "Cleaning complete - robot docked.");
        }

        if (status.activeError != null) {
            showNotification("ERROR", status.activeError);
        }
    }

    private void showNotification(String type, String message) {
        System.out.println("[NotificationHandlerClient] " + type + ": " + message);
    }
}
