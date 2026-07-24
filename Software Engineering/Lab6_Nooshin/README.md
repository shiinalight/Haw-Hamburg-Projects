# Lab6_Nooshin - MOM Distributed UC Cluster

This folder contains the Lab 6 implementation built on top of the Nooshin Lab 5 baseline.

## Professor Quick Start

If you only want to verify the project quickly, use these steps:

1. Build everything:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./build_all.sh
```

2. Start the ActiveMQ broker in one terminal:

```bash
/opt/homebrew/opt/activemq/bin/activemq console
```

3. Start the Robot-side server in a second terminal:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_server.sh
```

4. Start the App-side client in a third terminal:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_client.sh
```

5. In the client terminal, type:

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

6. Optional: run the carried-forward design-pattern demonstrator:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_class_model_demo.sh
```

## 1. Scope

Source scope used for this implementation:

- `App/Lab3`
- `App/Lab4_Nooshin`
- `App/Lab5_Nooshin`

## 2. Folder Structure

- `common/` - C-S contract interfaces and `MessageKeys`
- `serobjs/` - serializable DTO package (`RobotStatusDTO`)
- `server/` - `Responder` (Robot firmware side)
- `client/` - `Caller`, `MapScreenClient`, `NotificationHandlerClient` (App side)
- `class_model/` - carried-forward Nooshin pattern model classes and Lab 6 class diagram
- `BlueJ_Screenshots/` - notes for the BlueJ project/package screenshots included as submission evidence

Canonical runtime path for Lab6_Nooshin grading:

- compile/run from this folder (`App/Lab6_Nooshin`) using `build_all.sh`, `run_server.sh`, `run_client.sh`
- `class_model/` is retained as stage-traceability artifact from Lab4_Nooshin lineage, not the primary distributed runtime path

## 3. Prerequisites

- Java installed
- Apache ActiveMQ 5.18.6 client jar available as `App/Lab6_Nooshin/lib/activemq-all-5.18.6.jar`
- ActiveMQ broker running on `tcp://localhost:61616`
- VS Code Java tooling can resolve dependencies through workspace settings in `.vscode/settings.json`

Note: the runtime jar is bundled in `App/Lab6_Nooshin/lib/`, and the scripts use that folder via `lib/*`.

If you want to point the client and server at a different ActiveMQ broker, set `ACTIVEMQ_BROKER_URL`, for example `tcp://192.168.1.50:61616`, before starting either process.

## 4. Compile

Recommended:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./build_all.sh
```

This builds:

- the JMS runtime in `bin/`
- the carried-forward class model in `class_model/bin/`

Manual runtime compile:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
mkdir -p bin
javac -cp .:lib/* -d bin serobjs/*.java common/*.java server/*.java client/*.java
```

Manual class model compile:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/class_model
mkdir -p bin
javac -d bin *.java
```

## 5. Run (ActiveMQ 5.18.6 requirement)

Terminal 1 - start broker:

```bash
/opt/homebrew/opt/activemq/bin/activemq console
```

Terminal 2 - start server:

Recommended:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_server.sh
```

Manual:

```bash
CP="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/bin:/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/lib/*"
java -cp "$CP" server.Responder
```

Terminal 3 - start client:

Recommended:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_client.sh
```

Manual:

```bash
CP="/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/bin:/Users/nooshin/sandbox-lab2/App/Lab6_Nooshin/lib/*"
java -cp "$CP" client.Caller
```

Client commands:

- `start`
- `status`
- `pause`
- `resume`
- `home`
- `room <id>` (apply room decorator layer in app)
- `region` (apply region decorator layer in app)
- `clear` (remove app-side decorators)
- `help`
- `quit`

Expected runtime behavior:

- `run_server.sh` prints that `Responder` is listening on `RobotQueue`
- `run_client.sh` prints the available commands
- `start` updates mode and position in the App output
- `status` prints a pulled `RobotStatusDTO`
- after startup, a simulated UC-13 voice command is pushed automatically
- `home` triggers docking and a completion notification
- map output is rendered through `AppController` (Singleton) using the
  decorator chain `BaseMapLayer -> RoomSelectionDecorator -> RegionDecorator`

Standalone class model demonstrator:

```bash
cd /Users/nooshin/sandbox-lab2/App/Lab6_Nooshin
./run_class_model_demo.sh
```

## 6. Notes

- The code is aligned with ActiveMQ 5.18.6 and `javax.jms` imports.
- Scripts expect the bundled jar in `lib/` and use `lib/*` on the classpath.
- The main Lab6_Nooshin runtime now integrates Lab4 pattern roles in the app path:
  - `client.AppController` as Singleton coordinator
  - map-layer decorators in `client` package for room/region overlays
- The `class_model/` folder keeps the Lab 4/Lab 5 design continuity visible inside Lab 6 without changing the working JMS runtime packages.
- The workspace-level `.vscode/settings.json` points VS Code to the bundled ActiveMQ/JMS jars so editor imports can resolve when they are present.
