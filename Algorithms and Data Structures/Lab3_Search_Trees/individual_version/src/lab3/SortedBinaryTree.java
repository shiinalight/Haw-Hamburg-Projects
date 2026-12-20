// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Generic sorted binary tree (binary search tree); maintains the
//          BST invariant: left subtree keys < node key < right subtree keys
// Public methods: insert, search, delete, min, max, succ, root, isEmpty,
//                 iterator (in-order), height

package lab3;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Stack;

public class SortedBinaryTree<E extends Comparable<E>> implements Iterable<Node<E>> {

    private Node<E> root;

    public SortedBinaryTree() {
        this.root = null;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public Node<E> root() {
        return root;
    }

    public int height() {
        return heightOf(root);
    }

    // --- insert ---

    public void insert(Node<E> k) {
        insert(root, k, null);
    }

    private void insert(Node<E> current, Node<E> k, Node<E> pre) {
        if (current == null) {
            k.setLeft(null);
            k.setRight(null);
            k.setParent(pre);
            if (pre == null) {
                root = k;
            } else if (k.getKey().compareTo(pre.getKey()) < 0) {
                pre.setLeft(k);
            } else {
                pre.setRight(k);
            }
        } else {
            if (k.getKey().compareTo(current.getKey()) < 0) {
                insert(current.getLeft(), k, current);
            } else {
                insert(current.getRight(), k, current);
            }
        }
    }

    // --- search ---

    public Node<E> search(E key) {
        return search(root, key);
    }

    private Node<E> search(Node<E> current, E key) {
        if (current == null) {
            return null;
        }
        int cmp = key.compareTo(current.getKey());
        if (cmp == 0) {
            return current;
        } else if (cmp < 0) {
            return search(current.getLeft(), key);
        } else {
            return search(current.getRight(), key);
        }
    }

    // --- min / max ---

    public Node<E> min(Node<E> n) {
        while (n.getLeft() != null) {
            n = n.getLeft();
        }
        return n;
    }

    public Node<E> max(Node<E> n) {
        while (n.getRight() != null) {
            n = n.getRight();
        }
        return n;
    }

    // --- succ (ordered follower) ---

    public Node<E> succ(Node<E> k) {
        if (k.getRight() != null) {
            return min(k.getRight());
        } else {
            Node<E> pred = k.getParent();
            while (pred != null && pred.getKey().compareTo(k.getKey()) <= 0) {
                pred = pred.getParent();
            }
            return pred;
        }
    }

    // --- delete ---

    public void delete(Node<E> k) {
        Node<E> toDelete;
        if (k.getLeft() == null || k.getRight() == null) {
            toDelete = k;
        } else {
            toDelete = succ(k);
        }
        Node<E> son;
        if (toDelete.getLeft() != null) {
            son = toDelete.getLeft();
        } else {
            son = toDelete.getRight();
        }
        if (son != null) {
            son.setParent(toDelete.getParent());
        }
        if (toDelete.getParent() == null) {
            root = son;
        } else if (toDelete == toDelete.getParent().getLeft()) {
            toDelete.getParent().setLeft(son);
        } else {
            toDelete.getParent().setRight(son);
        }
        if (toDelete != k) {
            k.setLeft(k.getLeft());
            k.setRight(k.getRight());
            // copy key value from successor to k's position
            replaceKey(k, toDelete.getKey());
        }
    }

    private void replaceKey(Node<E> node, E newKey) {
        Node<E> replacement = new Node<>(newKey);
        replacement.setParent(node.getParent());
        replacement.setLeft(node.getLeft());
        replacement.setRight(node.getRight());
        if (node.getLeft() != null) {
            node.getLeft().setParent(replacement);
        }
        if (node.getRight() != null) {
            node.getRight().setParent(replacement);
        }
        if (node.getParent() == null) {
            root = replacement;
        } else if (node == node.getParent().getLeft()) {
            node.getParent().setLeft(replacement);
        } else {
            node.getParent().setRight(replacement);
        }
    }

    // --- in-order iterator ---

    @Override
    public Iterator<Node<E>> iterator() {
        return new InOrderIterator();
    }

    private class InOrderIterator implements Iterator<Node<E>> {

        private final Stack<Node<E>> stack = new Stack<>();

        public InOrderIterator() {
            pushLeft(root);
        }

        private void pushLeft(Node<E> node) {
            while (node != null) {
                stack.push(node);
                node = node.getLeft();
            }
        }

        @Override
        public boolean hasNext() {
            return !stack.isEmpty();
        }

        @Override
        public Node<E> next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            Node<E> node = stack.pop();
            pushLeft(node.getRight());
            return node;
        }

    }

    // --- helper ---

    private int heightOf(Node<E> node) {
        if (node == null) {
            return -1;
        }
        return 1 + Math.max(heightOf(node.getLeft()), heightOf(node.getRight()));
    }

}
