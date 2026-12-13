package lab3;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Node subclass which wraps one data item from the test data.
 * Public methods: getName, toString.
 */
public class DataNode extends Node {

    private String name;

    public DataNode(int key, String name) {     // Constructor
        super(key);                             // Calls constructor of parent class Node
        this.name = name;                       // Stores text value
    }

    public String getName() {                  // Returns node name
        return name;
    }

    @Override
    public String toString() {
        return getKey() + " - " + name;      // Uses inherited getKey() from Node
    }
}