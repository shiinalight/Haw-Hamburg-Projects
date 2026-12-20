package treelab;

/**
 * Lab 3 test program.
 *
 * Demonstrates:
 *  - building two binary search trees with StudentTreeNode items
 *  - inorder traversal using the iterator (sorted by key = score)
 *  - merging one tree into another
 *  - using find, min, and succ on the merged tree
 *  - (optionally) checking height and balance of the tree
 *
 * Scenario:
 *  - Tree A = class A results
 *  - Tree B = class B results
 *  - After the merge, we have a combined "master list" of all students.
 */
public class Lab3Test {

    public static void main(String[] args) {

        // Tree A (dataset A: 5 entries, e.g. "Class A")
        SortedBinaryTree<StudentTreeNode> treeA = new SortedBinaryTree<>();
        treeA.insert(new StudentTreeNode("A01", "Noah", 72));
        treeA.insert(new StudentTreeNode("A02", "Mina", 88));
        treeA.insert(new StudentTreeNode("A03", "Lea", 65));
        treeA.insert(new StudentTreeNode("A04", "Omar", 91));
        treeA.insert(new StudentTreeNode("A05", "Luca", 78));

        // Tree B (dataset B: 5 entries, e.g. "Class B")
        SortedBinaryTree<StudentTreeNode> treeB = new SortedBinaryTree<>();
        treeB.insert(new StudentTreeNode("B01", "Sara", 70));
        treeB.insert(new StudentTreeNode("B02", "Jonas", 83));
        treeB.insert(new StudentTreeNode("B03", "Eda", 95));
        treeB.insert(new StudentTreeNode("B04", "Tariq", 60));
        treeB.insert(new StudentTreeNode("B05", "Nina", 88)); // duplicate key example

        System.out.println("=== Tree A inorder (sorted by score) ===");
        printInorder(treeA);
        System.out.println("Height: " + treeA.height());
        System.out.println("Balanced? " + treeA.isBalanced());

        System.out.println("\n=== Tree B inorder (sorted by score) ===");
        printInorder(treeB);
        System.out.println("Height: " + treeB.height());
        System.out.println("Balanced? " + treeB.isBalanced());

        // Merge B into A: after this, treeA contains all students from A and B
        System.out.println("\n=== Merge: Tree B into Tree A (A ∪ B) ===");
        treeA.merge(treeB);

        System.out.println("\n=== Tree A after merge (A ∪ B) inorder ===");
        printInorder(treeA);
        System.out.println("Height (merged): " + treeA.height());
        System.out.println("Balanced (merged)? " + treeA.isBalanced());

        // Tests for min / find / succ on the merged tree
        System.out.println("\n=== Tests on merged tree ===");

        // Min test
        Node minA = treeA.min(treeA.getRoot());
        System.out.println("Min of merged tree: "
                + (minA == null ? "none" : (minA.getKey() + " -> " + minA)));

        // Find test
        int keyToFind = 88;
        Node found = treeA.find(keyToFind);
        System.out.println("Find key " + keyToFind + ": "
                + (found == null ? "not found" : (found.getKey() + " -> " + found)));

        // Successor test
        if (found != null) {
            Node successor = treeA.succ(found);
            System.out.println("Successor of key " + found.getKey() + ": "
                    + (successor == null ? "none" : (successor.getKey() + " -> " + successor)));
        }

        // Optional: test finding a key that does NOT exist
        int missingKey = 100; // no student has score 100 in this dataset
        Node missing = treeA.find(missingKey);
        System.out.println("Find key " + missingKey + ": "
                + (missing == null ? "not found (as expected)" : "unexpectedly found: " + missing));
    }

    /**
     * Helper method to print all nodes in inorder (ascending key),
     * using the tree's iterator.
     */
    private static void printInorder(Iterable<Node> tree) {
        for (Node n : tree) {
            System.out.println(n);
        }
    }
}
