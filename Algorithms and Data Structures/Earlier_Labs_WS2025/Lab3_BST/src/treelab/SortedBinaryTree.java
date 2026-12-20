package treelab;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A sorted binary search tree storing Node objects ordered by their int key.
 * The iterator traverses the tree in inorder (ascending keys).
 *
 * This tree is intentionally simple for the Lab 3 assignment:
 * - Nodes know their parent, left, and right child.
 * - The tree maintains the BST property: left < node <= right.
 */
public class SortedBinaryTree<E> implements Iterable<Node> {

    private Node root;

    /**
     * Creates an empty binary search tree.
     */
    public SortedBinaryTree() {
        this.root = null;
    }

    /**
     * Returns the root node of the tree (may be null if the tree is empty).
     */
    public Node getRoot() {
        return root;
    }

    /**
     * Returns true if the tree contains no nodes.
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Insert node k into the BST.
     * If keys are equal, the new node is inserted into the right subtree
     * (consistent rule that keeps the BST property intact).
     *
     * Precondition: k must not already be part of another tree.
     */
    public void insert(Node k) {
        if (k == null) {
            throw new IllegalArgumentException("Cannot insert null node");
        }

        // detach potential old links (defensive, avoids weird bugs if a node
        // is mistakenly reused from another tree)
        k.setLeft(null);
        k.setRight(null);
        k.setParent(null);

        if (root == null) {
            root = k;
            return;
        }

        Node current = root;
        Node parent = null;

        while (current != null) {
            parent = current;
            if (k.getKey() < current.getKey()) {
                current = current.getLeft();
            } else {
                current = current.getRight();
            }
        }

        // parent is the node under which we attach k
        k.setParent(parent);
        if (k.getKey() < parent.getKey()) {
            parent.setLeft(k);
        } else {
            parent.setRight(k);
        }
    }

    /**
     * Find a node with the given key using the BST property.
     * Returns null if not found.
     *
     * Runs in O(h) where h is the height of the tree (O(log n) on average).
     */
    public Node find(int key) {
        Node current = root;
        while (current != null) {
            if (key == current.getKey()) {
                return current;
            }
            if (key < current.getKey()) {
                current = current.getLeft();
            } else {
                current = current.getRight();
            }
        }
        return null;
    }

    /**
     * Return the minimum node in the subtree rooted at start
     * (the leftmost node). Returns null if start is null.
     */
    public Node min(Node start) {
        if (start == null) {
            return null;
        }
        Node current = start;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }

    /**
     * Return the successor of node k in an inorder traversal.
     * If there is no successor (k is the maximum element), returns null.
     */
    public Node succ(Node k) {
        if (k == null) {
            return null;
        }

        // Case 1: right subtree exists -> successor = min(right subtree)
        if (k.getRight() != null) {
            return min(k.getRight());
        }

        // Case 2: no right child -> go up until we come from a left child
        Node current = k;
        Node parent = current.getParent();
        while (parent != null && current == parent.getRight()) {
            current = parent;
            parent = parent.getParent();
        }
        return parent;
    }

    /**
     * Merge another tree into this tree by inserting all nodes
     * from the other tree (in inorder) into this one.
     *
     * Note: this operation will re-parent the nodes from 'other'
     * into this tree. After calling merge, the structure of 'other'
     * as a tree is no longer valid and it should not be used as a BST.
     */
    public void merge(SortedBinaryTree<E> other) {
        if (other == null || other.isEmpty()) {
            return;
        }
        if (other == this) {
            // avoid merging a tree into itself
            return;
        }
        // Collect the nodes first: insert() resets each node's links,
        // which would break the iterator if we inserted while iterating.
        java.util.List<Node> nodes = new java.util.ArrayList<>();
        for (Node n : other) {
            nodes.add(n);
        }
        for (Node n : nodes) {
            insert(n);
        }
    }

    /**
     * Returns the height of the tree.
     * An empty tree has height -1, a tree with only root has height 0.
     * (This convention matches many algorithm textbooks.)
     */
    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) {
            return -1;
        }
        int leftHeight = height(node.getLeft());
        int rightHeight = height(node.getRight());
        return 1 + Math.max(leftHeight, rightHeight);
    }

    /**
     * Returns true if the tree is height-balanced according to the usual
     * definition: for every node, the height difference between left and
     * right subtree is at most 1.
     *
     * Not required by the lab, but useful for testing and discussion.
     */
    public boolean isBalanced() {
        return isBalanced(root);
    }

    private boolean isBalanced(Node node) {
        if (node == null) {
            return true;
        }
        int leftHeight = height(node.getLeft());
        int rightHeight = height(node.getRight());

        if (Math.abs(leftHeight - rightHeight) > 1) {
            return false;
        }
        return isBalanced(node.getLeft()) && isBalanced(node.getRight());
    }

    /**
     * Returns an inorder iterator over all nodes in ascending key order.
     * The iterator is "static" in the sense that it does not update if
     * you modify the tree while iterating (which you shouldn't do anyway).
     */
    @Override
    public Iterator<Node> iterator() {
        return new InorderIterator(root);
    }

    /**
     * Simple inorder iterator using min(root) + succ(node).
     */
    private class InorderIterator implements Iterator<Node> {
        private Node next;

        InorderIterator(Node root) {
            this.next = min(root);
        }

        @Override
        public boolean hasNext() {
            return next != null;
        }

        @Override
        public Node next() {
            if (next == null) {
                throw new NoSuchElementException();
            }
            Node current = next;
            next = succ(next);
            return current;
        }
    }
}
