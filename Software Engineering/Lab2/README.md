# 🤖 Robot Firmware Prototype

**Horizontal Prototypes | Lab 2**

This folder has both sides of the quartet's horizontal prototype:

| File | Side | What it simulates |
|---|---|---|
| [`Firmware/Robot.java`](Firmware/Robot.java) | Robot (Team B use cases) | The on-board firmware described below |
| [`RobotApp.java`](RobotApp.java) | App (Team A, our team) | The app-side prototype for all Team A use cases |

A simulated robot vacuum firmware covering the full use-case suite (UC-01 through UC-10). Runs as a standalone Java CLI — no hardware required.

---

## Overview

This prototype simulates the on-board firmware of an autonomous cleaning robot. It implements a state machine with five operating states, SLAM-based mapping, voice command recognition (fully offline), obstacle avoidance, surface adaptation, cloud status transmission, and job history logging.

---

## State Machine

```
                    ┌─────────────┐
                    │   DOCKED    │◄──────────────────────┐
                    └──────┬──────┘                       │
                           │ auto / voice "clean"         │ dock success
                           ▼                              │
                    ┌─────────────┐   home / battery low  │
         ┌──────────│  AUTO_MODE  │──────────────────►┌───┴──────┐
         │  resume  └──────┬──────┘                   │RETURNING │
         │                 │ pause / stop              └───┬──────┘
         ▼                 ▼                              │ dock failed
    ┌─────────┐      ┌─────────┐      LIDAR fail         ▼
    │ PAUSED  │      │  ERROR  │◄────────────────────────────────
    └─────────┘      └─────────┘
```

| State | Description |
|---|---|
| `DOCKED` | Robot is at home base, idle / charging |
| `AUTO_MODE` | Actively cleaning and building SLAM map |
| `PAUSED` | Halted mid-job; position and map retained |
| `RETURNING` | Navigating back to dock via SLAM map |
| `ERROR` | Unrecoverable fault (LIDAR failure, docking failed) |

---

## Use Cases Implemented

| ID | Name | Description |
|---|---|---|
| UC-01 | StartAutoMode | Starts drive + cleaning actuators; validates battery and LIDAR first |
| UC-02 | GenerateAndUpdateMap | SLAM map built and updated continuously during AUTO_MODE |
| UC-03 | PauseOperation | Halts robot; retains map and position |
| UC-04 | ResumeOperation | Resumes from last known position |
| UC-05 | ReturnToHome | Locates dock via SLAM, retries docking up to 3 times |
| UC-06 | LogJobHistory | Writes a job entry (area, battery, map cells) on each dock |
| UC-07 | TransmitStatusToApp | Sends state + telemetry to cloud every ≤5 seconds over WiFi |
| UC-08 | ExecuteVoiceCommand | On-board speech recognition — no WiFi or cloud needed |
| UC-09 | DetectAndAvoidObstacle | Reroutes and logs obstacle position to SLAM map |
| UC-10 | AdaptToSurface | Adjusts suction/mop mode for carpet vs. hard floor |

---

## Running the Prototype

**Requirements:** Java 11+

```bash
# Compile
javac -d out Firmware/Robot.java

# Run
java -cp out Robot
```

---

## Commands

### Robot controls

| Command | Action |
|---|---|
| `auto` | Start autonomous cleaning mode |
| `pause` | Pause current cleaning job |
| `resume` | Resume from paused state |
| `home` | Return to dock |
| `status` | Print current firmware status |
| `quit` | Shut down the firmware |

### Voice simulation

```bash
voice start cleaning   # recognised as → auto
voice pause            # recognised as → pause
voice go home          # recognised as → home
voice resume           # recognised as → resume
```

Voice commands are processed entirely on-board — no WiFi or cloud connection required (UC-08).

### Simulation toggles

| Command | Effect |
|---|---|
| `wifi-off` | Disables WiFi (status transmit suppressed) |
| `wifi-on` | Re-enables WiFi |
| `lidar-fail` | Injects a LIDAR fault → triggers ERROR state |
| `battery-low` | Sets battery to 5% → blocks auto start |
| `obstacle` | Simulates obstacle detection mid-clean |
| `surface carpet` | Switches to high-suction carpet mode |
| `surface hardfloor` | Switches to mop mode |

---

## Example Session

```
>>> auto
[UC-01] StartAutoMode — triggered by: physical_button
[State] DOCKED → AUTO_MODE
[UC-01] Drive and cleaning actuators ON. SLAM mapping started.
[UC-07] → Cloud: status=AUTO_MODE_STARTED | battery=85% | area=0.0m²

>>> obstacle
[UC-09] Obstacle detected by sensors.
[UC-09] Rerouting around obstacle. Map updated.

>>> voice go home
[UC-08] On-board microphone captured speech: "go home"
[UC-08] Recognised: "home" — executing immediately.
[UC-05] ReturnToHome — triggered by: voice
[State] AUTO_MODE → RETURNING
[UC-05] Docking attempt 1... Docking successful.
[State] RETURNING → DOCKED
[UC-06] Job history entry added.
```

---

## Non-Functional Requirements

| NFR | Requirement | Implementation |
|---|---|---|
| NFR-01 | Offline mode | Robot operates fully without WiFi; status queued silently |
| NFR-04 | Fault safety | LIDAR failure immediately halts operation and enters ERROR |
| NFR-05 | Storage limit | Job history capped at 100 entries (oldest removed) |
| FR-04 | Status interval | Cloud status transmitted every ≤5 seconds during AUTO_MODE |

---

## Project Structure

```
Firmware/
├── Robot.java           # Full firmware simulation (single-file prototype)
RobotApp.java            # App-side prototype (Team A)
Prototype/               # React UI prototype
diagrams/
├── UC_Diagram.png       # Use case diagram
├── UC03_Activity.png    # Activity diagram — Pause
├── UC04_Activity.png    # Activity diagram — Resume
Lab2report.md            # Lab report
README.md                # This file
```

---

*Robot Firmware Prototype v0.1 — Team B*
