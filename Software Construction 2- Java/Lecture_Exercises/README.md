# Software Construction 2 – Lecture Exercises

Small programs from the lectures and exercise sessions.

| Folder | What it is | Concept |
|---|---|---|
| [HelloWorld](HelloWorld/) | Console "Hello World" | First Java program in Eclipse |
| [HelloWorldGUI](HelloWorldGUI/) | A Swing window that asks for a name and shows a welcome message | `JFrame`, text field, button, event listener |
| [ATranslator](ATranslator/) | Text converters (upper case, lower case, word replacement, a small English → Persian word-by-word translator) on a shared base class | **Template Method**: `TextConverter.run()` fixes the steps, subclasses only implement `process()` |
| [CarsEquipment_Decorator](CarsEquipment_Decorator/) | Car models with optional air conditioning, navigation and leather seats; description and price add up through the wrappers | **Decorator** pattern |
| [SimulateSteps_Polymorphism](SimulateSteps_Polymorphism/) | A dog and a pedestrian walking to a target; each moves at its own speed, and the shared base class counts the steps | Abstract classes and polymorphism |
| [StroopGame](StroopGame/) | A Stroop-effect game: a colour word is shown in a different ink colour, and you have to click the word, not the colour you see | Swing GUI, random choice, game logic |

Run any of them with:

```bash
javac -d out $(find src -name '*.java' ! -name module-info.java)
java -cp out <package>.<MainClass>
```
