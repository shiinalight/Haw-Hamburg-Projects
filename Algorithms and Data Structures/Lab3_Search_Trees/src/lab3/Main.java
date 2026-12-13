package lab3;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Test program for Lab 3: Dequeue, iterator, and sorted binary tree.
 * Public methods: main.
 */
public class Main {

    public static void main(String[] args) {
        Dequeue dequeue = new Dequeue();

        // Add nodes to dequeue
        dequeue.addLast(new DataNode(30, "thirty"));
        dequeue.addLast(new DataNode(5, "five"));
        dequeue.addLast(new DataNode(50, "fifty"));
        dequeue.addLast(new DataNode(15, "fifteen"));
        dequeue.addLast(new DataNode(40, "forty"));
        dequeue.addLast(new DataNode(10, "ten"));
        dequeue.addLast(new DataNode(45, "forty-five"));
        dequeue.addLast(new DataNode(25, "twenty-five"));
        dequeue.addLast(new DataNode(20, "twenty"));
        dequeue.addLast(new DataNode(35, "thirty-five"));

        // Test dequeue methods
        System.out.println("Dequeue size: " + dequeue.size());
        System.out.println("First node: " + dequeue.peekFirst());
        System.out.println("Last node: " + dequeue.peekLast());

        // empty tree
        SortedBinaryTree tree = new SortedBinaryTree();

        for (Node node : dequeue) { // Insert dequeue nodes into tree
            tree.insert(node);
        }

        System.out.println("\nTree in sorted order:");
        TreeIterator treeIterator = tree.iterator();

        while (treeIterator.hasNext()) {
            System.out.println(treeIterator.next());
        }

        // Test tree methods
        System.out.println("\nTree root: " + tree.root());
        System.out.println("Tree height: " + tree.height());
        System.out.println("Search 10: " + tree.search(10));
        System.out.println("Left of root: " + tree.left(tree.root()));
        System.out.println("Right of root: " + tree.right(tree.root()));
        System.out.println("Parent of search 10: " + tree.parent(tree.search(10)));
        System.out.println("Tree sorted: " + tree.isSorted());

        System.out.println("\nRemove first from dequeue: " + dequeue.removeFirst());
        System.out.println("Remove last from dequeue: " + dequeue.removeLast());
        System.out.println("Dequeue size after removing: " + dequeue.size());

        tree.delete(tree.search(10));
        System.out.println("Search 10 after delete: " + tree.search(10));
        System.out.println("Tree sorted after delete: " + tree.isSorted());

        dequeue.clear();
        System.out.println("Dequeue empty after clear: " + dequeue.isEmpty());
    }
}