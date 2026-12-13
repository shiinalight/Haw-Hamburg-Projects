package lab3;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Base node for the sorted binary tree.
 * Public methods: getKey, getParent, getLeft, getRight, setParent, setLeft, setRight, toString.
 */
public class Node {

    private int key;
    private Node parent;
    private Node left;
    private Node right;

    public Node(int key) {     // Constructor: creates node with a key
        this.key = key;
    }

    public int getKey() {
        return key;
    }

    public Node getParent() {
        return parent;
    }

    public Node getLeft() {
        return left;
    }

    public Node getRight() {
        return right;
    }

    public void setParent(Node parent) {    // Sets parent reference
        this.parent = parent;
    }

    public void setLeft(Node left) {
        this.left = left;
    }

    public void setRight(Node right) {
        this.right = right;
    }

    @Override
    public String toString() {
        return Integer.toString(key);
    }
}
