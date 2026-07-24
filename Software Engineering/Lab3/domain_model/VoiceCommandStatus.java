/**
 * «entity» VoiceCommandStatus
 *
 * Responsibility (K — Knowing):
 *   Hold the last recognised voice command text and its timestamp, received
 *   passively in the robot's regular status update via Cloud Service.
 *   The App never triggers voice processing — it only displays what the
 *   Robot Firmware already did on-board.
 *
 * Unique Feature (Lab 2 section 2):
 *   Voice processing is entirely on-board Robot Firmware (Team B) using
 *   hardware mic and on-device speech engine (e.g. Vosk/PocketSphinx).
 *   No WIFI, no cloud, no App involvement in voice recognition.
 *   App learns about the command passively through the regular status update.
 *   Derived from: UC-13 steps 4–7.
 *
 * Related FRs:  FR-16
 * Related NFRs: NFR-03
 *
 * Associations:
 *   updated by  StatusReceiver
 *   read by     MapRenderer
 */
public class VoiceCommandStatus {

    /** Text of last recognised voice command executed on-board by Robot Firmware.
     *  FR-16; UC-13 step 6 ("start cleaning"). */
    private String lastCommand;

    /** Timestamp at which Robot Firmware recognised and executed the command.
     *  FR-16; UC-13 step 7 ("14:32"). */
    private String timestamp;

}
