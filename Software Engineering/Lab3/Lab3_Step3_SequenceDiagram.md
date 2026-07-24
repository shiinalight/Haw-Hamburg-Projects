# SE Lab 3 – Step 3: Sequence Diagram & Class Model (Team A — Robot App)

> **Authors:** Nooshin Pourkamali (@Npourkama) Danny Gouda (@DannyG32)
> **Topic:** Robot App (Team A) — UC Cluster Demonstrator

---

## Overview

Following the lecture (SE_04b, SE_05a) two-step process:

1. Walk through the domain model concepts in sequence diagrams to identify runtime execution and control structures
2. Derive methods and refine attributes → produce the class model

We produce sequence diagrams for two key UCs from the cluster:

- **UC-04 StartAutoMode** — core robot control flow
- **UC-13 ViewVoiceCommandStatus** — the unique feature (no cloud)

These two together cover all domain model concepts and reveal all necessary methods.

---

## Step 3.1 — Sequence Diagram: UC-04 StartAutoMode

This diagram walks through the domain model concepts for the main success scenario of UC-04.

### Participants (lifelines):

- `User` — initiating actor
- `:CommandInput` — boundary, receives user tap
- `:AppController` — control, coordinates everything
- `:CommandSender` — boundary, sends to cloud
- `:StatusReceiver` — boundary, receives updates
- `:RobotStatus` — entity, holds robot state
- `:SlamMap` — entity, holds map data
- `:MapRenderer` — control, renders map
- `:MapScreen` — boundary, displays to user
- `Cloud Service` — external actor
- `Robot Firmware` — external actor

### PlantUML Source

```plantuml
@startuml UC04_StartAutoMode_SequenceDiagram
skinparam sequenceArrowThickness 2
skinparam participantBorderColor black

actor "User" as User
boundary ":CommandInput" as CI
control ":AppController" as AC
boundary ":CommandSender" as CS
boundary ":StatusReceiver" as SR
entity ":RobotStatus" as RS
entity ":SlamMap" as SM
control ":MapRenderer" as MR
boundary ":MapScreen" as MS
actor "Cloud Service" as Cloud
actor "Robot Firmware" as Robot

User -> CI : tap("Start")
activate CI
CI -> AC : onStartCommand()
activate AC

alt [cloud unavailable]
  AC -> MS : showError("Cloud unavailable")
else [cloud available]
  AC -> CS : sendCommand("start_auto")
  activate CS
  CS -> Cloud : POST /command {type: "start_auto"}
  activate Cloud

  alt [robot unreachable]
    Cloud --> CS : error("Robot unreachable")
    CS --> AC : onCommandFailed("Robot unreachable")
    AC -> MS : showError("Robot unreachable — check WIFI")
  else [robot already in AUTO_MODE]
    Cloud --> CS : error("Already running")
    CS --> AC : onCommandFailed("Already running")
    AC -> MS : showStatus("Already in auto mode")
  else [battery too low]
    Cloud --> CS : error("Battery low")
    CS --> AC : onCommandFailed("Battery low")
    AC -> MS : showError("Battery low — robot returning to dock")
  else [success]
    Cloud -> Robot : relayCommand("start_auto")
    activate Robot
    Robot --> Cloud : ack("AUTO_MODE started")
    deactivate Robot
    Cloud --> CS : success("AUTO_MODE")
    deactivate Cloud
    CS --> AC : onCommandSuccess("AUTO_MODE")
    deactivate CS

    loop [every ≤5 seconds while AUTO_MODE]
      Cloud -> SR : pushStatusUpdate(statusJSON)
      activate SR
      SR -> RS : update(mode, battery, posX, posY, error)
      activate RS
      RS --> SR : updated
      deactivate RS
      SR -> SM : update(mapCells, rooms, obstacles)
      activate SM
      SM --> SR : updated
      deactivate SM
      SR --> AC : onStatusReceived()
      deactivate SR

      AC -> MR : renderMap(slamMap, robotStatus)
      activate MR
      MR -> SM : getRooms()
      SM --> MR : roomSegments
      MR -> RS : getPosition()
      RS --> MR : positionX, positionY
      MR --> AC : mapRendered
      deactivate MR

      AC -> MS : displayMap(renderedMap)
      MS -> MS : showStatus("Auto Mode — Cleaning")
    end
  end
end

deactivate AC
deactivate CI

@enduml
```

---

## Step 3.2 — Sequence Diagram: UC-13 ViewVoiceCommandStatus (Unique Feature)

This diagram shows how the voice command status arrives in the app — passively, with no cloud involvement in the voice processing itself.

### Participants (lifelines):

- `User` — speaks to robot (not via app)
- `Robot Firmware` — processes voice on-board
- `Cloud Service` — relay channel for status only
- `:StatusReceiver` — receives status update
- `:VoiceCommandStatus` — entity, holds voice data
- `:AppController` — coordinator
- `:MapRenderer` — renders voice status on screen
- `:MapScreen` — displays to user

### PlantUML Source

```plantuml
@startuml UC13_ViewVoiceCommandStatus_SequenceDiagram
skinparam sequenceArrowThickness 2

actor "User" as User
actor "Robot Firmware\n(on-board)" as Robot
actor "Cloud Service" as Cloud
boundary ":StatusReceiver" as SR
entity ":VoiceCommandStatus" as VCS
control ":AppController" as AC
control ":MapRenderer" as MR
boundary ":MapScreen" as MS

note over User, Robot
  User speaks directly to robot.
  No app, no WIFI, no cloud involved
  in voice processing — unique feature.
end note

User -> Robot : speaks("start cleaning")
activate Robot
Robot -> Robot : captureAudio()
Robot -> Robot : recogniseSpeech()

alt [command recognised]
  Robot -> Robot : executeCommand("start_auto")
  note right of Robot
    Voice processed entirely on-board.
    Hardware mic + firmware speech engine.
    No cloud, no internet required.
  end note
  Robot -> Cloud : sendStatusUpdate(\n  {mode, battery, pos,\n   lastVoiceCmd: "start cleaning",\n   lastVoicetime: "14:32"})
  activate Cloud
  Cloud -> SR : pushStatusUpdate(statusJSON)
  activate SR
  SR -> VCS : update("start cleaning", "14:32")
  activate VCS
  VCS --> SR : updated
  deactivate VCS
  SR --> AC : onStatusReceived()
  deactivate SR
  deactivate Cloud

  AC -> MR : renderVoiceStatus(voiceCommandStatus)
  activate MR
  MR -> VCS : getLastCommand()
  VCS --> MR : "start cleaning @ 14:32"
  MR --> AC : voiceStatusRendered
  deactivate MR

  AC -> MS : displayVoiceStatus("Last voice cmd: start cleaning @ 14:32")
  MS --> User : sees confirmation on map screen

else [command not recognised]
  Robot -> Robot : ignoreAudio()
  note right of Robot
    lastVoiceCmd field unchanged
    in next status update.
  end note
  deactivate Robot
end

@enduml
```

---

## Step 3.3 — Methods Identified from Sequence Diagrams

Walking through the sequence diagrams reveals the following methods for each concept class:

| Concept                 | Method                                     | Description                                  | Derived from   |
| ----------------------- | ------------------------------------------ | -------------------------------------------- | -------------- |
| **CommandInput**        | `onStartCommand()`                         | Captures user tap and notifies AppController | UC-04 step 1   |
|                         | `onPauseCommand()`                         | Captures pause tap                           | UC-05          |
|                         | `onResumeCommand()`                        | Captures resume tap                          | UC-06          |
|                         | `onHomeCommand()`                          | Captures home tap                            | UC-07          |
|                         | `onRoomSelected(roomId)`                   | Captures room selection on map               | UC-09          |
|                         | `onRegionDrawn(coordinates)`               | Captures region boundary drawn by user       | UC-10          |
| **AppController**       | `onStartCommand()`                         | Coordinates start auto mode flow             | UC-04          |
|                         | `onPauseCommand()`                         | Coordinates pause flow                       | UC-05          |
|                         | `onResumeCommand()`                        | Coordinates resume flow                      | UC-06          |
|                         | `onHomeCommand()`                          | Coordinates return to home flow              | UC-07          |
|                         | `onStatusReceived()`                       | Triggers map render after status update      | UC-04/13       |
|                         | `onCommandSuccess(mode)`                   | Handles successful command acknowledgement   | UC-04          |
|                         | `onCommandFailed(reason)`                  | Handles command failure — shows error        | UC-04          |
|                         | `onRoomModeSelected(roomId)`               | Coordinates room mode command                | UC-09          |
|                         | `onRegionDefined(coordinates)`             | Creates and stores CleaningRegion            | UC-10          |
|                         | `triggerNotification(type, message)`       | Triggers push notification                   | UC-14          |
| **CommandSender**       | `sendCommand(type)`                        | Sends command JSON to cloud                  | UC-04/05/06/07 |
|                         | `sendRoomCommand(roomId)`                  | Sends room mode command with room ID         | UC-09          |
|                         | `sendRegionCommand(coordinates)`           | Sends region cleaning command                | UC-10          |
|                         | `onCommandSuccess(mode)`                   | Returns success to AppController             | UC-04          |
|                         | `onCommandFailed(reason)`                  | Returns failure to AppController             | UC-04          |
| **StatusReceiver**      | `pushStatusUpdate(statusJSON)`             | Receives status JSON from cloud              | UC-04/13       |
|                         | `onStatusReceived()`                       | Notifies AppController after update          | UC-04/13       |
| **RobotStatus**         | `update(mode, battery, posX, posY, error)` | Updates all status fields                    | UC-04          |
|                         | `getPosition()`                            | Returns current posX, posY                   | UC-04/08       |
|                         | `getMode()`                                | Returns current operating mode               | UC-04/08       |
|                         | `getBattery()`                             | Returns battery level                        | UC-08          |
| **SlamMap**             | `update(mapCells, rooms, obstacles)`       | Updates map data from status update          | UC-04          |
|                         | `getRooms()`                               | Returns list of RoomSegments                 | UC-08/09       |
|                         | `getObstacles()`                           | Returns obstacle positions                   | UC-08          |
| **VoiceCommandStatus**  | `update(command, timestamp)`               | Updates voice command data from status field | UC-13          |
|                         | `getLastCommand()`                         | Returns last command text and timestamp      | UC-13          |
| **MapRenderer**         | `renderMap(slamMap, robotStatus)`          | Renders full map with position               | UC-04/08       |
|                         | `renderVoiceStatus(voiceCommandStatus)`    | Renders last voice command on map screen     | UC-13          |
|                         | `renderRegion(cleaningRegion)`             | Renders user-defined region on map           | UC-10          |
| **MapScreen**           | `displayMap(renderedMap)`                  | Shows rendered map to user                   | UC-08          |
|                         | `displayVoiceStatus(text)`                 | Shows voice status text on screen            | UC-13          |
|                         | `showError(message)`                       | Shows error message within 3s (NFR-08)       | UC-04          |
|                         | `showStatus(text)`                         | Shows current robot status                   | UC-04/08       |
| **NotificationHandler** | `showNotification(type, message)`          | Delivers push notification to device         | UC-14          |
| **Notification**        | `Notification(type, message)`              | Constructor                                  | UC-14          |
| **CleaningRegion**      | `CleaningRegion(coordinates, name)`        | Constructor                                  | UC-10          |
|                         | `getBoundary()`                            | Returns boundary coordinates                 | UC-10          |

---

## Step 3.4 — Refined Attributes (from Sequence Diagrams)

Walking the sequence diagrams reveals additional attributes needed:

| Concept                | Original Attributes                                   | Refined / Added                                                                                                                                                        |
| ---------------------- | ----------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **RobotStatus**        | mode, batteryLevel, positionX, positionY, activeError | _(complete — all used in sequence)_                                                                                                                                    |
| **SlamMap**            | obstacles, lastUpdated                                | + `roomSegments: List<RoomSegment>` (made explicit from getRooms() call)                                                                                               |
| **VoiceCommandStatus** | lastCommand, timestamp                                | _(complete)_                                                                                                                                                           |
| **AppController**      | currentMode                                           | + `commandSender: CommandSender` + `statusReceiver: StatusReceiver` + `mapRenderer: MapRenderer` + `mapScreen: MapScreen` + `notificationHandler: NotificationHandler` |
| **CommandSender**      | _(none)_                                              | + `cloudEndpoint: String` (URL of cloud API)                                                                                                                           |
| **StatusReceiver**     | _(none)_                                              | + `appController: AppController` (reference to notify)                                                                                                                 |

---

## Step 3.5 — OO Design Decisions

| Decision                                                           | Principle Applied     | Reasoning                                                                                                                                                                                               |
| ------------------------------------------------------------------ | --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **AppController delegates to CommandSender and StatusReceiver**    | Delegation to experts | Each concept handles what it knows best — CommandSender knows the cloud API, StatusReceiver knows the data format. AppController only coordinates.                                                      |
| **StatusReceiver populates entity objects directly**               | High cohesion         | StatusReceiver is the expert on incoming data — it parses the JSON and updates RobotStatus, SlamMap, VoiceCommandStatus. AppController doesn't need to know data formats.                               |
| **MapRenderer reads from entity objects**                          | Low coupling          | MapRenderer depends on data objects (SlamMap, RobotStatus, VoiceCommandStatus), not on AppController. If data changes, only entity classes change.                                                      |
| **VoiceCommandStatus updated by StatusReceiver not AppController** | Expert principle      | StatusReceiver is the expert on incoming status data — it knows the JSON format and which field contains the voice command. Delegating this to AppController would increase its coupling unnecessarily. |
| **Separate sendCommand() per command type**                        | High cohesion         | Different commands have different payloads (room mode needs roomId, region mode needs coordinates). Separate methods keep each method focused and testable.                                             |
| **No methods on entity classes except getters/setters**            | Single responsibility | Entities (RobotStatus, SlamMap, VoiceCommandStatus) only know and hold data — they don't process or coordinate. Processing belongs to control concepts.                                                 |

---

## Step 3.6 — Constructors and Initialization Plan

The lab sheet requires planning how all objects are instantiated and initialized.

### Object Creation Order (main bootstrapper)

```java
// UCClusterDemonstrator.java — main bootstrapper

public class UCClusterDemonstrator {
    public static void main(String[] args) {

        // 1. Create entity objects (data holders — no dependencies)
        // These are the data holders — they don't depend on anything else so they're created first.
        RobotStatus robotStatus = new RobotStatus();
        SlamMap slamMap = new SlamMap();
        VoiceCommandStatus voiceCommandStatus = new VoiceCommandStatus();

        // 2. Create boundary output objects
        //The screens and notification system — they also have no dependencies.
        MapScreen mapScreen = new MapScreen();
        NotificationHandler notificationHandler = new NotificationHandler();

        // 3. Create control objects (depend on entities and boundaries)
        //MapRenderer needs the data objects to already exist — it reads from them.
        MapRenderer mapRenderer = new MapRenderer(slamMap, robotStatus, voiceCommandStatus);

        // 4. Create boundary input/communication objects
        //These need the entity objects to already exist too.
        StatusReceiver statusReceiver = new StatusReceiver(robotStatus, slamMap, voiceCommandStatus);
        CommandSender commandSender = new CommandSender();

        // 5. Create central controller (depends on everything)— so it's created last.
        AppController appController = new AppController(
            commandSender,
            statusReceiver,
            mapRenderer,
            mapScreen,
            notificationHandler
        );

        // 6. Wire back-references
        statusReceiver.setAppController(appController);

        // 7. Launch the demonstrator
        //Finally start the input listener — the system is now running.
        CommandInput commandInput = new CommandInput(appController);
        commandInput.start(); // begins listening for user input
    }
}
```

### Constructor Signatures per Class

```java
// Entity classes — no dependencies, simple constructors
//they start empty and get filled later by StatusReceiver.
RobotStatus()
SlamMap()
VoiceCommandStatus()

//These need data immediately when created because they represent a specific thing — a notification always has a type and message, a room always has a name and boundary.
Notification(String type, String message)
RoomSegment(String roomId, String roomName, double[] boundaryCoordinates)
CleaningRegion(String regionId, String regionName, double[] boundaryCoordinates)

// Control classes — depend on entities
//MapRenderer needs the data objects passed in at creation because it reads from them immediately.
MapRenderer(SlamMap slamMap, RobotStatus robotStatus, VoiceCommandStatus vcs)

// Boundary classes — depend on entities and controllers
StatusReceiver(RobotStatus rs, SlamMap sm, VoiceCommandStatus vcs)
CommandSender(String cloudEndpoint)
MapScreen()
NotificationHandler()

// Central controller — depends on all boundaries and controls
AppController(CommandSender cs, StatusReceiver sr, MapRenderer mr,
              MapScreen ms, NotificationHandler nh)

// Input boundary — depends on controller
CommandInput(AppController ac)
```

---

## Step 3.7 — Commit Structure for Git

```
App/
├── domain_model/          ← Step 2 BlueJ classes (no methods)
│   ├── .gitignore         ← *.class, *.ctxt
│   ├── AppController.java
│   ├── MapScreen.java
│   ├── CommandInput.java
│   ├── CommandSender.java
│   ├── StatusReceiver.java
│   ├── MapRenderer.java
│   ├── RobotStatus.java
│   ├── SlamMap.java
│   ├── RoomSegment.java
│   ├── CleaningRegion.java
│   ├── VoiceCommandStatus.java
│   ├── NotificationHandler.java
│   └── Notification.java
│
└── class_model/           ← Step 3 classes (with methods + constructors)
    ├── .gitignore         ← *.class, *.ctxt
    ├── UCClusterDemonstrator.java   ← main() bootstrapper
    ├── AppController.java
    ├── MapScreen.java
    ├── CommandInput.java
    ├── CommandSender.java
    ├── StatusReceiver.java
    ├── MapRenderer.java
    ├── RobotStatus.java
    ├── SlamMap.java
    ├── RoomSegment.java
    ├── CleaningRegion.java
    ├── VoiceCommandStatus.java
    ├── NotificationHandler.java
    └── Notification.java
```

---

## Appendix — Prompt Report

As required by lab regulations, all AI-assisted content is listed below.
Prompts reference input documents by link/section rather than copying content.

| #   | Prompt Summary                                                                                                          | Tool               | Input Reference                                                                              |
| --- | ----------------------------------------------------------------------------------------------------------------------- | ------------------ | -------------------------------------------------------------------------------------------- |
| 1   | "Walk through domain model concepts to produce sequence diagrams for UC-04 and UC-13 following SE_05a lecture approach" | Claude (claude.ai) | SE_Lab3_Renz.pdf — p.1 Step 3; SE_05a_Renz_SequenceDiagrams.pdf — slides 1–20                |
| 2   | "Identify all methods from sequence diagram walkthrough for each concept class"                                         | Claude (claude.ai) | SE_Lab3_Renz.pdf — p.1 Step 3; SE_04b_Renz_OO_DetailedClassDesign.pdf — slides 1–15          |
| 3   | "Apply OO design principles (high cohesion, low coupling, delegation to experts) and document decisions"                | Claude (claude.ai) | SE_04b_Renz_OO_DetailedClassDesign.pdf — OO design principles section                        |
| 4   | "Plan object instantiation order and write constructors for all concept classes"                                        | Claude (claude.ai) | SE_Lab3_Renz.pdf — p.1 finalize section                                                      |
| 5   | "Generate Java class_model files with methods, constructors, and UCClusterDemonstrator main() bootstrapper"             | Claude (claude.ai) | SE_Lab3_Renz.pdf — p.1 finalize section; class names from Lab3_Step2_DomainModel_Final.md    |
| 6   | "Explain UC-04 sequence diagram step by step including combined fragments, lifelines and OO design decisions"           | Claude (claude.ai) | SE_05a_Renz_SequenceDiagrams.pdf — slides 1–20; UC-04 description in Lab3_Step1_UCCluster.md |
