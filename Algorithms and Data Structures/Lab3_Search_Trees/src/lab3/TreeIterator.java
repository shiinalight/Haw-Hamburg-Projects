package lab3;

import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Inorder iterator for class SortedBinaryTree.
 * Public methods: hasNext, next.
 */
public class TreeIterator implements Iterator<Node> {

    private ArrayDeque<Node> stack; // Stack for traversal

    public TreeIterator(Node root) {
        stack = new ArrayDeque<Node>(); // Create empty stack
        pushLeft(root);
    }

    @Override
    public boolean hasNext() {
        return !stack.isEmpty(); // True if nodes still exist
    }

    @Override
    public Node next() {

        Node node = stack.pop(); // Get next node

        pushLeft(node.getRight()); // Process right subtree

        return node;
    }

    private void pushLeft(Node node) {

        while (node != null) {

            stack.push(node); // Save node in stack

            node = node.getLeft(); // Continue left
        }
    }
}