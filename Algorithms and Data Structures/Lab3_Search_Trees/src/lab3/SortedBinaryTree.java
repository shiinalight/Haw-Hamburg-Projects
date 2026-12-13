package lab3;

/**
 * Author: Nooshin Pourkamali, Faizul Ahmed Robin
 * Date: 25.05.2026
 * Purpose: Sorted binary tree based on the search-tree algorithm from the lecture slides.
 * Public methods: search, insert, delete, succ, root, parent, left, right, height, iterator, isSorted.
 */
public class SortedBinaryTree {

    private Node root;

    public SortedBinaryTree() {
        root = null;
    }

    public Node search(int key) {
        return search(root, key);
    }

    public void insert(Node node) {
        root = insert(root, node, null);
    }

    public void delete(Node node) {
        if (node == null) {
            return;
        }
        if (node.getLeft() == null) {
            transplant(node, node.getRight());
        } else if (node.getRight() == null) {
            transplant(node, node.getLeft());
        } else {
            Node successor = succ(node);
            if (successor.getParent() != node) {
                transplant(successor, successor.getRight());
                successor.setRight(node.getRight());
                successor.getRight().setParent(successor);
            }
            transplant(node, successor);
            successor.setLeft(node.getLeft());
            successor.getLeft().setParent(successor);
        }
    }

    public Node succ(Node node) {
        if (node == null || node.getRight() == null) {
            return null;
        }
        return minimum(node.getRight());
    }

    public Node root() {
        return root;
    }

    public Node parent(Node node) {
        if (node == null) {
            return null;
        }
        return node.getParent();
    }

    public Node left(Node node) {
        if (node == null) {
            return null;
        }
        return node.getLeft();
    }

    public Node right(Node node) {
        if (node == null) {
            return null;
        }
        return node.getRight();
    }

    public int height() {
        return height(root);
    }

    public TreeIterator iterator() {
        return new TreeIterator(root);
    }

    public boolean isSorted() {
        TreeIterator iterator = iterator();
        Node previous = null;
        while (iterator.hasNext()) {
            Node current = iterator.next();
            if (previous != null && previous.getKey() > current.getKey()) {
                return false;
            }
            previous = current;
        }
        return true;
    }

    private Node search(Node root, int key) {
        if (root == null) {
            return null;
        } else if (root.getKey() == key) {
            return root;
        } else if (root.getKey() > key) {
            return search(root.getLeft(), key);
        } else {
            return search(root.getRight(), key);
        }
    }

    private Node insert(Node root, Node node, Node previous) {
        if (root == null) {
            node.setLeft(null);
            node.setRight(null);
            node.setParent(previous);
            return node;
        } else if (node.getKey() < root.getKey()) {
            root.setLeft(insert(root.getLeft(), node, root));
        } else {
            root.setRight(insert(root.getRight(), node, root));
        }
        return root;
    }

    private void transplant(Node oldNode, Node newNode) {
        if (oldNode.getParent() == null) {
            root = newNode;
        } else if (oldNode == oldNode.getParent().getLeft()) {
            oldNode.getParent().setLeft(newNode);
        } else {
            oldNode.getParent().setRight(newNode);
        }
        if (newNode != null) {
            newNode.setParent(oldNode.getParent());
        }
    }

    private Node minimum(Node node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        return node;
    }

    private int height(Node root) {
        if (root == null) {
            return -1;
        }
        int leftHeight = height(root.getLeft());
        int rightHeight = height(root.getRight());
        return Math.max(leftHeight, rightHeight) + 1;
    }
}
