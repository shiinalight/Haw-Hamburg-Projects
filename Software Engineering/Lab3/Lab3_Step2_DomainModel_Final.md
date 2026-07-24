~~# SE Lab 3 – Step 2: Domain Model (Team A — Robot App)

> **Authors:** Danny Gouda (@DannyG32) Nooshin Pourkamali (@Npourkama) 
> **Derived from:** Lab3_Step1_Final.md (UC flows), Lab 2 Report (FRs/NFRs)
> **Following:** SE_03b lecture — identify concepts → associations → attributes → domain model

---

## 2.1 Identifying Concept Responsibilities

Each concept is identified by reading through the UC cluster flow steps in Step 1 and asking:
*what responsibility exists here?*

Classification follows SE_03b slide 9:
- **D (Doing)** = worker concept — performs computation, sends messages, coordinates
- **K (Knowing)** = entity concept — holds data, provides access to it

Sources per concept are the UC flow steps from Step 1 and the Lab 2 FR/NFR numbers.

| Responsibility Description | Type | Concept Name |
|---------------------------|:----:|:-------------|
| Receive user tap on screen (Start, Pause, Resume, Home, room tap, region draw) and forward to AppController. Derived from Step 1 UC-04 step 1, UC-05 step 1, UC-06 step 1, UC-07 step 1, UC-09 step 2, UC-10 step 2. | D | **CommandInput** |
| Coordinate all UC flows in the cluster. Delegate command sending (UC-04–07, UC-09, UC-10). Handle success/failure callbacks. Trigger map rendering after status updates. Trigger notifications on significant state changes (UC-14). FR-04–FR-07, FR-10, FR-11, FR-17. | D | **AppController** |
| Format and send REST command to Cloud Service within 2 seconds (NFR-02). Return success or failure to AppController. Handles: start_auto (FR-04), pause (FR-05), resume (FR-06), return_home (FR-07), room command (FR-10), region command (FR-11). | D | **CommandSender** |
| Receive status push updates from Cloud Service at ≤5 second intervals (NFR-03). Parse JSON. Update RobotStatus, SlamMap, VoiceCommandStatus. Notify AppController. Derived from Step 1 UC-08 steps 1–2, UC-13 steps 5–6. FR-08, FR-13, FR-14, FR-16. | D | **StatusReceiver** |
| Read entity objects and render SLAM map with rooms, obstacles, robot position, and voice command status into a displayable map. Derived from Step 1 UC-08 steps 2–6, UC-13 step 6. FR-08, FR-09, FR-13, FR-16. | D | **MapRenderer** |
| Display rendered map, robot status, error messages, and voice command status to User. Derived from Step 1 UC-08 step 6 ("User sees…"), UC-04 step 6, UC-13 step 7. FR-08, FR-13, FR-14, FR-16, NFR-08. | D | **MapScreen** |
| Deliver push notification to user device when AppController signals a significant event. Derived from Step 1 UC-14 steps 2–3. FR-17. | D | **NotificationHandler** |
| Hold current robot operating mode, battery level, position coordinates, and active error received in each status update. Derived from Step 1 UC-08 steps 4–5, UC-04 postconditions. FR-13, FR-14. | K | **RobotStatus** |
| Hold current SLAM map data: raw map cells, auto-generated room segments, obstacle positions, last updated timestamp. Derived from Step 1 UC-08 steps 2–3, UC-09 preconditions. FR-08, FR-09, NFR-03. | K | **SlamMap** |
| Hold last recognised voice command text and its timestamp, received passively in status update. Derived from Step 1 UC-13 steps 4–7. FR-16. | K | **VoiceCommandStatus** |
| Hold room identifier, name, and boundary coordinates for one auto-generated room segment. Derived from Step 1 UC-09 steps 2–3. FR-09, FR-10. | K | **RoomSegment** |
| Hold boundary coordinates and name for a user-drawn custom cleaning region. Derived from Step 1 UC-10 steps 2–3. FR-11. | K | **CleaningRegion** |
| Hold notification event type and message text. Derived from Step 1 UC-14 steps 2–4. FR-17. | K | **Notification** |

---

## 2.2 Identifying Associations

Associations express **who needs to work together — not how** (SE_03b slide 11).
Each association is derived from the UC flow steps in Step 1 that require two concepts to collaborate.

| Concept Pair | Association Description | Association Name | Derived from |
|-------------|------------------------|:---------------:|-------------|
| CommandInput ↔ AppController | CommandInput receives user taps and notifies AppController to start the correct UC flow | notifies | UC-04/05/06/07/09/10 step 1 |
| AppController ↔ CommandSender | AppController delegates all outgoing cloud commands to CommandSender | delegates sending | UC-04 step 2, UC-05 step 2, UC-06 step 2, UC-07 step 2, UC-09 step 4, UC-10 step 4 |
| AppController ↔ StatusReceiver | StatusReceiver notifies AppController after each incoming status update | receives from | UC-08 step 2, UC-13 step 5 |
| AppController ↔ MapRenderer | AppController delegates map rendering to MapRenderer after each status update | delegates rendering | UC-08 steps 2–5, UC-13 step 6 |
| AppController ↔ MapScreen | AppController instructs MapScreen to display rendered map, status, errors | displays via | UC-04 step 6, UC-08 step 6, UC-13 step 7 |
| AppController ↔ NotificationHandler | AppController triggers NotificationHandler when UC-14 extension condition is met | triggers | UC-14 step 2, UC-07 extension 3a |
| AppController ↔ CleaningRegion | AppController creates CleaningRegion from user-drawn boundary coordinates | creates | UC-10 step 3 |
| StatusReceiver ↔ RobotStatus | StatusReceiver parses status JSON and updates RobotStatus fields | updates | UC-08 step 2, UC-04 step 5 |
| StatusReceiver ↔ SlamMap | StatusReceiver parses status JSON and updates SlamMap map cells, rooms, obstacles | updates | UC-08 steps 2–3 |
| StatusReceiver ↔ VoiceCommandStatus | StatusReceiver extracts lastVoiceCmd and timestamp from status JSON and updates VoiceCommandStatus | updates | UC-13 step 6, FR-16 |
| MapRenderer ↔ RobotStatus | MapRenderer reads robot position and mode to render robot marker on map | reads | UC-08 step 4, FR-13 |
| MapRenderer ↔ SlamMap | MapRenderer reads rooms and obstacles to render the SLAM map | reads | UC-08 steps 2–3, FR-08, FR-09 |
| MapRenderer ↔ VoiceCommandStatus | MapRenderer reads last voice command to render it inline on map screen | reads | UC-13 step 6, FR-16 |
| SlamMap ↔ RoomSegment | SlamMap contains a list of RoomSegment objects (0..*) | contains | UC-09 step 2, FR-09 |
| NotificationHandler ↔ Notification | NotificationHandler creates and delivers a Notification object to the device | delivers | UC-14 steps 2–3, FR-17 |

---

## 2.3 Identifying Attributes (Properties)

Attribute **names only** at this stage — no data types yet (SE_03b slide 23).
Each attribute is justified by a FR/NFR from Lab 2 or a UC flow step from Step 1.

| Concept | Attribute | Justification |
|---------|-----------|---------------|
| **RobotStatus** | mode | Current operating mode displayed to user — FR-14; UC-04 postconditions, UC-08 step 5 |
| | batteryLevel | Battery percentage displayed to user — FR-14; UC-08 step 5 |
| | positionX | Robot X coordinate on SLAM map — FR-13; UC-08 step 4 |
| | positionY | Robot Y coordinate on SLAM map — FR-13; UC-08 step 4 |
| | activeError | Active error message shown on screen — FR-14, NFR-08; UC-04 extensions |
| **SlamMap** | mapCells | Raw 2D map grid from SLAM algorithm — FR-08; UC-08 step 2 |
| | roomSegments | List of auto-generated room segments — FR-09; UC-08 step 3, UC-09 preconditions |
| | obstacles | Obstacle positions detected by SLAM — FR-08; UC-08 step 2 |
| | lastUpdated | Timestamp of last received update — NFR-03; UC-08 step 1 |
| **VoiceCommandStatus** | lastCommand | Text of last recognised voice command — FR-16; UC-13 steps 4–7 |
| | timestamp | Time robot executed the command — FR-16; UC-13 step 7 ("14:32") |
| **RoomSegment** | roomId | Identifies room for sending room command — FR-10; UC-09 step 3 |
| | roomName | Human-readable room label displayed on map — FR-09; UC-09 step 2 |
| | boundaryCoordinates | Polygon boundary drawn on map — FR-09; UC-09 preconditions |
| **CleaningRegion** | regionId | Identifies the user-drawn region | FR-11; UC-10 step 3 |
| | regionName | Human-readable label — FR-11; UC-10 step 3 |
| | boundaryCoordinates | User-drawn polygon coordinates sent to cloud — FR-11; UC-10 steps 2–4 |
| **Notification** | type | Event type e.g. CLEANING_COMPLETE, DOCK_FAILED — FR-17; UC-14 step 2 |
| | message | Push notification message text — FR-17; UC-14 steps 3–4 |
| **CommandSender** | cloudEndpoint | REST API URL of Cloud Service — NFR-02; UC-04 step 2 |
| **StatusReceiver** | appController | Back-reference to AppController for callback — UC-08 step 2, UC-13 step 5 |
| **AppController** | currentMode | Currently known robot mode — UC-04 postconditions, FR-14 |
| | commandSender | Reference to CommandSender for delegation — UC-04/05/06/07/09/10 step 2 |
| | statusReceiver | Reference to StatusReceiver — UC-08 step 1 |
| | mapRenderer | Reference to MapRenderer — UC-08 steps 2–5 |
| | mapScreen | Reference to MapScreen — UC-08 step 6, UC-13 step 7 |
| | notificationHandler | Reference to NotificationHandler — UC-14 step 2 |
| **CommandInput** | appController | Reference to AppController to forward taps to — UC-04/05/06/07/09/10 step 1 |
| **MapRenderer** | slamMap | Reference to SlamMap — UC-08 steps 2–3 |
| | robotStatus | Reference to RobotStatus — UC-08 steps 4–5 |
| | voiceCommandStatus | Reference to VoiceCommandStatus — UC-13 step 6 |

---

## 2.4 Domain Model Diagram

BCE stereotype notation from SE_03b slide 10. **No methods** — without behavior at this stage.

```
                        User (App)
                            |
                            | initiates tap
                            ▼
                   «boundary»
                   CommandInput
                   ─────────────────
                   appController
                            |
                            | notifies
                            ▼
                   «control»
                   AppController
                   ─────────────────
                   currentMode
                   commandSender
                   statusReceiver
                   mapRenderer
                   mapScreen
                   notificationHandler
      ┌────────────┬─────────────┬─────────────┬─────────────┐
      │            │             │             │             │
 delegates     receives     delegates       displays    triggers
  sending        from       rendering         via            │
      │            │             │             │             │
      ▼            │             ▼             ▼             ▼
«boundary»         │       «control»      «boundary»   «boundary»
CommandSender      │       MapRenderer    MapScreen    NotificationHandler
─────────────      │       ────────────   ──────────   ──────────────────
cloudEndpoint      │       slamMap        (display)    (delivery)
                   │       robotStatus                      │
         Cloud     │       voiceCmd..                  delivers
         Service   │           │                            ▼
                   │           │ reads                 «entity»
                   │ updates   ▼                       Notification
                   ▼      «entity»                     ──────────
         ┌─────────┼──── SlamMap                       type
         │         │     ──────────                    message
         ▼         ▼     mapCells
   «entity»   «entity»   roomSegments ──contains(0..*)-► «entity»
   RobotStatus VoiceCommandStatus     obstacles           RoomSegment
   ─────────── ──────────────────     lastUpdated         ───────────
   mode        lastCommand                                roomId
   batteryLevel timestamp                                 roomName
   positionX                                              boundaryCoordinates
   positionY
   activeError

AppController ──creates──► «entity»
                            CleaningRegion
                            ──────────────
                            regionId
                            regionName
                            boundaryCoordinates
```

**Stereotype key (SE_03b slide 10):**
- `«boundary»` — interfaces between actors and system (user input, cloud comms, display, notifications)
- `«control»` — coordinator / worker concepts (doing — coordination and rendering)
- `«entity»` — data holder concepts (knowing — hold and provide data)

---

## 2.5 OO Design Decisions

Following SE_04b slide 14 (Expert Doer, High Cohesion, Low Coupling). Lab sheet: *"Make design decisions based on OO design principles and document them in your report."*

| Decision | Principle | Reasoning |
|----------|-----------|-----------|
| **Separate CommandSender and StatusReceiver** as two distinct boundary classes | High Cohesion | FR-04–FR-07 (sending) and FR-08, FR-14, FR-16 (receiving) are entirely independent. Each has a different external interface (outgoing REST vs incoming push). Merging them gives one class two unrelated reasons to change. |
| **StatusReceiver updates entity objects directly**, not via AppController | Expert Doer | StatusReceiver is the expert on the incoming JSON format (Step 1 UC-08 step 2, UC-13 step 6). Routing parsing through AppController would require passing many parameters, violating the Expert Doer principle (SE_04b slide 14: "method call passes many parameters = violation"). |
| **MapRenderer reads from entity objects directly**, not receiving data from AppController | Low Coupling | MapRenderer depends only on stable data objects (RobotStatus, SlamMap, VoiceCommandStatus). If FR-14 or FR-16 data format changes, only entity classes change — MapRenderer and AppController are unaffected. This shortens communication chains (SE_04b slide 22). |








