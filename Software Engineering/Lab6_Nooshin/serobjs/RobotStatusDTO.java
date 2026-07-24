package serobjs;

import java.io.Serializable;

/**
 * Serializable transport object for robot status snapshots.
 */
public class RobotStatusDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum RobotMode {
        DOCKED,
        AUTO_MODE,
        PAUSED,
        RETURNING,
        ERROR
    }

    public final RobotMode mode;
    public final int batteryLevel;
    public final double positionX;
    public final double positionY;
    public final String activeError;
    public final String lastVoiceCommand;
    public final String lastVoiceTimestamp;
    public final String notificationMessage;

    public RobotStatusDTO(RobotMode mode,
            int batteryLevel,
            double positionX,
            double positionY,
            String activeError,
            String lastVoiceCommand,
            String lastVoiceTimestamp,
            String notificationMessage) {
        this.mode = mode;
        this.batteryLevel = batteryLevel;
        this.positionX = positionX;
        this.positionY = positionY;
        this.activeError = activeError;
        this.lastVoiceCommand = lastVoiceCommand;
        this.lastVoiceTimestamp = lastVoiceTimestamp;
        this.notificationMessage = notificationMessage;
    }

    @Override
    public String toString() {
        return "RobotStatusDTO[mode=" + mode
                + ", battery=" + batteryLevel + "%"
                + ", pos=(" + positionX + "," + positionY + ")"
                + ", error=" + activeError
                + ", voice=" + lastVoiceCommand + "@" + lastVoiceTimestamp
                + ", note=" + notificationMessage + "]";
    }
}
