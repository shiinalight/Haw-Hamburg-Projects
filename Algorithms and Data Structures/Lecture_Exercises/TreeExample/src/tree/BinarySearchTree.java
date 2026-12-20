package tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BinarySearchTree<T extends Comparable<? super T>> {

    private Node<T> root;
    private int size = 0;

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public void clear() { root = null; size = 0; }

    public boolean contains(T value) {
        Objects.requireNonNull(value);
        Node<T> curr = root;
        while (curr != null) {
            int cmp = value.compareTo(curr.value);
            if (cmp == 0) return true;
            curr = (cmp < 0) ? curr.left : curr.right;
        }
        return false;
    }

    public void insert(T value) {
        Objects.requireNonNull(value);
        if (root == null) {
            root = new Node<>(value);
            size = 1;
            return;
        }
        Node<T> curr = root;
        Node<T> parent = null;
        int lastCmp = 0;

        while (curr != null) {
            parent = curr;
            lastCmp = value.compareTo(curr.value);
            if (lastCmp == 0) return; // ignore duplicates
            curr = (lastCmp < 0) ? curr.left : curr.right;
        }

        if (lastCmp < 0) parent.left = new Node<>(value);
        else parent.right = new Node<>(value);
        size++;
    }

    public boolean remove(T value) {
        Objects.requireNonNull(value);
        Node<T> curr = root;
        Node<T> parent = null;

        while (curr != null && !curr.value.equals(value)) {
            parent = curr;
            curr = (value.compareTo(curr.value) < 0) ? curr.left : curr.right;
        }
        if (curr == null) return false;

        if (curr.left != null && curr.right != null) {
            Node<T> succParent = curr;
            Node<T> succ = curr.right;
            while (succ.left != null) {
                succParent = succ;
                succ = succ.left;
            }
            curr.value = succ.value;
            curr = succ;
            parent = succParent;
        }

        Node<T> child = (curr.left != null) ? curr.left : curr.right;
        if (parent == null) {
            root = child;
        } else if (parent.left == curr) {
            parent.left = child;
        } else {
            parent.right = child;
        }
        size--;
        return true;
    }

    public List<T> inorder() {
        List<T> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }
    private void inorder(Node<T> n, List<T> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.value);
        inorder(n.right, out);
    }

    public int height() { return height(root); }
    private int height(Node<T> n) {
        if (n == null) return -1;
        return 1 + Math.max(height(n.left), height(n.right));
    }

    @Override
    public String toString() {
        return inorder().toString();
    }
}
