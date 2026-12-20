package treelab;

/**
 * Basic node for the Lab 3 Binary Search Tree.
 * Stores a key and references to parent, left, and right children.
 * This class is intentionally minimal — logic stays in the tree class.
 */
public class Node {
    private Node parent;
    private Node left;
    private Node right;
    private final int key;   // immutable key -> prevents tree corruption

    public Node(int key) {
        this.key = key;
    }

    public int getKey() {
        return key;
    }

    public Node getParent() {
        return parent;
    }

    public void setParent(Node parent) {
        this.parent = parent;
    }

    public Node getLeft() {
        return left;
    }

    public void setLeft(Node left) {
        this.left = left;
    }

    public Node getRight() {
        return right;
    }

    public void setRight(Node right) {
        this.right = right;
    }

    @Override
    public String toString() {
        return "Node(" + key + ")";
    }
}
