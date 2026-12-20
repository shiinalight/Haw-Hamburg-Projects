// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Test program for Lab 3; tests the adapted Dequeue with Node<Integer>
//          objects (Task 1) and the SortedBinaryTree including its in-order
//          iterator (Task 2), using the ten data items from Lab 1
// Public methods: main

package lab3;

public class TestLab3 {

    private static final int[] DATA = {30, 5, 50, 15, 40, 10, 45, 25, 20, 35};

    public static void main(String[] args) {
        testDequeue();
        testTree();
        testDequeueToTree();
    }

    // --- Task 1: Dequeue with Node objects ---

    private static void testDequeue() {
        System.out.println("=== Task 1: Testing Dequeue<Integer> with Node objects ===");

        Dequeue<Integer> dequeue = new Dequeue<>();

        System.out.println("Inserting first two values at front:");
        dequeue.insertToFront(new Node<>(DATA[0]));
        dequeue.insertToFront(new Node<>(DATA[1]));
        dequeue.print();

        System.out.println("Inserting next two values at end:");
        dequeue.insertToEnd(new Node<>(DATA[2]));
        dequeue.insertToEnd(new Node<>(DATA[3]));
        dequeue.print();

        System.out.println("first(): " + dequeue.first().getKey());
        System.out.println("last():  " + dequeue.last().getKey());

        System.out.println("deleteFirstElem(): " + dequeue.deleteFirstElem().getKey());
        dequeue.print();

        System.out.println("deleteLastElem(): " + dequeue.deleteLastElem().getKey());
        dequeue.print();

        System.out.println("Testing iterator over remaining elements:");
        for (Node<Integer> node : dequeue) {
            System.out.print(node.getKey() + " ");
        }
        System.out.println();
        System.out.println();
    }

    // --- Task 2: SortedBinaryTree ---

    private static void testTree() {
        System.out.println("=== Task 2: Testing SortedBinaryTree ===");

        SortedBinaryTree<Integer> tree = new SortedBinaryTree<>();

        System.out.print("Inserting: ");
        for (int value : DATA) {
            System.out.print(value + " ");
            tree.insert(new Node<>(value));
        }
        System.out.println();

        System.out.println("Tree height: " + tree.height());

        System.out.print("In-order traversal (must be sorted): ");
        for (Node<Integer> node : tree) {
            System.out.print(node.getKey() + " ");
        }
        System.out.println();

        System.out.println("Verifying sorted order via iterator:");
        verifySorted(tree);

        System.out.println("search(25): " + (tree.search(25) != null ? "found" : "not found"));
        System.out.println("search(99): " + (tree.search(99) != null ? "found" : "not found"));

        Node<Integer> minNode = tree.min(tree.root());
        Node<Integer> maxNode = tree.max(tree.root());
        System.out.println("min: " + minNode.getKey());
        System.out.println("max: " + maxNode.getKey());

        Node<Integer> node10 = tree.search(10);
        Node<Integer> node30 = tree.search(30);
        System.out.println("succ(10): " + (tree.succ(node10) != null ? tree.succ(node10).getKey() : "null"));
        System.out.println("succ(30): " + (tree.succ(node30) != null ? tree.succ(node30).getKey() : "null"));
        System.out.println("succ(50) (largest, expect null): " + tree.succ(tree.search(50)));

        System.out.println("Deleting 15 (node with two children):");
        tree.delete(tree.search(15));
        System.out.print("After delete: ");
        for (Node<Integer> node : tree) {
            System.out.print(node.getKey() + " ");
        }
        System.out.println();
        verifySorted(tree);
        System.out.println();
    }

    // --- Task 1e): fill dequeue → insert into tree → verify sorted via iterator ---

    private static void testDequeueToTree() {
        System.out.println("=== Task 1e): Dequeue -> Tree -> Iterator verification ===");

        Dequeue<Integer> dequeue = new Dequeue<>();
        for (int value : DATA) {
            dequeue.insertToEnd(new Node<>(value));
        }

        System.out.print("Dequeue contents: ");
        dequeue.print();

        SortedBinaryTree<Integer> tree = new SortedBinaryTree<>();

        System.out.println("Iterating dequeue and inserting each node into tree:");
        for (Node<Integer> node : dequeue) {
            tree.insert(new Node<>(node.getKey()));
        }

        System.out.print("Tree in-order (must be sorted): ");
        for (Node<Integer> node : tree) {
            System.out.print(node.getKey() + " ");
        }
        System.out.println();

        System.out.println("Creative sorted-order check — comparing each consecutive pair:");
        verifySorted(tree);
    }

    // --- helper: verify tree iterator produces sorted sequence ---

    private static void verifySorted(SortedBinaryTree<Integer> tree) {
        Integer prev = null;
        boolean sorted = true;
        for (Node<Integer> node : tree) {
            if (prev != null && node.getKey() < prev) {
                System.out.println("  NOT sorted at: " + prev + " -> " + node.getKey());
                sorted = false;
            }
            prev = node.getKey();
        }
        if (sorted) {
            System.out.println("  All elements confirmed in sorted order.");
        }
    }

}
