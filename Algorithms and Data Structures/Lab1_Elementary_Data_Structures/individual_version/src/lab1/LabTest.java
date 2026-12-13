package lab1;

/**
 * Author: Nooshin Pourkamali
 * Date: 2026-04-21
 * Purpose:
 * This class contains the main method and all tests for the lab.
 * It tests:
 * - DLList
 * - Dequeue
 * - transformations between Dequeue and Stack
 *
 * Public methods:
 * - main(String[] args): starts all tests
 * - testDLList(): tests relevant methods of DLList
 * - testDequeue(): tests relevant methods of Dequeue
 * - testTransformations(): tests Dequeue <-> Stack transformation
 */
public class LabTest {

    /**
     * Test data set with at least 10 integer items.
     * This is required by the lab sheet.
     */
    private static final int[] TEST_DATA = {8, 3, 6, 7, 5, 5, 4, 1, 6, 2};

    /**
     * Main method.
     * Starts all test methods one after another.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        testDLList();
        testDequeue();
        testTransformations();
    }

    /**
     * Tests the most important DLList methods:
     * - addLast
     * - addFirst
     * - getFirst
     * - getLast
     * - removeFirst
     * - removeLast
     * - size
     * - printList
     */
    public static void testDLList() {
        DLList list;
        int i;

        System.out.println("=== Test DLList ===");

        list = new DLList();

        for (i = 0; i < TEST_DATA.length; i++) {
            list.addLast(TEST_DATA[i]);
        }

        System.out.print("Initial list: ");
        list.printList();

        list.addFirst(100);
        list.addLast(200);

        System.out.print("After addFirst and addLast: ");
        list.printList();

        System.out.println("First element: " + list.getFirst());
        System.out.println("Last element: " + list.getLast());

        System.out.println("Removed first: " + list.removeFirst());
        System.out.println("Removed last: " + list.removeLast());

        System.out.print("After removals: ");
        list.printList();

        System.out.println("Size: " + list.size());
        System.out.println();
    }

    /**
     * Tests the most important Dequeue methods:
     * - addRear
     * - addFront
     * - front
     * - rear
     * - removeFront
     * - removeRear
     * - size
     * - printDequeue
     */
    public static void testDequeue() {
        Dequeue dequeue;
        int i;

        System.out.println("=== Test Dequeue ===");

        dequeue = new Dequeue();

        for (i = 0; i < TEST_DATA.length; i++) {
            dequeue.addRear(TEST_DATA[i]);
        }

        System.out.print("Initial dequeue: ");
        dequeue.printDequeue();

        dequeue.addFront(111);
        dequeue.addRear(222);

        System.out.print("After addFront and addRear: ");
        dequeue.printDequeue();

        System.out.println("Front element: " + dequeue.front());
        System.out.println("Rear element: " + dequeue.rear());

        System.out.println("Removed front: " + dequeue.removeFront());
        System.out.println("Removed rear: " + dequeue.removeRear());

        System.out.print("After removals: ");
        dequeue.printDequeue();

        System.out.println("Size: " + dequeue.size());
        System.out.println();
    }

    /**
     * Tests the transformation methods:
     * - Dequeue to Stack
     * - Stack back to Dequeue
     *
     * This shows that the conversion works
     * and also helps to understand the order of elements.
     */
    public static void testTransformations() {
        Dequeue dequeue;
        Dequeue dequeue2;
        Stack stack;
        int i;

        System.out.println("=== Test Transformations ===");

        dequeue = new Dequeue();

        for (i = 0; i < TEST_DATA.length; i++) {
            dequeue.addRear(TEST_DATA[i]);
        }

        System.out.print("Original dequeue: ");
        dequeue.printDequeue();

        stack = dequeue.toStack();
        System.out.print("Transformed stack: ");
        stack.printStack();

        dequeue2 = stack.toDequeue();
        System.out.print("Stack transformed back to dequeue: ");
        dequeue2.printDequeue();

        System.out.println();
    }
}
