# Lab 1 – Create a Model: the Rooster

The first version of my rooster. The task was to describe an animal with at least ten parts, draw a UML class diagram, and give every part its own class with only its properties, a constructor and a `drawAt(int left, int bottom)` method.

| Class | Part |
|---|---|
| `Rooster` | The whole animal; calls `drawAt` of all its parts |
| `Head`, `Comb`, `Eye`, `BeakTop`, `BeakBottom` | Head and its details |
| `Body`, `Wing`, `TailFeathers` | Body |
| `Legs`, `Claws` | Legs and feet |
| `PolygonShape` | Helper for drawing polygon-based parts |
| `DrawingArea`, `TestDrawingTool` | Window and panel that create the rooster in `paintComponent` |

**What it taught me:** composing a drawing out of small classes, placing parts relative to one anchor point, and drawing polygons with `java.awt.Graphics`.

```bash
javac -d out src/drawingTool/*.java
java -cp out drawingTool.TestDrawingTool
```
