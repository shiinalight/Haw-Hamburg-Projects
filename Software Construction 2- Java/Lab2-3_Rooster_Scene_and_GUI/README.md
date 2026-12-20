# Labs 2 and 3 – Rooster Scene and GUI

The final version of my rooster for *Software Construction 2 (SOL2/PRP2)* at HAW Hamburg. It covers Lab 2 (a scene of many objects, inheritance, interfaces, random variation) and Lab 3 (a Swing GUI that changes the scene).

## Design

```text
Animal ──► Bird ──► Rooster ──implements──► LocatedRectangle
                       │
                       ├── Head ── Comb, Eye, BeakTop, BeakBottom   (Beak ──► BeakTop / BeakBottom)
                       ├── Body, Wing, TailFeathers
                       └── LeftLeg, RightLeg ── Claws              (Leg ──► LeftLeg / RightLeg)

All parts extend BodyPart.

TestDrawingTool ──► DrawingTool (JFrame, ActionListener)
                       ├── Buttons      (control panel)
                       └── DrawingArea (JPanel) ──► Scene ──► ArrayList<Rooster>
```

| Class | Job |
|---|---|
| `Animal`, `Bird`, `Rooster` | Inheritance chain for the domain object; `Rooster` holds and draws all its parts |
| `BodyPart` and its subclasses | One class per part, each with its own `drawAt(left, bottom)` |
| `LocatedRectangle` | Interface from the lab: position, size and an `intersects` check on bounding rectangles |
| `Scene` | Holds the roosters in an `ArrayList`, gives each a random size and position, and re-tries placement until no two roosters overlap |
| `Buttons` | The control panel: *Randomize Roosters*, *Toggle Combs*, *Randomize Colors* |
| `DrawingTool` | The window; `actionPerformed` calls setters on the `Scene` and repaints |
| `DrawingArea` | The drawing panel; stores the `Scene` and offers a getter for it |

## What it taught me

- Building an inheritance hierarchy at least three levels deep and keeping classes similar in size
- Aggregation (`Scene` → roosters) vs. composition (rooster → its parts)
- Using an interface to detect overlapping objects
- Swing event handling: GUI action → setter on the domain → `repaint()`

## Run

```bash
javac -d out src/*/*.java
java -cp out drawingTool.TestDrawingTool
```

**Author:** Nooshin Pourkamali · **Course:** Software Construction 2 (SOL2/PRP2), Prof. Dr. B. Gottfried, HAW Hamburg
