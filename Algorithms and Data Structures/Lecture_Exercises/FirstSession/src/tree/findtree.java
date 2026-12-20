package tree;

class Node {
    int key;
    Node left;
    Node right;
    Node parent;

    Node(int key) {
        this.key = key;
        this.left = null;
        this.right = null;
        this.parent = null;
    }
}

public class findtree {

    public static Node insert(Node root, int k, Node pre) {
        // if root == null
        if (root == null) {
            Node newNode = new Node(k);
            newNode.parent = pre;
            return newNode;
        }

        // if k < root
        if (k < root.key) {
            root.left = insert(root.left, k, root);
        } else {
            root.right = insert(root.right, k, root);
        }

        return root;
    }

    public static void main(String[] args) {
        Node root = null;

        // build your tree
        int[] values = {8, 2, 10, 4, 12, 3, 6, 11, 13, 5, 7};

        for (int v : values) {
            root = insert(root, v, null);
        }

        // now insert 9
        root = insert(root, 9, null);

        System.out.println("Inserted 9 into BST.");
    }
}