// File: Bot/RobotFirmware.java
// Horizontal Prototype — Robot Firmware (Team B)
// Covers: UC-01 StartAutoMode, UC-02 GenerateAndUpdateMap,
//         UC-03 PauseOperation, UC-04 ResumeOperation,
//         UC-05 ReturnToHome, UC-06 LogJobHistory,
//         UC-07 TransmitStatusToApp, UC-08 ExecuteVoiceCommand,
//         UC-09 DetectAndAvoidObstacle, UC-10 AdaptToSurface

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Robot {

    // ── State Machine ──────────────────────────────────────────────────────
    enum State { DOCKED, IDLE, AUTO_MODE, PAUSED, RETURNING, ERROR }

    // ── Simulated sensors ──────────────────────────────────────────────────
    static boolean wifiAvailable    = true;
    static boolean lidarOperational = true;
    static int     batteryLevel     = 85;
    static final int MIN_BATTERY    = 10;

    // ── System state ───────────────────────────────────────────────────────
    static State  currentState = State.DOCKED;
    static List<String> slamMap    = new ArrayList<>();
    static List<String> jobHistory = new ArrayList<>();
    static double areaCovered  = 0.0;
    static int    retryCount   = 0;
    static final int MAX_DOCK_RETRIES = 3;

    // ── UC-08: Recognised voice commands (processed on-board, no cloud) ───
    // In a real system this would be a lightweight speech recognition library
    // (e.g. Vosk, PocketSphinx) running on the robot's CPU.
    static final Map<String, String> VOICE_COMMANDS = Map.of(
        "start",  "auto",
        "clean",  "auto",
        "pause",  "pause",
        "stop",   "pause",
        "resume", "resume",
        "home",   "home",
        "dock",   "home"
    );

    // ── UC-11: Last voice command to include in status updates ─────────────
    static String lastVoiceCommand   = "none";
    static String lastVoiceTimestamp = "—";

    static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ──────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== Robot Firmware Prototype v0.1 ===");
        System.out.println("Commands: auto | pause | resume | home | status | quit");
        System.out.println("UC-08 voice (on-board, no WIFI): voice <words>");
        System.out.println("Sim toggles: wifi-off | wifi-on | lidar-fail | battery-low | obstacle | surface <type>");
        System.out.println();

        Thread bg = new Thread(Robot::backgroundLoop);
        bg.setDaemon(true);
        bg.start();

        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim().toLowerCase();
            if (line.equals("quit")) break;
            handleCommand(line);
        }
        System.out.println("[Firmware] Shutting down.");
    }

    // ── Command dispatcher ─────────────────────────────────────────────────
    static void handleCommand(String input) {
        String[] parts = input.split("\\s+", 2);
        String cmd = parts[0];
        switch (cmd) {
            case "auto"        -> startAutoMode("physical_button");
            case "pause"       -> pauseOperation("physical_button");
            case "resume"      -> resumeOperation("physical_button");
            case "home"        -> returnToHome("physical_button");
            case "voice"       -> processVoiceCommand(parts.length > 1 ? parts[1] : "");
            case "obstacle"    -> detectObstacle();
            case "surface"     -> adaptToSurface(parts.length > 1 ? parts[1] : "unknown");
            case "status"      -> printStatus();
            case "wifi-off"    -> { wifiAvailable = false;    log("WIFI disabled."); }
            case "wifi-on"     -> { wifiAvailable = true;     log("WIFI enabled."); }
            case "lidar-fail"  -> { lidarOperational = false; log("LIDAR failure injected."); }
            case "battery-low" -> { batteryLevel = 5;         log("Battery set to 5%."); }
            default            -> log("Unknown command: " + input);
        }
    }

    // ── UC-08: Voice command — processed entirely on-board ────────────────
    // No WIFI, no cloud, no app required. Works standalone.
    // The on-board speech recognition module (simulated here) interprets the audio.
    static void processVoiceCommand(String speech) {
        log("[UC-08] On-board microphone captured speech: \"" + speech + "\"");
        log("[UC-08] Processing locally with embedded speech recognition (no WIFI, no cloud)...");
        for (Map.Entry<String, String> entry : VOICE_COMMANDS.entrySet()) {
            if (speech.contains(entry.getKey())) {
                String recognisedCmd = entry.getValue();
                log("[UC-08] Recognised: \"" + recognisedCmd + "\" — executing immediately.");
                // Record for FR-11: include in next status update to app
                lastVoiceCommand   = speech + " → " + recognisedCmd;
                lastVoiceTimestamp = LocalDateTime.now().format(FMT);
                // Execute as if physical button pressed
                switch (recognisedCmd) {
                    case "auto"   -> startAutoMode("voice");
                    case "pause"  -> pauseOperation("voice");
                    case "resume" -> resumeOperation("voice");
                    case "home"   -> returnToHome("voice");
                }
                return;
            }
        }
        log("[UC-08] Speech not recognised by embedded module. Word error — ignoring.");
    }

    // ── UC-01: Start auto mode ─────────────────────────────────────────────
    static void startAutoMode(String source) {
        log("[UC-01] StartAutoMode — triggered by: " + source);
        if (currentState == State.AUTO_MODE) { log("[UC-01] Already in AUTO_MODE."); return; }
        if (batteryLevel <= MIN_BATTERY) {
            log("[UC-01] BLOCKED — Battery too low (" + batteryLevel + "%).");
            transmitStatus("LOW_BATTERY_BLOCK"); return;
        }
        if (!lidarOperational) {
            log("[UC-01] BLOCKED — LIDAR failure. Transitioning to ERROR (NFR-04).");
            transitionTo(State.ERROR);
            transmitStatus("ERROR_LIDAR_FAILURE"); return;
        }
        transitionTo(State.AUTO_MODE);
        if (slamMap.isEmpty()) slamMap.add("dock_location:(0,0)");
        log("[UC-01] Drive and cleaning actuators ON. SLAM mapping started (UC-02).");
        areaCovered = 0.0;
        transmitStatus("AUTO_MODE_STARTED");
    }

    // ── UC-03: Pause ───────────────────────────────────────────────────────
    static void pauseOperation(String source) {
        log("[UC-03] PauseOperation — triggered by: " + source);
        if (currentState != State.AUTO_MODE) { log("[UC-03] Cannot pause — not in AUTO_MODE."); return; }
        transitionTo(State.PAUSED);
        log("[UC-03] Robot halted. Map and position retained.");
        transmitStatus("PAUSED");
    }

    // ── UC-04: Resume ──────────────────────────────────────────────────────
    static void resumeOperation(String source) {
        log("[UC-04] ResumeOperation — triggered by: " + source);
        if (currentState != State.PAUSED) { log("[UC-04] Cannot resume — not PAUSED."); return; }
        transitionTo(State.AUTO_MODE);
        log("[UC-04] Resuming from last known position.");
        transmitStatus("RESUMED");
    }

    // ── UC-05: Return to home ──────────────────────────────────────────────
    static void returnToHome(String source) {
        log("[UC-05] ReturnToHome — triggered by: " + source);
        if (currentState == State.DOCKED) { log("[UC-05] Already docked."); return; }
        transitionTo(State.RETURNING);
        transmitStatus("RETURNING_HOME");
        log("[UC-05] Retrieving dock location from SLAM map...");
        boolean dockKnown = slamMap.stream().anyMatch(e -> e.contains("dock_location"));
        if (!dockKnown) {
            log("[UC-05] Dock not in map — running search routine...");
            if (Math.random() > 0.2) {
                slamMap.add("dock_location:(0,0)");
                log("[UC-05] Dock found during search.");
            } else {
                log("[UC-05] Dock search failed. ERROR state.");
                transitionTo(State.ERROR);
                transmitStatus("ERROR_DOCK_NOT_FOUND"); return;
            }
        }
        if (Math.random() < 0.2) {
            log("[UC-09] Obstacle on return path — rerouting.");
            slamMap.add("obstacle:(3,4)");
        }
        retryCount = 0;
        if (!attemptDocking()) {
            log("[UC-05] Docking failed after " + MAX_DOCK_RETRIES + " retries. ERROR state.");
            transitionTo(State.ERROR);
            transmitStatus("ERROR_DOCKING_FAILED"); return;
        }
        transitionTo(State.DOCKED);
        logJobHistory();
        transmitStatus("DOCKED");
    }

    static boolean attemptDocking() {
        while (retryCount < MAX_DOCK_RETRIES) {
            retryCount++;
            log("[UC-05] Docking attempt " + retryCount + "...");
            if (Math.random() > 0.15) { log("[UC-05] Docking successful."); return true; }
            log("[UC-05] Alignment failed — retrying.");
        }
        return false;
    }

    // ── UC-06: Log job history ─────────────────────────────────────────────
    static void logJobHistory() {
        String entry = LocalDateTime.now().format(FMT)
            + " | Area: " + String.format("%.1f", areaCovered) + " m²"
            + " | Battery: " + batteryLevel + "%"
            + " | Map cells: " + slamMap.size()
            + " | Last voice: " + lastVoiceCommand;
        jobHistory.add(entry);
        log("[UC-06] Job history entry added: " + entry);
        if (jobHistory.size() > 100) jobHistory.remove(0); // NFR-05
    }

    // ── UC-07: Transmit status to cloud ────────────────────────────────────
    // FR-11: Always includes lastVoiceCommand field so app can display it.
    static void transmitStatus(String tag) {
        if (wifiAvailable) {
            log("[UC-07] → Cloud: status=" + tag
                + " | state=" + currentState
                + " | battery=" + batteryLevel + "%"
                + " | area=" + String.format("%.1f", areaCovered) + "m²"
                + " | lastVoiceCmd=" + lastVoiceCommand
                + " | lastVoiceTime=" + lastVoiceTimestamp);
        } else {
            log("[UC-07] WIFI unavailable — status not transmitted (NFR-01: offline mode OK).");
        }
    }

    // ── UC-09: Detect and avoid obstacle ──────────────────────────────────
    static void detectObstacle() {
        log("[UC-09] Obstacle / step detected by sensors.");
        if (currentState == State.AUTO_MODE || currentState == State.RETURNING) {
            log("[UC-09] Halting forward movement.");
            slamMap.add("obstacle:(" + slamMap.size() + ",2)");
            log("[UC-09] Rerouting around obstacle. Map updated.");
        } else {
            log("[UC-09] Not moving — obstacle noted in map.");
        }
    }

    // ── UC-10: Adapt to surface ────────────────────────────────────────────
    static void adaptToSurface(String surfaceType) {
        log("[UC-10] Surface detected: " + surfaceType);
        switch (surfaceType.toLowerCase()) {
            case "carpet"    -> log("[UC-10] Increasing suction power for carpet.");
            case "hardfloor" -> log("[UC-10] Reducing suction; activating mop mode.");
            default          -> log("[UC-10] Standard cleaning mode.");
        }
    }

    // ── Background simulation loop ─────────────────────────────────────────
    static void backgroundLoop() {
        while (true) {
            try { Thread.sleep(5000); } catch (InterruptedException e) { break; }
            if (currentState == State.AUTO_MODE) {
                batteryLevel = Math.max(0, batteryLevel - 1);
                areaCovered += 1.5;
                slamMap.add("cell:(" + slamMap.size() + ",0)");
                if (Math.random() < 0.3)
                    adaptToSurface(Math.random() < 0.5 ? "carpet" : "hardfloor");
                transmitStatus("AUTO_MODE_UPDATE"); // FR-04: ≤5s interval
                if (batteryLevel <= MIN_BATTERY) {
                    log("[Firmware] Battery critical — auto-returning home!");
                    returnToHome("battery_critical");
                }
            }
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    static void transitionTo(State next) {
        log("[State] " + currentState + " → " + next);
        currentState = next;
    }

    static void printStatus() {
        System.out.println("─── Firmware Status ──────────────────────────────────");
        System.out.println("  State:          " + currentState);
        System.out.println("  Battery:        " + batteryLevel + "%");
        System.out.println("  WIFI:           " + (wifiAvailable ? "ON" : "OFF"));
        System.out.println("  LIDAR:          " + (lidarOperational ? "OK" : "FAILED"));
        System.out.println("  Area covered:   " + String.format("%.1f", areaCovered) + " m²");
        System.out.println("  SLAM map cells: " + slamMap.size());
        System.out.println("  Job history:    " + jobHistory.size() + " entries (max 100)");
        System.out.println("  Last voice cmd: " + lastVoiceCommand + " @ " + lastVoiceTimestamp);
        System.out.println("───────────────────────────────────────────────────────");
    }

    static void log(String msg) {
        System.out.println("[" + LocalDateTime.now().format(FMT) + "] " + msg);
    }
}