package common;

import java.io.Serializable;

/**
 * RobotStatusDTO — Data Transfer Object
 *
 * Lab 5 — C-S Contract: Data class for transport.
 *
 * Carries a snapshot of robot state across the RMI boundary as a method
 * argument or return value. Implements Serializable (NOT Remote) because
 * its purpose is to be copied/marshalled to the caller, not to be called
 * back into — see SE_08 lecture: "remote objects have visible remote
 * interfaces; DTOs travel by value via serialization."
 *
 * Equivalent role to Student.java in the Laborkurs example: Student is
 * Serializable and is passed as an argument to a Remote method
 * (trageStudentEin(Student s)). Here RobotStatusDTO plays that same role
 * for the robot's state.
 *
 * Referential integrity (SE_08 slide ~48-50): if this DTO ever contained
 * a reference to another serialized object (e.g. a list of RoomSegmentDTO),
 * Java's serializer preserves the object graph correctly across the wire.
 *
 * @author Nooshin Pourkamali, Danny Gouda
 */
public class RobotStatusDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Current operating mode — AUTO_MODE, PAUSED, RETURNING, DOCKED, ERROR. */
    public final String mode;

    /** Battery level as percentage 0-100. */
    public final int batteryLevel;

    /** Robot's current X coordinate on the SLAM map. */
    public final double positionX;

    /** Robot's current Y coordinate on the SLAM map. */
    public final double positionY;

    /** Current active error message, null if none. */
    public final String activeError;

    /** Last voice command executed on-board (unique feature, no cloud). */
    public final String lastVoiceCommand;

    /** Timestamp of the last voice command. */
    public final String lastVoiceTimestamp;

    public RobotStatusDTO(String mode, int batteryLevel,
                          double positionX, double positionY,
                          String activeError,
                          String lastVoiceCommand, String lastVoiceTimestamp) {
        this.mode = mode;
        this.batteryLevel = batteryLevel;
        this.positionX = positionX;
        this.positionY = positionY;
        this.activeError = activeError;
        this.lastVoiceCommand = lastVoiceCommand;
        this.lastVoiceTimestamp = lastVoiceTimestamp;
    }

    @Override
    public String toString() {
        return "RobotStatusDTO[mode=" + mode
            + ", battery=" + batteryLevel + "%"
            + ", pos=(" + positionX + "," + positionY + ")"
            + ", error=" + activeError
            + ", lastVoice=" + lastVoiceCommand + "@" + lastVoiceTimestamp + "]";
    }
}
