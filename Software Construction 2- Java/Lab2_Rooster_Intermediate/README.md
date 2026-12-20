# Lab 2 – Intermediate Version

A step between Lab 1 and the final version: the rooster's classes live in their own `rooster` package, separate from the `drawingTool` application classes, and `Rooster` implements the `LocatedRectangle` interface from the lab, so it can report its position and size.

The Scene, the inheritance hierarchy and the GUI came after this; they are in [Lab2-3_Rooster_Scene_and_GUI](../Lab2-3_Rooster_Scene_and_GUI/).

```bash
javac -d out src/*/*.java
java -cp out drawingTool.TestDrawingTool
```
