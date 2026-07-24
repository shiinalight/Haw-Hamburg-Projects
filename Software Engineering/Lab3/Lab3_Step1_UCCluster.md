# SE Lab 3 – Step 1: UC Cluster Identification (Team A — Robot App)

> **Authors:** Danny Gouda (@DannyG32) Nooshin Pourkamali (@Npourkama)  
> **Source:** UC_Diagram_Pourkamali_correction.puml, Lab 2 Report

---

## 1.1 UC Cluster Selection

From the UC diagram, the cluster is identified by tracing include/extend relationships that connect to the **unique feature UC-13 ViewVoiceCommandStatus**.

**UCs excluded from this cluster (as per lab instructions):**

| UC | Reason for Exclusion |
|----|----------------------|
| UC-01 RegisterWithCloud | Involves cloud only; no unique feature relation |
| UC-02 LoginToApp | Infrastructure prerequisite; involves cloud |
| UC-03 DiscoverRobot | Involves both App and Bot; no unique feature relation |
| UC-11 ScheduleJob | Not related to unique feature |
| UC-12 ViewJobHistory | Not related to unique feature |

**Selected cluster — 9 UCs:**

| UC ID | Name | Relation in Cluster |
|-------|------|---------------------|
| UC-04 | StartAutoMode | Initiating command UC; UC-14 «extend»s it |
| UC-05 | PauseOperation | Standalone operation control |
| UC-06 | ResumeOperation | Standalone operation control |
| UC-07 | ReturnToHome | Command UC; UC-14 «extend»s it |
| UC-08 | ViewLiveMap | **Central hub** — included by UC-09, UC-10, UC-13 |
| UC-09 | StartRoomMode | «include» UC-08 |
| UC-10 | DefineCleaningRegion | «include» UC-08 |
| UC-13 | ViewVoiceCommandStatus | **Unique Feature** — «include» UC-08 |
| UC-14 | ReceiveNotification | «extend» UC-04 and UC-07 |

---

## 1.2 UC Cluster Diagram (structure from .puml)

```
User ──► UC-04 StartAutoMode ◄──«extend»── UC-14 ReceiveNotification
                                                        ▲
User ──► UC-07 ReturnToHome  ──────«extend»────────────┘

User ──► UC-05 PauseOperation
User ──► UC-06 ResumeOperation

User ──► UC-08 ViewLiveMap ◄──«include»── UC-09 StartRoomMode        ◄── User
         ▲  ▲              ◄──«include»── UC-10 DefineCleaningRegion  ◄── User
         │  └─────────────◄──«include»── UC-13 ViewVoiceCommandStatus ◄── Robot Firmware
         │
Cloud Service, Robot Firmware
```

> UC-13 is initiated by Robot Firmware (on-board voice processing) — no cloud involved.  
> UC-08 is the map hub: UC-09, UC-10, and UC-13 all require it via «include».

---

## 1.3 Traceability Matrix — Requirements to UC Cluster

| Requirement (Lab 2 FR/NFR) | UC-04 | UC-05 | UC-06 | UC-07 | UC-08 | UC-09 | UC-10 | UC-13 | UC-14 |
|----------------------------|:-----:|:-----:|:-----:|:-----:|:-----:|:-----:|:-----:|:-----:|:-----:|
| FR-04: Send "start auto" command via cloud | X | | | | | | | | |
| FR-05: Send "pause" command via cloud | | X | | | | | | | |
| FR-06: Send "resume" command via cloud | | | X | | | | | | |
| FR-07: Send "return home" command via cloud | | | | X | | | | | |
| FR-08: Display live map from status data | | | | | X | X | X | X | |
| FR-09: Display auto-generated room segments | | | | | X | X | | | |
| FR-10: Start cleaning in room mode | | | | | | X | | | |
| FR-11: Define custom cleaning region | | | | | | | X | | |
| FR-13: Display robot position on map | | | | | X | | | | |
| FR-14: Display mode, battery, active errors | X | X | X | X | X | | | X | |
| FR-16: Display last voice command + timestamp | | | | | X | | | X | |
| FR-17: Push notification on job complete/error | | | | | | | | | X |
| NFR-02: Relay commands within 2 seconds | X | X | X | X | | X | X | | |
| NFR-03: Refresh map/status every ≤5 seconds | | | | | X | | | X | |
| NFR-07: Any primary function reachable in ≤3 taps | X | X | X | X | | | | | |
| NFR-08: Error message within 3 seconds | X | X | X | X | | | | | X |

---

## 1.4 Detailed UC Descriptions

Following the schema from SE_02b lecture (slide 21):

---

### UC-04: StartAutoMode

| Field | Content |
|-------|---------|
| **Use Case UC-04:** | **StartAutoMode** |
| **Related Requirements:** | FR-04, FR-14; NFR-02, NFR-07, NFR-08 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To command the robot to begin autonomous cleaning and SLAM mapping via the app. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | User is logged in; App is connected to Cloud Service; Robot is docked and idle. |
| **Postconditions:** | Robot is in AUTO_MODE; App displays live SLAM map with robot status updated at ≤5 second intervals. |

**Flow of Events for Main Success Scenario:**  
→ 1. User taps "Start" button in the App (NFR-07: reachable within 3 taps).  
← 2. App sends "start auto" command to the robot via the cloud within 2 seconds (FR-04, NFR-02).  
← 3. Cloud Service relays command to Robot Firmware; Robot Firmware begins AUTO_MODE and acknowledges.  
← 4. Cloud Service confirms AUTO_MODE to App.  
← 5. Cloud Service pushes status updates (mode, battery, position, map data) at ≤5 second intervals (NFR-03).  
← 6. App displays robot status: operating mode, battery level, and any active errors (FR-14).

**Flow of Events for Extensions:**  
→ 2a. Cloud Service unavailable  
← 1. App displays "Cloud unavailable" within 3 seconds (NFR-08); no command sent.  
→ 3a. Robot unreachable  
← 1. Cloud responds with error; App displays "Robot unreachable — check WIFI" within 3 seconds (NFR-08).  
→ 3b. Robot already in AUTO_MODE  
← 1. Cloud responds; App displays "Already in auto mode".  
→ 3c. Battery too low  
← 1. Cloud responds; App displays "Battery low — robot returning to dock" (NFR-08).

---

### UC-05: PauseOperation

| Field | Content |
|-------|---------|
| **Use Case UC-05:** | **PauseOperation** |
| **Related Requirements:** | FR-05, FR-14; NFR-02, NFR-07, NFR-08 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To suspend the robot's current cleaning session via the app. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | User is logged in; Robot is currently in AUTO_MODE (UC-04 active). |
| **Postconditions:** | Robot is in PAUSED state; App displays PAUSED mode and current battery level (FR-14). |

**Flow of Events for Main Success Scenario:**  
→ 1. User taps "Pause" in the App (NFR-07).  
← 2. App sends "pause" command to the robot via the cloud within 2 seconds (FR-05, NFR-02).  
← 3. Cloud relays to Robot Firmware; Robot suspends cleaning and acknowledges.  
← 4. App receives updated status; displays PAUSED mode and battery level (FR-14).

**Flow of Events for Extensions:**  
→ 2a. Cloud unavailable  
← 1. App displays error message within 3 seconds (NFR-08).

---

### UC-06: ResumeOperation

| Field | Content |
|-------|---------|
| **Use Case UC-06:** | **ResumeOperation** |
| **Related Requirements:** | FR-06, FR-14; NFR-02, NFR-07, NFR-08 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To continue a previously paused cleaning session via the app. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | User is logged in; Robot is in PAUSED state (UC-05 completed). |
| **Postconditions:** | Robot resumes AUTO_MODE; App displays AUTO_MODE and battery level (FR-14). |

**Flow of Events for Main Success Scenario:**  
→ 1. User taps "Resume" in the App (NFR-07).  
← 2. App sends "resume" command to the robot via the cloud within 2 seconds (FR-06, NFR-02).  
← 3. Cloud relays; Robot resumes cleaning and acknowledges.  
← 4. App receives updated status; displays AUTO_MODE resumed and battery level (FR-14).

**Flow of Events for Extensions:**  
→ 2a. Cloud unavailable  
← 1. App displays error message within 3 seconds (NFR-08).

---

### UC-07: ReturnToHome

| Field | Content |
|-------|---------|
| **Use Case UC-07:** | **ReturnToHome** |
| **Related Requirements:** | FR-07, FR-13, FR-14; NFR-02, NFR-07, NFR-08 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To command the robot to navigate back to the charging dock via the app. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | User is logged in; Robot is active in any mode except docked. |
| **Postconditions:** | Robot navigates to dock; App displays RETURNING status and robot position on map (FR-13, FR-14). |

**Flow of Events for Main Success Scenario:**  
→ 1. User taps "Home" in the App (NFR-07).  
← 2. App sends "return home" command to the robot via the cloud within 2 seconds (FR-07, NFR-02).  
← 3. Cloud relays; Robot begins navigating to dock and acknowledges.  
← 4. App receives status updates; displays RETURNING mode and tracks robot position on map (FR-13, FR-14).

**Flow of Events for Extensions:**  
→ 2a. Cloud unavailable  
← 1. App displays error message within 3 seconds (NFR-08).  
→ 3a. Robot fails to dock  
← 1. UC-14 fires (extend condition met); App delivers push notification "Robot failed to dock" (FR-17).

---

### UC-08: ViewLiveMap

| Field | Content |
|-------|---------|
| **Use Case UC-08:** | **ViewLiveMap** |
| **Related Requirements:** | FR-08, FR-09, FR-13, FR-14, FR-16; NFR-03, NFR-06, NFR-07 |
| **Initiating Actor:** | User; Cloud Service; Robot Firmware |
| **Actor's Goal:** | To view the current SLAM map with room segments, robot position, and last voice command status. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | User is logged in (include:: UC-02); Robot is active; status push updates are arriving from Cloud Service. |
| **Postconditions:** | App displays live SLAM map with auto-generated room segments (FR-09), robot current position (FR-13), robot status (FR-14), and most recently executed voice command with timestamp (FR-16). |

**Flow of Events for Main Success Scenario:**  
← 1. Cloud Service pushes status update to App at ≤5 second intervals (NFR-03); Robot Firmware sends map and position data.  
← 2. App updates the live map display from status data received via the cloud (FR-08).  
← 3. App displays auto-generated area segments ("rooms") on the map derived from robot SLAM algorithm (FR-09).  
← 4. App displays robot current position on the map using location data from Robot Firmware via the cloud (FR-13).  
← 5. App displays robot status: operating mode, battery level, and active errors (FR-14).  
← 6. App displays most recently executed voice command and its timestamp, received passively in the status update (FR-16).

**Flow of Events for Extensions:**  
→ 1a. Robot offline or out of WIFI range  
← 1. App continues to function for map viewing using last known data (NFR-06); displays "Connection lost" warning.

---

### UC-09: StartRoomMode

| Field | Content |
|-------|---------|
| **Use Case UC-09:** | **StartRoomMode** |
| **Related Requirements:** | FR-08, FR-09, FR-10; NFR-02, NFR-07 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To select one or more auto-generated room segments on the map to restrict cleaning to those areas. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | include:: UC-08 ViewLiveMap — SLAM map with auto-generated room segments is displayed (FR-09); Robot is active. |
| **Postconditions:** | Robot switches to room-targeted cleaning; selected room(s) highlighted on map. |

**Flow of Events for Main Success Scenario:**  
→ 1. User views the live map (include:: UC-08).  
→ 2. User taps one or more auto-generated room segments on the map (FR-10).  
← 3. App captures the selected roomId(s) from the tap.  
← 4. App sends room mode command with roomId(s) to the robot via the cloud within 2 seconds (NFR-02).  
← 5. Cloud relays to Robot Firmware; Robot begins cleaning selected room(s).  
← 6. App receives updated status; selected room(s) highlighted on map (FR-08).

**Flow of Events for Extensions:**  
→ 4a. Cloud unavailable  
← 1. App displays error message within 3 seconds (NFR-08).

---

### UC-10: DefineCleaningRegion

| Field | Content |
|-------|---------|
| **Use Case UC-10:** | **DefineCleaningRegion** |
| **Related Requirements:** | FR-08, FR-11; NFR-07 |
| **Initiating Actor:** | User |
| **Actor's Goal:** | To draw a custom region boundary on the map to define a specific cleaning zone. |
| **Participating Actors:** | Cloud Service, Robot Firmware |
| **Preconditions:** | include:: UC-08 ViewLiveMap — live SLAM map is visible; Robot is active. |
| **Postconditions:** | Robot restricts cleaning to the user-drawn region (FR-11); boundary is displayed on map (FR-08). |

**Flow of Events for Main Success Scenario:**  
→ 1. User views the live map (include:: UC-08).  
→ 2. User draws a custom region boundary on the map by dragging (FR-11).  
← 3. App captures the boundary coordinates and creates a CleaningRegion.  
← 4. App sends region cleaning command with coordinates to the robot via the cloud.  
← 5. Cloud relays to Robot Firmware; Robot restricts cleaning to the defined region.  
← 6. App renders the drawn boundary on the map (FR-08).

**Flow of Events for Extensions:**  
→ 4a. Cloud unavailable  
← 1. App displays error message within 3 seconds (NFR-08).

---

### UC-13: ViewVoiceCommandStatus *(Unique Feature)*

| Field | Content |
|-------|---------|
| **Use Case UC-13:** | **ViewVoiceCommandStatus** |
| **Related Requirements:** | FR-08, FR-14, FR-16; NFR-03 |
| **Initiating Actor:** | Robot Firmware (on-board voice processing — no User App action required) |
| **Actor's Goal:** | The user views the last voice command executed by the robot on-board; received passively in the app's regular status update — no app action triggers the voice feature itself. |
| **Participating Actors:** | Cloud Service |
| **Preconditions:** | include:: UC-08 ViewLiveMap is active — voice command status is always displayed as part of the live map screen, not a separate screen. Robot Firmware has on-board speech recognition enabled. No WIFI, no cloud, no App involvement required for voice recognition itself. |
| **Postconditions:** | App displays the most recently executed embedded voice command and its timestamp as received passively in the robot's regular status update via the cloud (FR-16). E.g. "Last voice command: Start cleaning — 14:32". |

**Flow of Events for Main Success Scenario:**  
→ 1. User speaks a command (e.g. "start cleaning") directly to the Robot — no App, no WIFI, no cloud required.  
← 2. Robot Firmware captures audio and performs on-board speech recognition (e.g. Vosk/PocketSphinx).  
← 3. Robot Firmware executes the command locally — entirely on-board (**unique feature**).  
← 4. Robot Firmware includes lastVoiceCmd and timestamp in the next regular WIFI status update sent to Cloud Service.  
← 5. Cloud Service pushes the status update to the App at ≤5 second intervals (NFR-03); same path as UC-08.  
← 6. App displays the most recently executed embedded voice command and its timestamp (FR-16).  
← 7. User sees on the map screen: "Last voice command: Start cleaning — 14:32".

**Flow of Events for Extensions:**  
→ 2a. Command not recognised by Robot Firmware  
← 1. Robot Firmware ignores audio. lastVoiceCmd field is unchanged in next status update. App continues to display the previous voice command, or nothing if none has been recognised yet.

> **Unique Feature Note:** *"No cloud required. Robot processes voice on-board (hardware mic + firmware). App receives status passively via regular WIFI update."* The voice feature works even when the app is not running at all. This is why Robot Firmware is the initiating actor for UC-13 in the UC diagram, not the User.

---

### UC-14: ReceiveNotification

| Field | Content |
|-------|---------|
| **Use Case UC-14:** | **ReceiveNotification** |
| **Related Requirements:** | FR-17; NFR-08 |
| **Initiating Actor:** | App / Cloud (no User association — fires automatically in background) |
| **Actor's Goal:** | The app delivers a push notification to the user when a job completes or when the robot encounters an error. |
| **Participating Actors:** | Cloud Service |
| **Preconditions:** | Push notifications are enabled on the user's device; UC-04 or UC-07 is active (UC-14 «extend»s both). |
| **Postconditions:** | User receives push notification for the triggering event (FR-17). |

**Extension conditions (from UC diagram):**  
- Extends UC-04: condition = job completes or error occurs during cleaning.  
- Extends UC-07: condition = robot successfully docks or fails to dock.

**Flow of Events for Main Success Scenario:**  
← 1. App detects significant state change from incoming status update (e.g. cleaning complete, battery critical, dock event).  
← 2. App triggers NotificationHandler with event type and message (FR-17).  
← 3. Cloud Service delivers push notification to user's device.  
← 4. User receives notification (e.g. "Cleaning complete", "Robot failed to dock").

