# SE Lab 5 – RMI-Distributed UC-Cluster Demonstrator (Team A — Robot App)

> **Authors:** Nooshin Pourkamali (@Npourkama), Danny Gouda (@DannyG32)
> **Topic:** Robot App (Team A) — Client-Server distribution of the Lab 4 UC cluster

---

## 1. Conceptual Understanding

### Why do C-S contracts of distributed systems define interfaces and DTO classes?

A distributed system splits one logical program across two JVMs (potentially two machines) that do not share memory. The only thing the two sides can agree on in advance is a **contract**: a fixed, named set of operations and the data shapes that flow through them.

- **Interfaces** define *what can be called remotely* — the method signatures, names, and exceptions — without committing to *how* it is implemented on either side. This is exactly the separation the lecture draws between a "remote interface" and its implementation class (SE_08, slide ~28): *"A remote interface is a normal Java interface, which must extend the marker interface `java.rmi.Remote`."* The client only ever depends on the interface, never the server's concrete class.
- **DTO classes** define *what data looks like when it crosses the wire*. They contain no behaviour worth calling remotely — only state — so they are marked `Serializable` and copied by value into the caller's JVM (SE_08, slide ~48: *"The Java serializer maintains referential integrity of the serialized objects"*).

Without this split, client and server code would be tightly coupled to each other's concrete classes, and any internal change on one side (e.g. how `RobotStatusServer` stores its battery field) would force a rebuild of the other side. The interface+DTO contract is what makes the two sides independently deployable.

### What is the role of the interfaces and of the classes in the contract of a distributed object system (procedural RMI and message-based)?

| | RMI (procedural) | JMS (message-based) |
|---|---|---|
| **Interface's role** | Declares which methods can be *invoked remotely*; extends `java.rmi.Remote`; every method `throws RemoteException`. Implemented by the object hosted on the server (e.g. `RobotStatusServer implements IRobotStatusObservable`) and, for callbacks, also by client-side objects (`MapScreenClient implements IRobotStatusObserver`). | Declares the same *logical* operations, but is **not** `Remote` — see `LaborkursInterface` in the JMS example, a plain interface with no `extends Remote`. The interface only documents the contract for humans/callers; the actual transport uses `MessageKeys` (an enum of method names) as JMS message selectors, not a real interface dispatch. |
| **Classes' role** | Concrete classes implement the interface and are turned into network-addressable objects by extending `UnicastRemoteObject` (server: `RobotStatusServer`; client callback objects: `MapScreenClient`, `NotificationHandlerClient`). The RMI runtime generates stubs/proxies for these automatically. | Concrete classes (`Caller`, `Responder`) wrap a `Connection`/`Session`/`MessageProducer`/`MessageConsumer` and *manually* implement the interface's methods by sending/receiving JMS `Message` objects tagged with the right `MessageKeys` value, instead of using language-level method dispatch. |
| **DTO's role** | Passed directly as a method argument/return value (`Student s`, `RobotStatusDTO status`); RMI serializes it transparently. | Wrapped in an `ObjectMessage` (`session.createObjectMessage(student)`); the same `Serializable` class is reused, but it now travels inside a JMS envelope together with routing metadata (`MessageKeys`, correlation ID). |

The key conceptual difference: RMI interfaces are *executable contracts* (the JVM enforces them via stub/skeleton generation), while in JMS the interface is a *documentation/typing convenience* — the real protocol lives in the message selector strings (`MessageKeys`), which is why Lab 6 keeps asking "why is Class-Design very similar... what is identical, what differs."

---

## 2. Design of Our C-S Demonstrator

### Client or Server role and why

| | Role | Reasoning |
|---|---|---|
| **Robot Firmware (Team B)** | **Server** | Hosts the one authoritative `RobotStatusServer` object holding battery/position/mode/voice-command state. Lab 1-2 sheet: *"the robot can work without an app running and even without WIFI"* — i.e. the robot's state exists and evolves independently of any client connecting to it, which is the defining trait of a server resource. It is also the side that *pushes* status (Lab 1-2: *"current status... shall be sent to the app via the cloud"*), matching the server→client notify direction of our Observer pattern. |
| **App (Team A)** | **Client** | Looks up the robot's remote object in the registry (UC-03 DiscoverRobot becomes, technically, `registry.lookup`), issues commands (UC-04/05/06/07/09/10), and displays whatever the server pushes back (UC-08/13/14). The App never has an independent existence for the robot's state — it is a *view + controller* over server-held data, the classic client role. |

### UC functionality mapped to each side

| UC | Functionality | Hosted as |
|----|---------------|-----------|
| UC-04 StartAutoMode, UC-05 Pause, UC-06 Resume, UC-07 ReturnToHome | `executeCommand(String)` remote method, **called by client, executed on server** | Method on `IRobotStatusObservable` / `RobotStatusServer` |
| UC-08 ViewLiveMap | Server pushes a `RobotStatusDTO` via `update()` callback to `MapScreenClient` | Callback method on `IRobotStatusObserver` / `MapScreenClient` |
| UC-13 ViewVoiceCommandStatus | Server's on-board voice recognition (`onVoiceCommandExecuted`) updates local fields, then pushes the same DTO (now containing `lastVoiceCommand`) — **no cloud, no client involvement in recognition**, exactly as in Lab 2–4 | Local method on `RobotStatusServer`, transported via the existing `update()` callback |
| UC-14 ReceiveNotification | Server state reaching `DOCKED`/error triggers the same push; `NotificationHandlerClient.update()` decides whether to alert | Callback method on `IRobotStatusObserver` / `NotificationHandlerClient` |
| UC-09 StartRoomMode, UC-10 DefineCleaningRegion | Out of this cluster's RMI contract for Lab 5 (kept local/decorator-based on the client, as in Lab 4); only `executeCommand` is exposed remotely for the demonstrator's required complexity | Client-side only (`RoomSelectionDecorator`, `RegionDecorator` unchanged from Lab 4) |

### Fixed objects vs. DTO classes

| Object | Fixed on | Why |
|--------|----------|-----|
| `RobotStatusServer` | **Server**, fixed, single instance bound under `"RobotStatus"` | It *is* the subject of our Observer pattern — must be one unique, addressable, long-lived object, not something copied across the wire |
| `MapScreenClient`, `NotificationHandlerClient` | **Client**, fixed locally, but each is *also* exported as a remote object (`UnicastRemoteObject`) so the server can call back into it | They are stateful, identity-bearing observers — copying them as DTOs would break the Observer pattern's "exactly these objects get notified" semantics |
| `RobotStatusDTO` | **Neither — travels by value** | Pure data snapshot, no identity, no behaviour worth invoking remotely; implements `Serializable` only |

### Interfaces introduced, and class categories (a–d)

Following SE_08/SE_09 lecture color-coding (a. `Remote`, b. `Serializable`, c. `UnicastRemoteObject`, d. exported via `rebind`):

| Class | a. `Remote`? | b. `Serializable`? | c. extends `UnicastRemoteObject`? | d. `rebind`-exported? | Side |
|-------|:---:|:---:|:---:|:---:|------|
| `IRobotStatusObservable` (interface) | ✅ (extends Remote) | — | — | — | common |
| `IRobotStatusObserver` (interface) | ✅ (extends Remote) | — | — | — | common |
| `RobotStatusDTO` | ❌ | ✅ | ❌ | ❌ | common |
| `RobotStatusServer` | ✅ (implements a Remote iface) | ❌ | ✅ | ✅ (`registry.rebind("RobotStatus", ...)`) | server |
| `MapScreenClient` | ✅ (implements a Remote iface) | ❌ | ✅ | ❌ (passed by reference as a method argument to `addObserver`, not separately bound under a name) | client |
| `NotificationHandlerClient` | ✅ | ❌ | ✅ | ❌ (same as above) | client |
| `AppClient` (bootstrapper) | ❌ | ❌ | ❌ | ❌ — it is the *caller*, not a remote object itself | client |
| `RobotServer` (bootstrapper) | ❌ | ❌ | ❌ | ❌ — only calls `LocateRegistry`/`registry.rebind` | server |

This mirrors the lecture exactly: `RobotStatusServer` ↔ `Laborkurs`/`Observable`; `MapScreenClient` ↔ `PrintObserver`; `RobotStatusDTO` ↔ `Student`.

### Color-coded class diagram instruction

Edit the BlueJ class diagram (`Lab5/class_model`) so:
- **Left column** = server-side classes (`RobotServer`, `RobotStatusServer`)
- **Middle column** = common/contract classes (`IRobotStatusObservable`, `IRobotStatusObserver`, `RobotStatusDTO`)
- **Right column** = client-side classes (`AppClient`, `MapScreenClient`, `NotificationHandlerClient`, plus unchanged Lab 4 client-only classes: `CommandInput`, `AppController`, `IMapLayer`, `BaseMapLayer`, decorators, `SlamMap`, `RoomSegment`, `CleaningRegion`, `Notification`, `VoiceCommandStatus` display copy)

Color convention used: server classes shaded one color, client classes another, common/contract classes a third (matching SE_09 slide-set color scheme).

---

## 3. Technical Understanding of Java RMI

### a. `java.rmi.Remote`

A marker interface with no methods of its own (SE_08, slide ~30: *"declares no methods or fields; however, extending it tells the RMI system to treat the interface concerned as a remote interface"*). We declare it on **interfaces only**, never directly on classes:

```java
public interface IRobotStatusObservable extends Remote { ... }
public interface IRobotStatusObserver extends Remote { ... }
```

Both our contract interfaces extend it. A class never writes `extends Remote` directly — it implements a `Remote`-extending interface instead (e.g. `RobotStatusServer implements IRobotStatusObservable`).

### b. `java.io.Serializable`

Used for objects that must be **copied by value** across the wire, not invoked remotely. Our only example: `RobotStatusDTO implements Serializable`. We deliberately give it **no** behaviour worth calling remotely (only `final` fields + a constructor + `toString()`), exactly like `Student implements java.io.Serializable` in the lecture example.

> Lab 6's question about a `serobjs` package: had we needed a *second* DTO referencing other DTOs (e.g. a future `RoomSegmentDTO` list inside `RobotStatusDTO`), the lecture's *referential-integrity* guarantee (SE_08 slide ~49) means Java's serializer would still preserve the object graph correctly across the call — we do not need anything special beyond `Serializable` on each nested DTO.

### c. `java.rmi.server.UnicastRemoteObject`

Extended by every class whose **instances** must be reachable from the other side, on **both** server and client:

- Server: `RobotStatusServer extends UnicastRemoteObject implements IRobotStatusObservable`
- Client: `MapScreenClient extends UnicastRemoteObject implements IRobotStatusObserver` and `NotificationHandlerClient extends UnicastRemoteObject implements IRobotStatusObserver`

The lecture (slide ~32): *"this class includes a constructor that exports the object to the RMI system when it is created... your remote object classes just have to extend it."* This is exactly why our constructors simply call `super()` and declare `throws RemoteException` — exporting happens automatically inside `UnicastRemoteObject`'s own constructor.

This demonstrates that `UnicastRemoteObject` is **not** server-exclusive: any JVM that needs to *receive* remote calls — including a client receiving callbacks — must use it. That is the basis of our whole Observer-over-RMI design.

### d. Exported by calling `rebind`

Only the **server's** top-level, *discoverable-by-name* object is bound into the registry:

```java
Registry registry = LocateRegistry.getRegistry();
RobotStatusServer robot = new RobotStatusServer();
registry.rebind("RobotStatus", robot);
```

`MapScreenClient`/`NotificationHandlerClient` are **not** `rebind`-registered under a logical name. They are still remotely callable (because they extend `UnicastRemoteObject`), but they are handed to the server *by reference*, as an ordinary method argument:

```java
robot.addObserver(this); // 'this' (the client object) passed as a live remote reference
```

This is the precise distinction asked for: `rebind` is for objects that need to be **looked up by name** from anywhere; passing a `UnicastRemoteObject` as a parameter is for objects that only need to be reachable by whoever already holds the reference (here: the server, once it received it as an `addObserver` argument).

### Which methods require `throws RemoteException`?

**Every method declared in a `Remote` interface**, with no exceptions (SE_08 slide ~31): all eight methods across `IRobotStatusObservable` (`addObserver`, `removeObserver`, `getStatus`, `executeCommand`) and `IRobotStatusObserver` (`update`). Local-only helper methods that are *not* part of either remote interface — e.g. `RobotStatusServer.onVoiceCommandExecuted(String)` and `RobotStatusServer.toDTO()`/`notifyObservers()` (private) — do **not** need to declare it, because nothing outside the JVM calls them directly (though `notifyObservers()` itself must still handle `RemoteException` internally, since it calls `obs.update(...)` on remote stubs).

### The role of the registry

The RMI registry (SE_08 slide ~16: *"RMI-registry: a single broker instance on server side"*) is a simple **name service** running on a well-known port (`1099` by default, `Registry.REGISTRY_PORT`). It maps human-readable string keys (`"RobotStatus"`) to remote object stubs. The server calls `rebind` to publish, the client calls `lookup` to retrieve a stub. The registry itself never executes any of our application logic — it is purely a phone book, started once per server JVM via `LocateRegistry.createRegistry(...)`.

**Remark on Singleton (Lab 4 pattern kept):** Lab 4's `AppController.getInstance()` Singleton guaranteed one coordinator *within a single JVM*. In the distributed version, every client that does `registry.lookup("RobotStatus")` receives a stub pointing to the **same** server-side `RobotStatusServer` instance — the lecturer's remark applies literally: *"The proxy object looked-up in the examples is automatically kind of singleton object."* We therefore did not need to re-implement a separate distributed Singleton: the registry + `UnicastRemoteObject` mechanism already gives us exactly one shared server-side instance for free, which is the deeper, system-wide version of what our local Singleton achieved in Lab 4.

---

## 4. Complexity Requirements — How They Are Met

| Requirement | Where satisfied |
|---|---|
| **1. ≥2 interfaces, one per side, ≥1 DTO** | `IRobotStatusObservable` (implemented by Robot/server), `IRobotStatusObserver` (implemented by App/client), `RobotStatusDTO` (transport class, used as both argument-equivalent payload and return value of `getStatus()`/`update()`) |
| **2. Design patterns kept** | Observer pattern (Lab 4) preserved exactly — Subject/Observer roles unchanged, only the transport became RMI. Decorator and Singleton patterns remain intact and unmodified on the client side (`IMapLayer` chain, `AppController.getInstance()`); the lecture's remark confirms the registry mechanism is itself "kind of singleton" for the server object. |
| **3. First RMI triggers state change on both sides** | Client calls `robot.executeCommand("start_auto")` → server's `mode`/`battery`/`position` fields change → server calls back `obs.update(snapshot)` on every registered client observer → `MapScreenClient.currentStatus`/`voiceStatusText` fields change on the client. One client-initiated RMI call causes state changes on **both** JVMs. |

---

## 5. How to Run the Demonstrator

```bash
# Terminal 1 — start the server (Robot Firmware side)
cd Lab5/server
javac -d ../bin -cp ../bin:. ../common/*.java *.java
java -cp ../bin server.RobotServer

# Terminal 2 — start the client (App side)
cd Lab5/client
javac -d ../bin -cp ../bin:. ../common/*.java *.java
java -cp ../bin client.AppClient

# At the AppClient prompt:
start     # UC-04 -> triggers server state change + push to MapScreenClient/NotificationHandlerClient
status    # pull-style getStatus() check
pause     # UC-05
resume    # UC-06
home      # UC-07 -> mode becomes DOCKED -> NotificationHandlerClient fires JOB_COMPLETE
quit
```

Approximately 8 seconds after the server starts, it autonomously simulates an on-board voice command (`onVoiceCommandExecuted("start cleaning")`) — demonstrating UC-13 pushed to the client with no cloud and no client-side involvement in recognition, exactly preserving the unique feature's design from Labs 2–4.

---

## 6. Folder Structure

```
App/Lab5/
├── Lab5_Report_TeamA.md          ← this file
├── common/
│   ├── IRobotStatusObservable.java
│   ├── IRobotStatusObserver.java
│   └── RobotStatusDTO.java
├── server/
│   ├── RobotStatusServer.java
│   └── RobotServer.java          ← main(), registry + rebind
├── client/
│   ├── MapScreenClient.java
│   ├── NotificationHandlerClient.java
│   └── AppClient.java            ← main(), registry lookup
└── class_model/                   ← BlueJ color-coded diagram (server left / client right / common middle)
```

---

## Appendix — Prompt Report

| # | Prompt Summary | Tool | Input Reference |
|---|---------------|------|-----------------|
| 1 | "Explain RMI C-S contract concepts: interfaces vs DTOs, procedural vs message-based" | Claude (claude.ai) | SE_Lab5-6_Renz.pdf p.1-2; SE_08_Renz_DistributedSystems1_RMI.pdf |
| 2 | "Read lecture RMI Laborkurs example (interface, implementation, server, client) and JMS Laborkurs example (Caller/Responder/MessageKeys)" | Claude (claude.ai) | Client-Server-Examples_Renz_German_5-18-6.zip |
| 3 | "Read lecture's distributed Observer pattern example (RMI_ObserverPattern-packages) to keep Lab 4's Observer pattern intact under RMI" | Claude (claude.ai) | Java-RMI_Renz_distributedDesignPatterns.zip |
| 4 | "Design which side (App/Robot) is client vs server based on Lab 1-2 problem description" | Claude (claude.ai) | SE_Lab1-2_Renz.pdf Problem 1 & 2 |
| 5 | "Generate common/server/client RMI classes preserving Lab 4 Observer, Decorator, Singleton patterns" | Claude (claude.ai) | Lab4 class_model (RobotStatus, MapScreen, NotificationHandler, AppController) |
| 6 | "Answer all Lab 5 conceptual and technical understanding questions (a-d class categories, RemoteException, registry role, Singleton remark)" | Claude (claude.ai) | SE_Lab5-6_Renz.pdf p.2 |
