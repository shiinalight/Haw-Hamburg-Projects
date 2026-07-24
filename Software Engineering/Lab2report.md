# SE Lab 2 – Requirements Engineering: Robot App (Team A)

> **Authors:** Nooshin Pourkamali (@Npourkama) Danny Gouda (@DannyG32)
> **Topic:** Robot App (Team A)

---

## 2. Unique Feature (Quartet-wide — final version)

**Feature: Embedded Voice Control on the Robot**

The unique feature spans all three required layers with no cloud or internet required at any step:

| Layer              | Who    | Role                                                                                                                                                                |
| ------------------ | ------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Robot Hardware** | Team B | Physical microphone sensor mounted on the robot body                                                                                                                |
| **Robot Firmware** | Team B | Lightweight on-robot speech recognition (e.g. Vosk/PocketSphinx); processes the user's voice locally and executes the command — no WIFI, no internet, no app needed |
| **Robot App**      | Team A | Receives the executed voice command as part of the robot's regular WIFI status update and displays it in the UI (e.g. "Last voice command: Start cleaning — 14:32") |

**How it works end-to-end:**

```
User speaks directly to robot
        ↓
[Robot microphone — hardware]
        ↓
[Firmware speech recognition — on-board, no internet]
        ↓
Executes command locally (start / pause / home / etc.)
        ↓
Includes last voice command in next regular WIFI status update
        ↓
App displays: "Last voice command: start cleaning @ 14:32"
```

**Why no cloud is needed:**

- The microphone and speech processing are entirely on the robot hardware
- The robot executes the command without contacting any server
- The app learns about the voice command the same way it learns about anything else — passively, through the regular robot status update over WIFI
- The voice feature works even when the app is not running at all

---

## 3. Kano Model Classification

All features identified in the market analysis (Lab 1) that apply to the **app** topic are classified below according to the Kano model.

| #   | Feature                                                               | Kano Category       | Justification                                                                                                                                                |
| --- | --------------------------------------------------------------------- | ------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| 1   | Start / stop robot from app                                           | **Must-be**         | Core reason the app exists; absence makes the app useless                                                                                                    |
| 2   | View live robot status (battery, mode)                                | **Must-be**         | Users expect to always know what the robot is doing                                                                                                          |
| 3   | Return robot to dock from app                                         | **Must-be**         | Basic control function; absence causes frustration                                                                                                           |
| 4   | Pause / resume from app                                               | **Must-be**         | Expected operational control via the app                                                                                                                     |
| 5   | SLAM map display in app                                               | **One-dimensional** | More accurate and detailed the map → more satisfied users                                                                                                    |
| 6   | Auto-generated room/area segments on map                              | **One-dimensional** | More rooms correctly identified → more satisfaction                                                                                                          |
| 7   | Job history view (area, remarks, time)                                | **One-dimensional** | More detail in history → users find increasing value                                                                                                         |
| 8   | Scheduling / future job planning                                      | **One-dimensional** | More scheduling options → more satisfied power users                                                                                                         |
| 9   | Robot discovery via local WIFI                                        | **Must-be**         | Required for first-time setup; without it the app cannot connect                                                                                             |
| 10  | Automated login / persistent auth                                     | **Must-be**         | Users expect not to re-login every session                                                                                                                   |
| 11  | Region / zone definition by user                                      | **Attractive**      | Unexpected but highly valued; lets users customise cleaning areas                                                                                            |
| 12  | **Display embedded voice command status (unique feature — app side)** | **Attractive**      | App shows last voice command executed by robot on-board; users are delighted to see the robot acted on their spoken word without needing the app or internet |
| 13  | Room mode / area mode cleaning selection                              | **Attractive**      | Power feature; most users don't expect it but love it when discovered                                                                                        |
| 14  | Robot location service display on map                                 | **One-dimensional** | More precise location shown → better user experience                                                                                                         |
| 15  | Push notifications (job done, errors)                                 | **Attractive**      | Not expected but positively surprising when present                                                                                                          |
| 16  | Dark mode / accessibility settings                                    | **Indifferent**     | Most users do not make app choice based on this                                                                                                              |

---

## 4. Stakeholders

The following stakeholders are identified for the **robot app** requirements engineering phase:

| Stakeholder                                 | Role / Affiliation          | Interest in the System                                                                                                            |
| ------------------------------------------- | --------------------------- | --------------------------------------------------------------------------------------------------------------------------------- |
| **End User (Homeowner)**                    | Primary user                | Uses the app daily to control and monitor the robot                                                                               |
| **Family Member / Secondary User**          | Secondary user              | May also use the app; expects simple, intuitive UI                                                                                |
| **App Developer**                           | Internal — software team    | Implements the app; defines technical feasibility                                                                                 |
| **UX / UI Designer**                        | Internal                    | Designs usable and accessible interfaces                                                                                          |
| **Cloud Service Provider**                  | External partner            | Hosts user accounts, relays status and commands between app and robot                                                             |
| **Robot Firmware Team (Team B)**            | Internal — quartet partners | The app must match the commands and data formats the firmware exposes, including the voice command status field in status updates |
| **iOS / Android Platform (Apple / Google)** | External ecosystem          | App must comply with App Store / Play Store guidelines                                                                            |
| **QA / Test Engineer**                      | Internal                    | Validates app behaviour against requirements                                                                                      |
| **Product Manager**                         | Internal                    | Prioritises features by market value and user feedback                                                                            |
| **Data Protection Officer**                 | Internal / Legal            | Ensures GDPR compliance for user data stored in the cloud                                                                         |
| **Network / WIFI Router**                   | System actor                | Mediates local discovery of the robot by the app                                                                                  |

---

## 5. Functional and Non-Functional Requirements (IEEE Style)

Each requirement follows IEEE-830 format: _"The [system] shall [action] [condition]."_ Each sentence expresses exactly one requirement.

### Functional Requirements

| ID    | Requirement                                                                                                                                                          |
| ----- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| FR-01 | The app shall allow the user to register an account with the cloud system using an email address and password before connecting to any robot.                        |
| FR-02 | The app shall automatically log in the registered user on subsequent launches without requiring manual credential entry.                                             |
| FR-03 | The app shall discover the robot on the local WIFI network after the user has registered with the cloud system.                                                      |
| FR-04 | The app shall send a "start auto" command to the robot via the cloud, causing it to begin autonomous cleaning and SLAM mapping.                                      |
| FR-05 | The app shall send a "pause" command to the robot via the cloud to suspend its current cleaning operation.                                                           |
| FR-06 | The app shall send a "resume" command to the robot via the cloud to continue a previously paused cleaning session.                                                   |
| FR-07 | The app shall send a "return home" command to the robot via the cloud to navigate it back to the charging dock.                                                      |
| FR-08 | The app shall display a live map of the robot's environment, updated from status data received via the cloud at regular intervals.                                   |
| FR-09 | The app shall display auto-generated area segments ("rooms") on the map derived from the robot's SLAM algorithm.                                                     |
| FR-10 | The app shall allow the user to start cleaning in "room" mode by selecting one or more auto-generated room segments on the map.                                      |
| FR-11 | The app shall allow the user to define custom cleaning regions on the map in "region" mode by drawing boundaries.                                                    |
| FR-12 | The app shall allow the user to schedule future cleaning jobs by selecting a room or region and a date/time.                                                         |
| FR-13 | The app shall display the robot's current position on the map using the location data provided by the robot firmware via the cloud.                                  |
| FR-14 | The app shall display the robot's current status including operating mode, battery level, and any active errors.                                                     |
| FR-15 | The app shall display the job history including the area covered, timestamp, and remarks for each completed job.                                                     |
| FR-16 | The app shall display the most recently executed embedded voice command and its timestamp, as received passively in the robot's regular status update via the cloud. |
| FR-17 | The app shall send push notifications to the user when a cleaning job is completed or when the robot encounters an error.                                            |

### Non-Functional Requirements

| ID     | Requirement                                                                                                                       |
| ------ | --------------------------------------------------------------------------------------------------------------------------------- |
| NFR-01 | The app shall be available for both iOS (version 15+) and Android (version 10+) platforms.                                        |
| NFR-02 | The app shall relay user commands to the robot via the cloud within 2 seconds under normal WIFI conditions.                       |
| NFR-03 | The app shall refresh the displayed map and robot status at intervals not exceeding 5 seconds when connected.                     |
| NFR-04 | The app shall store user credentials securely using the platform keychain / keystore and shall not store passwords in plain text. |
| NFR-05 | The app shall comply with GDPR: user data stored in the cloud shall be deletable on user request.                                 |
| NFR-06 | The app shall function for map viewing and job history browsing even when the robot is offline or out of WIFI range.              |
| NFR-07 | The app UI shall be operable with no more than 3 taps to reach any primary function (start, pause, home).                         |
| NFR-08 | The app shall display a meaningful error message within 3 seconds if the robot connection or cloud service is unavailable.        |

---

## 6. Use Cases with Short Descriptions and Traceability Matrix

### Use Case List

| UC-ID | Use Case Name          | Initiating Actor | Short Description                                                                                                                                                                             |
| ----- | ---------------------- | ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| UC-01 | RegisterWithCloud      | User             | The user creates an account in the app's cloud system using email and password to authorise robot use.                                                                                        |
| UC-02 | LoginToApp             | User             | The app automatically authenticates a returning user using stored credentials; no manual input required.                                                                                      |
| UC-03 | DiscoverRobot          | User / App       | After registration, the app detects the robot on the local WIFI network and links it to the user's cloud account.                                                                             |
| UC-04 | StartAutoMode          | User             | The user commands the robot to begin autonomous cleaning and SLAM mapping via the app.                                                                                                        |
| UC-05 | PauseOperation         | User             | The user suspends the robot's current cleaning session via the app.                                                                                                                           |
| UC-06 | ResumeOperation        | User             | The user continues a previously paused cleaning session via the app.                                                                                                                          |
| UC-07 | ReturnToHome           | User             | The user commands the robot to navigate back to the charging dock via the app.                                                                                                                |
| UC-08 | ViewLiveMap            | User             | The user views the current SLAM map with room segments, robot position, and last voice command status.                                                                                        |
| UC-09 | StartRoomMode          | User             | The user selects one or more auto-generated room segments on the map to restrict cleaning to those areas.                                                                                     |
| UC-10 | DefineCleaningRegion   | User             | The user draws a custom region boundary on the map to define a specific cleaning zone.                                                                                                        |
| UC-11 | ScheduleJob            | User             | The user plans a future cleaning job by selecting a room or region and a date/time.                                                                                                           |
| UC-12 | ViewJobHistory         | User             | The user browses the list of past cleaning jobs with timestamps, area covered, and remarks.                                                                                                   |
| UC-13 | ViewVoiceCommandStatus | User             | The user views the last voice command executed by the robot on-board; this status is received passively in the app's regular status update — no app action triggers the voice feature itself. |
| UC-14 | ReceiveNotification    | App / Cloud      | The app delivers a push notification to the user when a job completes or when the robot encounters an error.                                                                                  |

### Traceability Matrix

| UC-ID | FR-01 | FR-02 | FR-03 | FR-04 | FR-05 | FR-06 | FR-07 | FR-08 | FR-09 | FR-10 | FR-11 | FR-12 | FR-13 | FR-14 | FR-15 | FR-16 | FR-17 | NFR-01 | NFR-02 | NFR-03 | NFR-04 | NFR-05 | NFR-06 | NFR-07 | NFR-08 |
| ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ----- | ------ | ------ | ------ | ------ | ------ | ------ | ------ | ------ |
| UC-01 | ✓     |       |       |       |       |       |       |       |       |       |       |       |       |       |       |       |       | ✓      |        |        | ✓      | ✓      |        |        |        |
| UC-02 |       | ✓     |       |       |       |       |       |       |       |       |       |       |       |       |       |       |       | ✓      |        |        | ✓      |        |        |        |        |
| UC-03 |       |       | ✓     |       |       |       |       |       |       |       |       |       |       |       |       |       |       |        |        |        |        |        |        |        | ✓      |
| UC-04 |       |       |       | ✓     |       |       |       |       |       |       |       |       |       | ✓     |       |       |       | ✓      | ✓      |        |        |        |        | ✓      | ✓      |
| UC-05 |       |       |       |       | ✓     |       |       |       |       |       |       |       |       | ✓     |       |       |       | ✓      | ✓      |        |        |        |        | ✓      | ✓      |
| UC-06 |       |       |       |       |       | ✓     |       |       |       |       |       |       |       | ✓     |       |       |       | ✓      | ✓      |        |        |        |        | ✓      | ✓      |
| UC-07 |       |       |       |       |       |       | ✓     |       |       |       |       |       |       | ✓     |       |       |       | ✓      | ✓      |        |        |        |        | ✓      | ✓      |
| UC-08 |       |       |       |       |       |       |       | ✓     | ✓     |       |       |       | ✓     | ✓     |       | ✓     |       | ✓      |        | ✓      |        |        | ✓      | ✓      |        |
| UC-09 |       |       |       |       |       |       |       | ✓     | ✓     | ✓     |       |       |       |       |       |       |       | ✓      | ✓      |        |        |        |        | ✓      |        |
| UC-10 |       |       |       |       |       |       |       | ✓     |       |       | ✓     |       |       |       |       |       |       | ✓      |        |        |        |        |        | ✓      |        |
| UC-11 |       |       |       |       |       |       |       |       |       | ✓     | ✓     | ✓     |       |       |       |       |       | ✓      |        |        |        |        |        | ✓      |        |
| UC-12 |       |       |       |       |       |       |       |       |       |       |       |       |       |       | ✓     |       |       | ✓      |        |        |        | ✓      | ✓      |        |        |
| UC-13 |       |       |       |       |       |       |       | ✓     |       |       |       |       |       | ✓     |       | ✓     |       | ✓      |        | ✓      |        |        |        |        |        |
| UC-14 |       |       |       |       |       |       |       |       |       |       |       |       |       |       |       |       | ✓     | ✓      |        |        |        |        |        |        | ✓      |

---

## 7. Use Case Diagram

Draw the following in **draw.io** or **Visual Paradigm** and export as PNG into `Lab2/diagrams/`.

**Actors:**

- User (primary)
- Cloud Service (external system)
- Robot Firmware / Team B (external system — sends status; receives commands)
- WIFI Network (system actor)

**Key relationships:**

```
UC-02 LoginToApp          <<include>>  UC-01 RegisterWithCloud
UC-03 DiscoverRobot       <<include>>  UC-02 LoginToApp
UC-08 ViewLiveMap         <<include>>  UC-02 LoginToApp
UC-09 StartRoomMode       <<include>>  UC-08 ViewLiveMap
UC-10 DefineRegion        <<include>>  UC-08 ViewLiveMap
UC-11 ScheduleJob         <<include>>  UC-08 ViewLiveMap
UC-13 ViewVoiceStatus     <<include>>  UC-08 ViewLiveMap
UC-14 Notification        <<extend>>   UC-04 StartAutoMode
UC-14 Notification        <<extend>>   UC-07 ReturnToHome
```

**PlantUML source** (paste at plantuml.com to generate PNG):

```plantuml
@startuml RobotApp_UCDiagram_Final
left to right direction
skinparam packageStyle rectangle
skinparam usecase {
  BackgroundColor lightyellow
  BorderColor orange
  ArrowColor black
}
skinparam actor {
  BackgroundColor white
  BorderColor black
}

' ── ACTORS ────────────────────────────────────────────────────────────────
actor "User" as User
actor "Cloud\nService" as Cloud
actor "Robot Firmware\n(Team B)" as Robot

' ── SYSTEM BOUNDARY ───────────────────────────────────────────────────────
rectangle "Robot App System" {

  ' ── REGISTRATION & LOGIN CHAIN (right side, top to bottom) ──────────────
  usecase "UC-01\nRegisterWithCloud" as UC01
  usecase "UC-02\nLoginToApp" as UC02
  usecase "UC-03\nDiscoverRobot" as UC03

  ' ── CENTRAL UC ──────────────────────────────────────────────────────────
  usecase "UC-08\nViewLiveMap" as UC08

  ' ── COMMANDS (top area) ─────────────────────────────────────────────────
  usecase "UC-04\nStartAutoMode" as UC04
  usecase "UC-07\nReturnToHome" as UC07

  ' ── MAP-DEPENDENT UCs (left area) ───────────────────────────────────────
  usecase "UC-09\nStartRoomMode" as UC09
  usecase "UC-10\nDefineCleaningRegion" as UC10
  usecase "UC-11\nScheduleJob" as UC11
  usecase "UC-13\nViewVoiceCommandStatus" as UC13

  ' ── STANDALONE UCs ──────────────────────────────────────────────────────
  usecase "UC-05\nPauseOperation" as UC05
  usecase "UC-06\nResumeOperation" as UC06
  usecase "UC-12\nViewJobHistory" as UC12

  ' ── NOTIFICATION (bottom) ───────────────────────────────────────────────
  usecase "UC-14\nReceiveNotification" as UC14
}

' ── USER ASSOCIATIONS ─────────────────────────────────────────────────────
User --> UC01
User --> UC02
User --> UC03
User --> UC04
User --> UC05
User --> UC06
User --> UC07
User --> UC08
User --> UC09
User --> UC10
User --> UC11
User --> UC12

' ── CLOUD ASSOCIATIONS ────────────────────────────────────────────────────
' Only where cloud has direct meaningful role
Cloud --> UC01
Cloud --> UC03
Cloud --> UC08
Cloud --> UC14

' ── ROBOT FIRMWARE ASSOCIATIONS ───────────────────────────────────────────
' Robot sends map data and voice status — no cloud for voice
Robot --> UC08
Robot --> UC13

' ── INCLUDE RELATIONSHIPS ─────────────────────────────────────────────────
' Arrow: FROM the depending UC TO the required UC
' Meaning: the base UC cannot run without the included UC

UC02 ..> UC01 : "<<include>>"
' Login always requires registration to exist first

UC03 ..> UC02 : "<<include>>"
' DiscoverRobot always requires being logged in first

UC08 ..> UC02 : "<<include>>"
' ViewLiveMap always requires being logged in first

UC09 ..> UC08 : "<<include>>"
' StartRoomMode always requires seeing the map first

UC10 ..> UC08 : "<<include>>"
' DefineCleaningRegion always requires seeing the map first

UC11 ..> UC08 : "<<include>>"
' ScheduleJob always requires seeing the map first

UC13 ..> UC08 : "<<include>>"
' ViewVoiceCommandStatus is always shown as part of the map screen

' ── EXTEND RELATIONSHIPS ──────────────────────────────────────────────────
' Arrow: FROM the extending UC TO the base UC
' Meaning: sometimes happens on top of the base UC, under certain conditions

UC14 ..> UC04 : "<<extend>>"
' Notification SOMETIMES fires during StartAutoMode
' Condition: job completes or error occurs during cleaning

UC14 ..> UC07 : "<<extend>>"
' Notification SOMETIMES fires during ReturnToHome
' Condition: robot successfully docks or fails to dock

' ── NOTE FOR VOICE FEATURE ────────────────────────────────────────────────
note right of UC13
  Unique feature — no cloud required.
  Robot processes voice on-board
  (hardware mic + firmware).
  App receives status passively
  via regular WIFI update.
end note

@enduml
```

## Diagram Explanation

### Actors

There are three actors, all placed **outside** the system boundary. In UML, actors are entities that exist outside the system and interact with it — they can be humans or external systems.

| Actor                       | Type            | Role                                                                                                                                                                                     |
| --------------------------- | --------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **User**                    | Human           | The homeowner who uses the app. Primary actor — initiates most use cases directly by tapping buttons in the app.                                                                         |
| **Cloud Service**           | External system | Handles account registration, robot linking, map data relay, and push notifications. Only connected where it has a direct and meaningful role — not drawn for every UC to avoid clutter. |
| **Robot Firmware (Team B)** | External system | Developed by Team B. Sends map data and voice command status to the app. Owns the voice feature entirely — no cloud involved in the voice path.                                          |

---

### System Boundary

The rectangle labelled **"Robot App System"** contains all 14 use cases. Everything inside is what the app does. Everything outside is external. This is a fundamental UML concept — the boundary separates the system under design from the outside world.

---

### User Associations

User is connected to UC-01 through UC-12 directly. These are all use cases the user consciously initiates by interacting with the app.

UC-13 and UC-14 have **no User association** because:

- **UC-13** is passive display — the app receives voice status automatically, the user does not trigger it.
- **UC-14** is an automatic push notification — it fires in the background, the user does not initiate it.

---

### Cloud Service Associations

Cloud is only connected to the use cases where it has a direct and meaningful role:

| Association       | Reason                                                                                                                                                           |
| ----------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Cloud → UC-01** | Registration happens through the cloud — the user account is stored there.                                                                                       |
| **Cloud → UC-03** | When the robot is discovered, the app sends the robot ID to the cloud to permanently link it to the user account. Without cloud, the robot cannot be registered. |
| **Cloud → UC-08** | Map data and robot status are relayed from the robot firmware to the app via the cloud at ≤5 second intervals.                                                   |
| **Cloud → UC-14** | Notifications are triggered and delivered via the cloud when a job completes or an error occurs.                                                                 |

Cloud is **not** connected to UC-04, UC-05, UC-06, UC-07 explicitly. Its role in relaying commands is implicit infrastructure and drawing those connections would clutter the diagram without adding meaningful information.

---

### Robot Firmware Associations

| Association       | Reason                                                                                                                                                                                                                  |
| ----------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Robot → UC-08** | Robot Firmware sends map updates and robot position data which the app displays on the live map screen.                                                                                                                 |
| **Robot → UC-13** | Robot Firmware sends the last executed voice command as part of its regular WIFI status update. **No cloud is involved** — this satisfies the lab requirement that the unique feature does not require a cloud service. |

---

### Include Relationships

`<<include>>` means the base use case **always** requires the included use case as a mandatory sub-step. The arrow points **from** the depending UC **toward** the required UC.

| Relationship             | Meaning                                                                                                                                     |
| ------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------- |
| **UC-02 includes UC-01** | You cannot log in without having registered first. Registration is a prerequisite for login.                                                |
| **UC-03 includes UC-02** | You cannot discover a robot without being logged in first. Authentication is required before linking a robot.                               |
| **UC-08 includes UC-02** | You cannot view the live map without being logged in first. All map-related features require authentication.                                |
| **UC-09 includes UC-08** | You cannot start room mode without seeing the map first — the user must select rooms on the map.                                            |
| **UC-10 includes UC-08** | You cannot define a cleaning region without seeing the map first — the user draws boundaries on it.                                         |
| **UC-11 includes UC-08** | You cannot schedule a job without seeing the map first — the user selects a room or region on it.                                           |
| **UC-13 includes UC-08** | Voice command status is always displayed as part of the live map screen — it is not a separate screen, it appears inline with the map view. |

---

### Extend Relationships

`<<extend>>` means the extending use case **sometimes** happens on top of the base use case, only under certain conditions. It is optional and conditional. The arrow points **from** the extending UC **toward** the base UC.

| Relationship            | Condition                                                                                                                                                                           |
| ----------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **UC-14 extends UC-04** | A notification sometimes fires during StartAutoMode — only when the cleaning job completes or an error occurs during cleaning. Not every auto mode session triggers a notification. |
| **UC-14 extends UC-07** | A notification sometimes fires during ReturnToHome — only when the robot successfully docks or fails to dock after maximum retries.                                                 |

---

### Note on UC-13 — Unique Feature

The note on UC-13 explains the unique feature of the quartet:

> _"Voice status received passively from robot via WIFI — no cloud involved. Robot processes voice entirely on-board."_

The robot processes voice commands entirely using a **hardware microphone** and **firmware speech recognition** (Team B). The app plays no role in voice processing — it simply displays the last executed command received passively in the regular WIFI status update. This is the feature that satisfies the lab sheet Task 2 requirement:

> _"Identify a unique feature that involves robot hardware and its firmware and the app, and that does not require a cloud service."_

| Layer        | Role                                                                   |
| ------------ | ---------------------------------------------------------------------- |
| **Hardware** | Physical microphone on the robot body                                  |
| **Firmware** | On-board speech recognition — processes and executes command locally   |
| **App**      | Displays last executed voice command received in regular status update |
| **Cloud**    | Not involved in the voice feature at any point                         |

---

## 8. Detailed Use Case Descriptions and Activity Diagrams

### UC-04: StartAutoMode — Detailed Description

```
Use Case UC-04:        StartAutoMode

Related Requirements:  FR-04, FR-08, FR-13, FR-14, NFR-02, NFR-03, NFR-07, NFR-08

Initiating Actor:      User

Actor's Goal:          To command the robot to begin autonomous cleaning and SLAM
                       mapping of the environment through the app.

Participating Actors:  Cloud Service, Robot Firmware (Team B)

Preconditions:
  - The user is logged in to the app (UC-02 completed).
  - The robot has been discovered and linked to the account (UC-03 completed).
  - The app has an active connection to the cloud service.
  - The robot is not already in auto mode.

Postconditions:
  - The robot has started autonomous cleaning and SLAM mapping.
  - The app begins displaying live map updates and robot status.
  - The user can see the robot's position moving on the map.

Flow of Events for Main Success Scenario:
  1. → User taps the "Start" button in the app (≤3 taps from home screen, NFR-07).
  2. ← App sends "start auto" command to the cloud service.
  3. ← Cloud service relays the command to the robot firmware.
  4. ← Robot firmware transitions to AUTO_MODE and begins cleaning and SLAM mapping.
  5. ← Robot firmware sends status and map updates to cloud at ≤5s intervals (NFR-03).
  6. ← App receives and displays live map updates and robot position (UC-08 included).
  7. ← App updates the status display to show "Auto Mode — Cleaning".

Flow of Events for Extensions (Alternate Scenarios):
  2a. Cloud service is unavailable:
      1. ← App detects no cloud connection.
      2. ← App displays: "Cloud unavailable — command not sent" within 3s (NFR-08).
      → User must wait for cloud service to recover.

  3a. Cloud service cannot reach the robot (robot offline / out of WIFI range):
      1. ← Cloud returns a delivery failure to the app.
      2. ← App displays: "Robot unreachable — check WIFI connection" within 3s (NFR-08).
      3. Robot remains in its current state.
      → User must ensure robot is powered on and connected to WIFI.

  3b. Robot is already in AUTO_MODE:
      1. ← Robot firmware rejects the command and returns current status.
      2. ← App displays current status without any state change.

  4a. Robot reports low battery on startup:
      1. ← Robot firmware sends low-battery status to cloud.
      2. ← App displays: "Battery low — robot returning to dock".
      → Auto mode does not start; robot docks automatically.
```

#### Activity Diagram – UC-04: StartAutoMode

Draw in **draw.io** or **Visual Paradigm** with three swimlanes: **User**, **App / Cloud**, **Robot Firmware**.

```plantuml
@startuml UC04_StartAutoMode_Activity

|User|
start
:Tap "Start" button\n(≤3 taps from home screen);

|App / Cloud|
if (Cloud available?) then (no)
  :Display error:\n"Cloud unavailable"\nwithin 3 seconds;
  stop
else (yes)
endif
:Send "start auto"\ncommand to cloud;

if (Robot reachable?) then (no)
  :Return delivery failure;
  :Display error:\n"Robot unreachable"\nwithin 3 seconds;
  stop
else (yes)
endif

if (Robot already\nin AUTO_MODE?) then (yes)
  :Return current status;
  :Display current\nstatus — no change;
  stop
else (no)
endif
:Relay command\nto robot firmware;

|Robot Firmware|
if (Battery sufficient?) then (no)
  :Send low-battery\nstatus to cloud;

  |App / Cloud|
  :Display:\n"Battery low —\nrobot returning to dock";
  stop
else (yes)
endif
:Transition to AUTO_MODE;
:Start cleaning\nand SLAM mapping;

while (Running?) is (yes)
  :Send status + map updates\nto cloud (every ≤5 seconds);

  |App / Cloud|
  :Receive status\nand map data;
  :Display live map\nwith robot position;
  :Show: "Auto Mode — Cleaning";
endwhile (stop command received)

|App / Cloud|
:Update status display;
stop

@enduml
```

---

### UC-03: DiscoverRobot — Detailed Description

```
Use Case UC-03:        DiscoverRobot

Related Requirements:  FR-03, NFR-08

Initiating Actor:      User

Actor's Goal:          To locate the robot on the local WIFI network and link it
                       permanently to the user's cloud account so that the app
                       can send commands and receive status from it.

Participating Actors:  Cloud Service, WIFI Network, Robot Firmware

Preconditions:
  - The user is registered and logged in to the app (UC-02 completed).
  - The robot is powered on and connected to the same local WIFI network as the phone.
  - This is the first time connecting this robot to this account.

Postconditions:
  - The robot is permanently linked to the user's cloud account.
  - Future sessions do not require rediscovery — only automated login (UC-02).
  - The app can now send commands and receive status data from the robot via cloud.

Flow of Events for Main Success Scenario:
  1. → User opens the app for the first time after registration and taps "Add Robot".
  2. ← App scans the local WIFI network for available robots.
  3. ← App displays a list of discovered robots with their device identifiers.
  4. → User selects their robot from the list.
  5. ← App sends the robot identifier and user account ID to the cloud service for linking.
  6. ← Cloud service registers the robot–account association permanently.
  7. ← App confirms: "Robot linked successfully".
  8. ← App navigates to the main control screen.

Flow of Events for Extensions (Alternate Scenarios):
  2a. No robots found on the local WIFI network:
      1. ← App displays: "No robots found. Ensure your robot is powered on
             and connected to the same WIFI network."
      2. → User powers on robot or resolves WIFI issue.
      3. → User taps "Retry".
      4. Continue from step 2.

  4a. User's robot does not appear in the discovered list (different WIFI network):
      1. ← App displays: "Robot not found — ensure phone and robot share
             the same WIFI network."
      → User resolves network mismatch and retries.

  6a. Cloud service is unavailable during linking:
      1. ← App displays: "Could not reach cloud. Please try again later."
      2. Robot remains unlinked; no association is stored.
      → User retries when the cloud service is available.
```

#### Activity Diagram – UC-03: DiscoverRobot

Draw in **draw.io** or **Visual Paradigm** with three swimlanes: **User**, **App**, **Cloud Service**.

```plantuml
@startuml UC03_DiscoverRobot_Activity

|User|
start
:Open app after registration;
:Tap "Add Robot";

|App|
:Scan local WIFI network\nfor available robots;

if (Robots found?) then (no)
  :Display:\n"No robots found.\nCheck robot power and WIFI";

  |User|
  :Power on robot /\nfix WIFI connection;
  :Tap "Retry";

  |App|
  :Scan local WIFI\nfor robots;
else (yes)
endif

:Display list of\ndiscovered robots;

|User|
:Select robot from list;

|App|
:Send robot ID +\nuser account to cloud;

|Cloud Service|
if (Cloud available?) then (no)
  :Return error to app;

  |App|
  :Display:\n"Could not reach cloud.\nTry again later.";
  stop
else (yes)
  :Register robot–account\nassociation permanently;
  :Confirm pairing to app;
endif

|App|
:Display:\n"Robot linked successfully";
:Navigate to\nmain control screen;
stop

@enduml
```

---

## 9. Horizontal Prototype (Java)

The prototype is a menu-driven console Java simulation covering all 14 app-side use cases. The key design point for UC-13 is that the app never processes voice — it only displays what the robot already did, received passively in the status update. The prototype implements only Team A (app) behaviour; robot firmware, LIDAR, docking algorithms, and speech recognition are NOT implemented and are treated as external services (Team B scope).

The prototype source is located at `App/App/RobotApp.java`.

### Running the Prototype

```bash
# From your git repo root:
javac App/App/RobotApp.java
java -cp App/App RobotApp
```

Example menu-driven session (numbers correspond to the prototype menu):

- 1 → Register
- 2 → Login
- 3 → Discover robot
- 4 → Start auto mode
- 8 → View live map
- 15 → Simulate robot status update
- 13 → View voice command status
- 7 → Return home
- 12 → View job history
- 14 → View notifications
- 0 → Exit

The prototype demonstrates the following concepts from the requirements engineering material:

- **Horizontal prototype:** it covers the breadth of the app use cases instead of implementing one feature deeply.
- **Use-case realization:** each menu option corresponds to one app-side use case.
- **Preconditions:** actions such as starting the robot or viewing the map require login and robot discovery first.
- **Alternative/error scenarios:** unavailable cloud service and unreachable robot are simulated.
- **System boundary:** robot firmware, LIDAR, docking algorithms, and speech recognition are outside Team A scope and are represented only through mocked status updates.
- **Traceability:** the implemented menu options correspond to UC-01 through UC-14 from the use case list.

---

## Folder Structure in Git

```
sandbox/
├── .gitignore              ← *.class, *.zip, *.pdf, *.DS_Store
├── README.md
├── App/
│   ├── Lab2report.md               ← this file
│   ├── diagrams/
│   │   ├── UC_Diagram.puml         ← PlantUML source Task 7
│   │   ├── UC_Diagram.png          ← rendered image (commit this)
│   │   ├── UC04_Activity.puml      ← Task 8 UC-04 source
│   │   ├── UC04_Activity.png       ← rendered image
│   │   ├── UC03_Activity.puml      ← Task 8 UC-03 source
│   │   └── UC03_Activity.png       ← rendered image
│   └── App/
│       └── RobotApp.java           ← Task 9 prototype
└── Robot/

```

---

## Appendix — Prompt Report

| Prompt                                                                                                                                                        | Tool   | Input Reference                               |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------ | --------------------------------------------- |
| "Generate IEEE-style requirements for a robot vacuum app based on lab sheet Problem 2"                                                                        | Claude | SE_Lab1-2_Renz.pdf, p.2 Problem 2             |
| "Classify app features using Kano model categories"                                                                                                           | Claude | SE_02a_Renz_ReqEng.pdf, slides 35–36          |
| "Generate PlantUML UC diagram for robot app with correct include/extend"                                                                                      | Claude | SE_02b_Renz_UCdiagrams.pdf, slides 19–24      |
| "Generate swimlane activity diagrams for UC-04 and UC-03"                                                                                                     | Claude | SE_03a_Renz_ActivityDiagrams.pdf, slides 8–13 |
| "Revise the Java horizontal prototype so it represents only Team A app-side behavior, using a menu-driven console interface and mocked robot/cloud responses" | Claude | SE_Lab1-2_Renz.pdf, p.3 Task 9                |
