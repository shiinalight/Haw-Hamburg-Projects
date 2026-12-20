# Software Construction 2 – Java (SOL2/PRP2)

Java labs and lecture exercises for *Software Construction 2* with Prof. Dr. B. Gottfried, HAW Hamburg, Information Engineering, summer semester 2025.

Across the labs, one domain object – in my case a **rooster** – is modelled, drawn with Java 2D, varied and finally controlled through a Swing GUI. Each stage builds on the previous one, so the folders show how the design grew.

## Labs

| Folder | Lab | What I built | What it taught me |
|---|---|---|---|
| [Lab1_Rooster_Model](Lab1_Rooster_Model/) | Lab 1 – Create a model | A rooster made of 10+ part classes (head, comb, eye, beak, body, wing, tail, legs, claws), each with its own `drawAt(left, bottom)` | Breaking a whole into parts, composition, and drawing polygons with `Graphics` |
| [Lab2_Rooster_Intermediate](Lab2_Rooster_Intermediate/) | Lab 2 – start | The model moved into its own `rooster` package, separate from `drawingTool`, and `Rooster` implementing the `LocatedRectangle` interface | Separating the domain from the application, and programming against an interface |
| [Lab2-3_Rooster_Scene_and_GUI](Lab2-3_Rooster_Scene_and_GUI/) | Labs 2 and 3 – final | An inheritance hierarchy (`Animal → Bird → Rooster`, `BodyPart → Leg → LeftLeg/RightLeg`, `Beak → BeakTop/BeakBottom`), a `Scene` with many randomly sized roosters that don't overlap, and buttons to randomize roosters, colours and combs | Inheritance, aggregation vs. composition, collision checks with bounding rectangles, and Swing event handling with `actionPerformed` |

Lab 4 (Decorator pattern for the rooster) is not in this repository yet.

## Lecture exercises

Smaller programs from the lectures and exercise sessions: see [Lecture_Exercises](Lecture_Exercises/).

## Run

Each folder is a plain Java project:

```bash
javac -d out $(find src -name '*.java' ! -name module-info.java)
java -cp out drawingTool.TestDrawingTool
```
