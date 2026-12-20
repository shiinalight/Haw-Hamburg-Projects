package lab3ir;

public class Student {
    private final String name;
    private final int key;

    public Student(String name, int key) {
        this.name = name;
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public int getKey() {
        return key;
    }
}
