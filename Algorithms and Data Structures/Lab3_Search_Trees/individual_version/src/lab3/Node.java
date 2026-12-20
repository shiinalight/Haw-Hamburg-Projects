// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Generic node for a sorted binary tree; stores a comparable key
//          and references to parent, left child, and right child
// Public methods: getKey, getParent, getLeft, getRight,
//                 setParent, setLeft, setRight

package lab3;

public class Node<E extends Comparable<E>> {

    private E key;
    private Node<E> parent;
    private Node<E> left;
    private Node<E> right;

    public Node(E key) {
        this.key = key;
        this.parent = null;
        this.left = null;
        this.right = null;
    }

    public E getKey() {
        return key;
    }

    public Node<E> getParent() {
        return parent;
    }

    public Node<E> getLeft() {
        return left;
    }

    public Node<E> getRight() {
        return right;
    }

    public void setParent(Node<E> parent) {
        this.parent = parent;
    }

    public void setLeft(Node<E> left) {
        this.left = left;
    }

    public void setRight(Node<E> right) {
        this.right = right;
    }

}
