# SE Lab 4 – Design Patterns UC-Cluster Demonstrator (Team A — Robot App)

> **Authors:** Nooshin Pourkamali (@Npourkama), Danny Gouda (@DannyG32)
> **Topic:** Robot App (Team A) — UC Cluster with Design Patterns

---

## Overview

Lab 4 refines the Lab 3 UC-cluster demonstrator by applying three design patterns. The demonstrator covers the same UC cluster (UC-04, UC-05, UC-06, UC-07, UC-08, UC-09, UC-10, UC-13, UC-14) and now applies:

1. **Observer** (Group 1) — `RobotStatus` as observable subject; `MapScreen` and `NotificationHandler` as observers
2. **Decorator** (Group 2) — Map layers decorated with room selections (UC-09) and user-defined regions (UC-10)
3. **Singleton** (Group 3) — `AppController` as single coordinator instance; only one controller may exist

| # | Pattern | Group | GoF Varying Aspect | Primary UC |
|---|---------|-------|--------------------|------------|
| 1 | **Observer** | 1 | Number of objects that depend on another; how dependent objects stay up to date | UC-08, UC-14 |
| 2 | **Decorator** | 2 | Responsibilities of an object without subclassing | UC-09, UC-10 |
| 3 | **Singleton** | 3 | Instantiation control — class ensures only one instance exists | UC-04 to UC-14 |

---

## Pattern 1 — Observer

### GoF Varying Aspect

> *"Number of objects that depend on another object; how the dependent objects stay up to date."*
> — GoF Table 1.2, Observer (293), cited in Renz SE Lecture 5

### Problem (without the pattern)

Without Observer, `StatusReceiver` must manually call every component that needs to react when robot status changes:

```java
// Tightly coupled — bad design
void pushStatusUpdate(String statusJSON) {
    robotStatus.update(...);
    appController.onStatusReceived();     // direct dependency
    mapScreen.showStatus(...);            // direct dependency
    notificationHandler.check(...);       // direct dependency
    // adding a new component = modifying StatusReceiver
}
```

Every new component that needs to react requires modifying `StatusReceiver`, violating the Open/Closed Principle and increasing coupling between the data layer and the display layer.

### Solution

`RobotStatus` becomes the **Subject**. `MapScreen` and `NotificationHandler` register as **Observers**. When `RobotStatus.update()` is called, it automatically notifies all registered observers — no manual calls needed.

### Varying Aspect

**Who observes the robot status may change** — new observers (e.g. a battery warning display, a logging component) can be added at runtime without modifying `RobotStatus` or `StatusReceiver`.

### Structure

```
«interface»                    «interface»
IRobotStatusObserver           IRobotStatusObservable
+ update(RobotStatus)          + addObserver(IRobotStatusObserver)
                               + removeObserver(IRobotStatusObserver)
                               + notifyObservers()
        ↑ implements                    ↑ implements
MapScreen                      RobotStatus
NotificationHandler
```

### Classes

- **`IRobotStatusObserver`** — observer interface
- **`IRobotStatusObservable`** — subject interface
- **`RobotStatus`** — subject — calls `notifyObservers()` automatically after `update()`
- **`MapScreen`** — observer — updates display when notified
- **`NotificationHandler`** — observer — fires push notification when DOCKED or ERROR state detected

### Application to UC Cluster

- **UC-08 ViewLiveMap**: `MapScreen.update()` called automatically every ≤5s when `RobotStatus` changes — map display stays current without any manual call chain
- **UC-14 ReceiveNotification**: `NotificationHandler.update()` checks for DOCKED/ERROR state and fires push notification — no AppController involvement needed

### Consequences

| | |
|---|---|
| **Pro** | `RobotStatus` has zero knowledge of concrete observers — fully decoupled from display layer |
| **Pro** | New observers can be registered at runtime without any existing code changes |
| **Pro** | Replaces the entire manual callback chain from Lab 3 (StatusReceiver → AppController → MapRenderer → MapScreen) |
| **Con** | If many expensive observers are chained, notification overhead may build up — acceptable here given ≤5s update interval |

---

## Pattern 2 — Decorator

### GoF Varying Aspect

> *"Responsibilities of an object without subclassing."*
> — GoF Table 1.2, Decorator (175), cited in Renz SE Lecture 5

### Problem (without the pattern)

Without Decorator, each combination of map layers requires a separate subclass:

```java
// Subclass explosion — bad design
class BaseMapLayer { ... }
class BaseMapWithRoom extends BaseMapLayer { ... }
class BaseMapWithRegion extends BaseMapLayer { ... }
class BaseMapWithRoomAndRegion extends BaseMapLayer { ... }
// adding a new layer type = doubling subclasses again
```

This is exactly the *"explosion of subclasses"* problem shown in Renz SE Lecture 5, slides 58–59. The lab sheet names this case directly:
> *"A good example in the app is that user can decorate the map with user-defined regions for UC RegionCleaning and room selection for UC RoomCleaning."*

### Solution

`IMapLayer` is the component interface. `BaseMapLayer` is the concrete base. `RoomSelectionDecorator` and `RegionDecorator` wrap any `IMapLayer` and add their own rendering on top. Decorators stack freely — following the Starbuzz `IBeverage` example from the lecture.

### Varying Aspect

**What additional layers appear on the map may change** — room highlights, region boundaries, floor property indicators can all be independently added or removed at runtime without changing `BaseMapLayer`.

### Structure

```
«interface»
IMapLayer
+ render() : String
+ getDescription() : String
        ↑ implements
BaseMapLayer                MapLayerDecorator (abstract)
                            - wrappedLayer: IMapLayer
                                    ↑ extends
                            RoomSelectionDecorator
                            RegionDecorator
```

### Classes

- **`IMapLayer`** — component interface (equivalent to `IBeverage` in Starbuzz example)
- **`BaseMapLayer`** — concrete component — renders base SLAM map with robot position
- **`MapLayerDecorator`** — abstract decorator — wraps an `IMapLayer`
- **`RoomSelectionDecorator`** — adds room highlight for UC-09
- **`RegionDecorator`** — adds region boundary for UC-10

### Application to UC Cluster

- **UC-09 StartRoomMode**: `AppController.onRoomModeSelected()` wraps `BaseMapLayer` with `RoomSelectionDecorator` → room highlight added without touching base map
- **UC-10 DefineCleaningRegion**: `AppController.onRegionDefined()` wraps active layer with `RegionDecorator` → region boundary drawn on top
- **Stacking**: Both can be applied simultaneously — `BaseMapLayer → RoomSelectionDecorator → RegionDecorator` — demonstrated in `UCClusterDemonstrator.main()`

### Consequences

| | |
|---|---|
| **Pro** | Any combination of map layers achievable by chaining decorators — no subclass explosion |
| **Pro** | Layers can be added and removed at runtime independently |
| **Pro** | Each decorator is independently testable |
| **Con** | Deep decorator chains can become hard to inspect — manageable here with at most 3 layers |

---

## Pattern 3 — Singleton

### GoF Varying Aspect

> *"Ensures a class has only one instance and provides a global point of access to it."*
> — GoF, Singleton (127), cited in Renz SE Lecture 6

### Problem (without the pattern)

Without Singleton, multiple `AppController` instances could be created:

```java
// Multiple instances — bad design
AppController ac1 = new AppController(...);
AppController ac2 = new AppController(...);
// Both send commands, both receive callbacks
// Two separate command queues, two separate status loops
// App state becomes inconsistent
```

`AppController` is the central coordinator — if two exist they would both relay commands to the robot, both receive status callbacks, and both update the map independently, causing duplicated output and inconsistent state.

### Solution

`AppController` has a private constructor and a static `synchronized getInstance()` method. Only one instance is ever created — all calls to `getInstance()` return the same object.

### Varying Aspect

**Instantiation control** — the class controls its own creation, ensuring uniqueness regardless of how many times `getInstance()` is called from anywhere in the system.

### Structure

```
AppController
- static uniqueInstance: AppController  ← null until first call
- AppController() [private]             ← prevents direct instantiation
+ static synchronized getInstance() : AppController
```

### Application to UC Cluster

- All UCs (UC-04 through UC-14) are coordinated through the single `AppController` instance
- `UCClusterDemonstrator.main()` proves singleton behaviour:
  ```java
  AppController ac1 = AppController.getInstance();
  AppController ac2 = AppController.getInstance();
  System.out.println(ac1 == ac2); // prints: true
  ```

### Consequences

| | |
|---|---|
| **Pro** | Guarantees exactly one coordinator — consistent state across all UC flows |
| **Pro** | Global access point — any class can call `AppController.getInstance()` |
| **Con** | Harder to unit test in isolation — singleton state persists between tests |
| **Con** | `synchronized` adds slight overhead on every call — acceptable for this demonstrator |

---

## Combined UC Flow — All Three Patterns Together

UC-04 StartAutoMode → UC-08 ViewLiveMap → UC-09 StartRoomMode shows all three patterns collaborating:

```
[User taps Start]
        |
        ▼
CommandInput.onStartCommand()
        |
        ▼
AppController.getInstance()              ← SINGLETON — one coordinator
.onStartCommand()
        |
        ▼
CommandSender.sendCommand("start_auto")
        |
        ▼
[Robot starts — sends status every ≤5s]
        |
        ▼
StatusReceiver.pushStatusUpdate()
        |
        ▼
RobotStatus.update()
        |
        ▼
RobotStatus.notifyObservers()            ← OBSERVER — automatic notification
   _____|_____________________
   |                         |
MapScreen.update()    NotificationHandler.update()
(display refreshed)   (checks DOCKED/ERROR state)

[User selects room on map — UC-09]
        |
        ▼
AppController.getInstance()              ← SINGLETON
.onRoomModeSelected("r1")
        |
        ▼
IMapLayer base = new BaseMapLayer(...)
IMapLayer decorated =
  new RoomSelectionDecorator(base, room) ← DECORATOR
decorated.render()
→ "BASE_MAP[...] + ROOM_HIGHLIGHT[Living Room]"
```

---

## Design Decisions

| Decision | Pattern | Reasoning |
|----------|---------|-----------|
| `RobotStatus` is the observable subject, not `StatusReceiver` | Observer | RobotStatus holds the state — it is the natural subject. StatusReceiver is just the data parser that calls `update()` on it |
| `MapScreen` and `NotificationHandler` are observers | Observer | Both react to robot status changes — display updates and notification checks. Delegation to experts: each handles its own reaction |
| Decorator wraps `IMapLayer` interface, not `MapRenderer` class | Decorator | Following the Starbuzz `IBeverage` example from lecture — wrap the interface not the concrete class, for maximum flexibility |
| `AppController` is Singleton, not `MapScreen` | Singleton | Lab sheet mentions Display as example but AppController is more critical — one coordinator is essential for correct state management across all UCs |
| Thread-safe Singleton using `synchronized` | Singleton | Safer than classic non-synchronized version — prevents two instances being created in concurrent scenarios |

---

## Updated Class Structure

```
App/Lab4_Nooshin/
├── Lab4_Report_TeamA.md
└── class_model/
    ├── .gitignore                      ← *.class, *.ctxt
    │
    ├── — Observer Pattern (new) —
    ├── IRobotStatusObserver.java
    ├── IRobotStatusObservable.java
    ├── RobotStatus.java                ← updated: implements IRobotStatusObservable
    ├── MapScreen.java                  ← updated: implements IRobotStatusObserver
    ├── NotificationHandler.java        ← updated: implements IRobotStatusObserver
    │
    ├── — Decorator Pattern (new) —
    ├── IMapLayer.java
    ├── BaseMapLayer.java
    ├── MapLayerDecorator.java
    ├── RoomSelectionDecorator.java     ← UC-09
    ├── RegionDecorator.java            ← UC-10
    │
    ├── — Singleton Pattern (updated) —
    ├── AppController.java              ← updated: getInstance(), private constructor
    │
    ├── — Unchanged from Lab 3 —
    ├── CommandInput.java
    ├── CommandSender.java
    ├── StatusReceiver.java
    ├── MapRenderer.java
    ├── SlamMap.java
    ├── RoomSegment.java
    ├── CleaningRegion.java
    ├── VoiceCommandStatus.java
    ├── Notification.java
    │
    └── UCClusterDemonstrator.java      ← updated: demonstrates all 3 patterns
```

---

## Appendix — Prompt Report

As required by lab regulations, all AI-assisted content is listed below.

| # | Prompt Summary | Tool | Input Reference |
|---|---------------|------|-----------------|
| 1 | "Identify three suitable design patterns for the robot app UC cluster — one from each group (Observer, Strategy/Decorator/Command, Factory/Singleton)" | Claude (claude.ai) | SE_Lab3-4_Renz.pdf — p.2 Lab 4 pattern list; SE_05_Renz_DesignPatterns_1.pdf; SE_06_Renz_DesignPatterns_2.pdf |
| 2 | "Generate Observer pattern implementation: IRobotStatusObserver, IRobotStatusObservable, updated RobotStatus, MapScreen, NotificationHandler" | Claude (claude.ai) | SE_05_Renz_DesignPatterns_1.pdf — Observer section; CodeExamples_DesignPatterns1b/Observer_Demo_App/ |
| 3 | "Generate Decorator pattern implementation: IMapLayer, BaseMapLayer, MapLayerDecorator, RoomSelectionDecorator, RegionDecorator" | Claude (claude.ai) | SE_05_Renz_DesignPatterns_1.pdf — Decorator section; CodeExamples_DesignPatterns1b/Starbuzz_Decorator_Interface/ |
| 4 | "Generate Singleton pattern for AppController with private constructor and synchronized getInstance()" | Claude (claude.ai) | SE_06_Renz_DesignPatterns_2.pdf — Singleton section; CodeExamples_DesignPatterns2/singleton/classic/ |
| 5 | "Generate updated UCClusterDemonstrator main() showing all three patterns working together" | Claude (claude.ai) | SE_Lab3-4_Renz.pdf — p.2 Lab 4 demonstrator conditions |
| 6 | "Add GoF varying aspect quotes, without-pattern problem sections, consequences tables, and combined UC flow to report" | Claude (claude.ai) | SE_05_Renz_DesignPatterns_1.pdf slide 14; SE_06_Renz_DesignPatterns_2.pdf |
