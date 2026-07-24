# SE Lab 6 - MOM-Distributed UC-Cluster Demonstrator (Nooshin Version)

> **Author:** Nooshin Pourkamali (@Npourkama)
> **Topic:** Robot App - Migration of Nooshin Lab 5 RMI demonstrator to MOM/JMS (Apache ActiveMQ 5.18.6)

---

## 1. Implementation Scope

This Lab 6 implementation is based only on the Nooshin track:

- `App/Lab3`
- `App/Lab4_Nooshin`
- `App/Lab5_Nooshin`

Consistency chain used for design decisions and runtime integration:

- `Lab4_Nooshin` pattern baseline
- `Lab5_Nooshin` distributed extension of that baseline
- `Lab6_Nooshin` JMS extension built on top of `Lab5_Nooshin`

No implementation content from `Lab6Danny` is used in this folder.

Lab 6 preserves the same UC cluster and architecture from prior labs, while replacing Lab 5 RMI transport with JMS/MOM.

---

## 2. Conceptual Understanding

### What is the role of the message queue in MOM?

The message queue is the broker-managed intermediary between sender and receiver. Instead of direct remote method execution (RMI stub invocation), the sender publishes a message to a named queue and the receiver consumes it asynchronously.

Key effects in this demonstrator:

- **Temporal decoupling:** sender and receiver do not need to run in lock-step.
- **Spatial decoupling:** sender only needs queue names, not remote object references.
- **Buffering/load smoothing:** broker can retain messages until consumers process them.

Here, the App sends requests to `RobotQueue`; the Robot-side responder sends status callbacks to a client-specific callback queue.

### Why is JMS design similar to the RMI design?

The logical boundary is unchanged: the App still sends commands, the Robot still owns authoritative state, and the App still receives updates.

Unchanged:

- Client-server responsibility split
- Contract-level operations (`executeCommand`, `getStatus`, observer registration)
- Serializable DTO status snapshot concept (same role across labs)
- Observer update flow for UC-08/UC-13/UC-14

Changed:

- RMI method dispatch -> JMS selector dispatch by `method` property
- Remote callback object references -> callback queue names
- Generated RMI stub proxy -> explicit proxy class `client.Caller`
- DTO `mode` type is upgraded from Lab5 `String` to Lab6 `RobotMode` enum for stronger type safety
- DTO adds `notificationMessage` in Lab6 so UC-14 notification text can be carried explicitly on JMS status updates

### Two MOM services: which matches our calls?

- **Point-to-point (Queue):** best for `EXECUTE_COMMAND`, `GET_STATUS`, `ADD_OBSERVER`, `REMOVE_OBSERVER` because exactly one Robot responder should process each request.
- **Publish-subscribe (Topic):** would fit multi-subscriber status fan-out.

This implementation uses queues only, because one App and one Robot side are demonstrated.

---

## 3. Technical Understanding of JMS in This Lab

### Why interfaces do not extend `Remote`

In RMI, contracts are executed remotely by JVM runtime, so interfaces extend `java.rmi.Remote` and methods throw `RemoteException`.

In JMS, contracts are not invoked directly over JVM remoting; they are implemented by sending/receiving messages. Therefore `common.IRobotStatusObservable` and `common.IRobotStatusObserver` are plain Java interfaces.

### `javax.jms` has mostly interfaces - why that is enough

`javax.jms` defines standard API contracts (`Connection`, `Session`, `Queue`, `MessageProducer`, `MessageConsumer`). ActiveMQ provides concrete implementations.

From `server.Responder` flow:

1. `ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(BROKER_URL);`
2. `Connection connection = factory.createConnection();`
3. `Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);`
4. `Queue queue = session.createQueue("RobotQueue");`
5. `MessageConsumer consumer = session.createConsumer(queue, selector);`

### JMS client/server meaning and startup order

At JMS layer, both App and Robot programs are broker clients; at application layer, Robot is the server role and App is the client role.

Startup order:

1. Start ActiveMQ broker
2. Start `server.Responder`
3. Start `client.Caller`

### How to inspect sending and delivery in the message queue

Use the ActiveMQ admin console:

- URL: `http://localhost:8161/admin`
- Default login (unless changed): `admin` / `admin`

How it is used in this project:

1. Open **Queues** page in the console.
2. Check `RobotQueue` for command/request traffic (`EXECUTE_COMMAND`, `GET_STATUS`, observer registration).
3. Check `AppCallbackQueue-<id>` for pushed `STATUS_UPDATE` callbacks.
4. Use **Browse** on each queue to inspect message headers/properties, including `method` and `JMSCorrelationID`.

This is the concrete way to verify enqueue/dequeue and delivery behavior during runtime demonstration.

### Why `MessageKeys` is part of the contract

RMI dispatches by method name in generated stubs.
JMS needs explicit wire-level keys shared by sender and receiver.

`common.MessageKeys` defines:

- `EXECUTE_COMMAND`
- `GET_STATUS`
- `STATUS_UPDATE`
- `ADD_OBSERVER`
- `REMOVE_OBSERVER`

These are transmitted as JMS property `method`, and `Responder` routes via selectors:

```java
String selector = "method = '" + key.name() + "'";
```

### Selector mechanism in `Responder`

`Responder.registerConsumer(...)` creates one consumer per operation key. The broker delivers a message to that consumer only when the selector expression matches the message property. This is the JMS equivalent of remote method dispatch.

### What lambda expressions in listeners define

`consumer.setMessageListener(msg -> { ... })` provides the implementation of `MessageListener.onMessage(Message)`.

This means message handling is asynchronous and event-driven: once started, `Responder` keeps processing incoming messages without a blocking request loop in application code.

### Why `RobotStatusDTO` is in `serobjs`

The DTO is serialized through `ObjectMessage`. The connection factory allowlist is configured with trusted packages:

```java
factory.setTrustedPackages(Arrays.asList("serobjs", "common"));
```

Placing DTO classes in `serobjs` keeps transport objects clearly separated from control classes and aligns with trusted-deserialization configuration.

If `serobjs` is removed from trusted packages while sending `RobotStatusDTO` as `ObjectMessage`, ActiveMQ blocks deserialization and throws a trusted-class security error (commonly `ActiveMQSecurityException` / "is not trusted"). In practice, callback/status delivery fails at receive time.

### How `Caller` supports selector dispatch

`Caller` sets operation metadata on outbound messages:

```java
message.setStringProperty("method", MessageKeys.EXECUTE_COMMAND.name());
```

For synchronous `getStatus()`, `Caller` also sets:

- `replyQueue` (where responder should send result)
- `JMSCorrelationID` (for response matching)

### Why `Caller` exists as explicit proxy in Lab 6

In Lab 5, RMI proxy behavior was in runtime-generated stubs.
In Lab 6, this proxy logic is explicit in `client.Caller`, which implements `IRobotStatusObservable` and manually performs message construction/transmission.

Corresponding class in RMI-Laborkurs context:

- The application-side role was represented by the Lab 5 client program (`AppClient`) using an `IRobotStatusObservable` reference.
- The true remote proxy was the runtime-generated RMI stub, which is usually not explicit in source code.

How to make the hidden RMI stub visible:

- Export and/or obtain the remote reference in code, then print the runtime class:
  - `System.out.println(robotRef.getClass().getName());`
- This reveals proxy/stub class names such as dynamic proxy types (`$Proxy...`).

### Difference between receiving in JMS-Eliza and JMS-Laborkurs style

| Aspect             | JMS-Eliza style                            | JMS-Laborkurs style (this Lab 6)                               |
| ------------------ | ------------------------------------------ | -------------------------------------------------------------- |
| Primary pattern    | Request-response conversation loop         | Operation-keyed consumer dispatch + callback updates           |
| Reception model    | Often tighter request/response turn-taking | Asynchronous event listeners per operation (`method` selector) |
| Observer-like push | Usually not central                        | Central: `STATUS_UPDATE` pushed to callback queue              |
| Queue usage        | Conversation-oriented flow                 | Explicit C-S contract flow (`RobotQueue` + callback queue)     |

### Why there is only a client-side Caller and server-side Responder

This demonstrator models one App endpoint and one Robot endpoint:

- `Caller` is the App-side explicit proxy that initiates requests.
- `Responder` is the Robot-side handler that executes requests and pushes updates.

No additional caller/responder pair is needed unless the system includes multiple independent apps or multiple robot services.

---

## 4. MOM-Based C-S Design in This Demonstrator

### Client and server responsibility

| Side                         | Role   | Reason                                                     |
| ---------------------------- | ------ | ---------------------------------------------------------- |
| Robot Firmware (`Responder`) | Server | Holds authoritative robot state and executes commands      |
| App (`Caller`)               | Client | Sends commands/requests and presents pushed status updates |

### UC mapping

| UC                           | Implementation point                                         | Side             |
| ---------------------------- | ------------------------------------------------------------ | ---------------- |
| UC-04 StartAutoMode          | `Responder.executeCommand("start_auto")`                     | Server           |
| UC-05 PauseOperation         | `Responder.executeCommand("pause")`                          | Server           |
| UC-06 ResumeOperation        | `Responder.executeCommand("resume")`                         | Server           |
| UC-07 ReturnToHome           | `Responder.executeCommand("return_home")`                    | Server           |
| UC-08 ViewLiveMap            | `MapScreenClient.update(RobotStatusDTO)` on callbacks        | Client           |
| UC-13 ViewVoiceCommandStatus | `Responder.onVoiceCommandExecuted(...)` pushes status        | Server -> Client |
| UC-14 ReceiveNotification    | `NotificationHandlerClient.update(...)` reacts to note field | Client           |

### Contract classes used

- `common.IRobotStatusObservable`
- `common.IRobotStatusObserver`
- `common.MessageKeys`
- `serobjs.RobotStatusDTO`

### DTO class with instance variables (object properties)

DTO class used: `serobjs.RobotStatusDTO`

| Instance variable     | Type        |
| --------------------- | ----------- |
| `mode`                | `RobotMode` |
| `batteryLevel`        | `int`       |
| `positionX`           | `double`    |
| `positionY`           | `double`    |
| `activeError`         | `String`    |
| `lastVoiceCommand`    | `String`    |
| `lastVoiceTimestamp`  | `String`    |
| `notificationMessage` | `String`    |

### Caller/Responder per interface mapping

| Interface                | Client-side class(es)                                                            | Server-side class(es)                                              | How used                                                                    |
| ------------------------ | -------------------------------------------------------------------------------- | ------------------------------------------------------------------ | --------------------------------------------------------------------------- |
| `IRobotStatusObservable` | `client.Caller` (explicit proxy implementation)                                  | `server.Responder` (service-side implementation)                   | App issues commands/queries; robot executes and responds                    |
| `IRobotStatusObserver`   | `client.MapScreenClient`, `client.NotificationHandlerClient` (observer handlers) | `server.Responder` (subject role via callback queue notifications) | Robot pushes status updates; client observers consume via `Caller` listener |

### BlueJ color-coded class diagram instruction

For the Lab 6 BlueJ class diagram layout:

- Left side: server classes (e.g., `Responder`) in blue
- Middle: common contract classes (`IRobotStatusObservable`, `IRobotStatusObserver`, `MessageKeys`) in yellow
- Right side: client classes (`Caller`, `MapScreenClient`, `NotificationHandlerClient`) in green
- DTO class (`RobotStatusDTO` in `serobjs`) in orange

This color grouping makes C-S responsibility boundaries and shared contract classes immediately visible.

### Message flow

1. `Caller` sends request message to `RobotQueue`.
2. `Responder` receives with selector matching `method`.
3. `Responder` updates robot state or returns status.
4. `Responder` sends `RobotStatusDTO` to callback queue.
5. `Caller` listener routes updates to local observers (`MapScreenClient`, `NotificationHandlerClient`).

### Requirement: one call causes state change on both sides

Example with `start`:

- App side state changes because observers receive and store/display a new snapshot.
- Robot side state changes in `Responder` (`mode`, `batteryLevel`, `positionX`, `positionY`).

One client command therefore causes state changes in both JVMs.

---

## 5. Continuity With Earlier Labs

### Observer continuity

- Lab 4: local observer update
- Lab 5: RMI callback update
- Lab 6: callback queue update

The transport changed, but observer semantics stayed the same.

### Decorator and Singleton continuity

In Lab6_Nooshin runtime, the app path now integrates the same Lab4 pattern roles directly:

- Singleton: `client.AppController.getInstance()` as the single app coordinator
- Decorator: `client.BaseMapLayer` plus `client.RoomSelectionDecorator` and `client.RegionDecorator`

The `class_model/` subtree is still preserved for the standalone Lab4-style demonstrator, but pattern behavior is no longer only isolated there.

### Architectural continuity

The Lab 5 separation is retained:

- `common/` shared contract
- `server/` Robot-side logic
- `client/` App-side logic
- `serobjs/` serialized transport objects

---

## 6. Complexity Requirements Coverage

| Requirement                       | Evidence in this folder                                                              |
| --------------------------------- | ------------------------------------------------------------------------------------ |
| At least two interfaces + one DTO | `IRobotStatusObservable`, `IRobotStatusObserver`, `RobotStatusDTO`                   |
| Distributed communication         | JMS queue-based App->Robot and Robot->App callback messaging                         |
| State change on both sides        | `executeCommand` mutates Robot state and callback mutates App-visible observer state |
| Continuity with previous labs     | Preserved contracts/observer flow plus integrated Singleton+Decorator runtime path   |
| Explicit proxy class              | `client.Caller` (manual proxy replacing hidden RMI stub behavior)                    |

---

## 7. Build and Run Guide (Professor-Facing)

Environment target:

- ActiveMQ 5.18.6
- `javax.jms` imports

Recommended build:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./build_all.sh
```

Start broker:

```bash
/opt/homebrew/opt/activemq/bin/activemq console
```

Start server:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_server.sh
```

Start client:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_client.sh
```

Test commands in client terminal:

```text
start
status
pause
resume
home
room r1
region
clear
help
quit
```

Expected outcomes:

- server reports listening on `RobotQueue`
- client receives `STATUS_UPDATE` snapshots
- voice-command status update is pushed asynchronously
- `home` leads to completion notification (UC-14)
- app map rendering runs through `AppController` with optional decorator overlays
  (`RoomSelectionDecorator` / `RegionDecorator`) applied by command input

Important reproducibility note:

- scripts expect `App/Lab6_Nooshin/lib/activemq-all-5.18.6.jar`
- jar is not committed here; place it locally or set `ACTIVEMQ_JAR=/absolute/path/to/activemq-all-5.18.6.jar`

---

## 8. Folder Structure

```text
App/Lab6_Nooshin/
├── Lab6_Report_Nooshin.md
├── README.md
├── class_model/
│   ├── README.md
│   ├── lab6_jms_class_model.puml
│   └── ... carried-forward Nooshin model classes
├── common/
│   ├── IRobotStatusObservable.java
│   ├── IRobotStatusObserver.java
│   └── MessageKeys.java
├── serobjs/
│   └── RobotStatusDTO.java
├── server/
│   └── Responder.java
└── client/
  ├── AppController.java
  ├── CommandInput.java
  ├── IMapLayer.java
  ├── BaseMapLayer.java
  ├── MapLayerDecorator.java
  ├── RoomSelectionDecorator.java
  ├── RegionDecorator.java
  ├── RoomSegment.java
  ├── CleaningRegion.java
    ├── Caller.java
    ├── MapScreenClient.java
    └── NotificationHandlerClient.java
```

---

## Appendix - Prompt Report

| #   | Prompt Summary                                                                                  | Tool / Source Type                     | Input Reference                                                         |
| --- | ----------------------------------------------------------------------------------------------- | -------------------------------------- | ----------------------------------------------------------------------- |
| 1   | Reuse Nooshin Lab 5 distributed baseline and keep same UC cluster                               | Workspace source review                | `App/Lab5_Nooshin`                                                      |
| 2   | Preserve Nooshin Lab 4 design continuity while replacing transport with JMS                     | Workspace source review                | `App/Lab4_Nooshin/class_model`                                          |
| 3   | Implement explicit JMS proxy (`Caller`) and responder (`Responder`) with callback queue updates | Code implementation + local validation | `App/Lab6_Nooshin/client`, `server`, `common`, `serobjs`                |
| 4   | Align implementation and scripts to ActiveMQ 5.18.6 / `javax.jms`                               | Local runtime/build validation         | `build_all.sh`, `run_server.sh`, `run_client.sh`                        |
| 5   | Produce submission-oriented report and README scoped only to Lab6_Nooshin                       | Documentation refinement               | `App/Lab6_Nooshin/Lab6_Report_Nooshin.md`, `App/Lab6_Nooshin/README.md` |
