package client;

import common.IRobotStatusObserver;
import serobjs.RobotStatusDTO;

/**
 * App-side map observer for incoming status snapshots.
 */
public class MapScreenClient implements IRobotStatusObserver {

    private String currentStatus = "Idle";
    private String voiceStatusText = "No voice command yet";

    @Override
    public void update(RobotStatusDTO status) {
        currentStatus = status.mode.name();
        System.out.println("[MapScreenClient] Update: mode=" + status.mode
                + " | battery=" + status.batteryLevel + "%"
                + " | position=(" + status.positionX + ", " + status.positionY + ")");

        if (status.activeError != null) {
            System.out.println("[MapScreenClient] ERROR: " + status.activeError);
        }

        if (!"none".equalsIgnoreCase(status.lastVoiceCommand)) {
            String text = "Last voice cmd: " + status.lastVoiceCommand + " @ " + status.lastVoiceTimestamp;
            if (!text.equals(voiceStatusText)) {
                voiceStatusText = text;
                System.out.println("[MapScreenClient] " + voiceStatusText);
            }
        }
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public String getVoiceStatusText() {
        return voiceStatusText;
    }
}
