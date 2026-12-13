// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Test program for Lab 2; tests the Dequeue operations (Task 1)
//          and the Sort algorithm (Task 2) using the ten data items from Lab 1
// Public methods: main

package lab2;

public class TestLab2 {

    private static int[] data = {5, 10, 15, 20, 25, 30, 35, 40, 45, 50};

    public static void main(String[] args) {
        testDequeue();
        testSort();
    }

    private static void testDequeue() {
        System.out.println("=== Task 1: Testing Dequeue Operations ===");

        Dequeue dequeue = new Dequeue();

        dequeue.insertToFront(data[0]);
        dequeue.insertToFront(data[1]);
        System.out.println("After insertToFront(5) and insertToFront(10):");
        dequeue.print();

        dequeue.insertToEnd(data[2]);
        dequeue.insertToEnd(data[3]);
        System.out.println("After insertToEnd(15) and insertToEnd(20):");
        dequeue.print();

        System.out.println("first(): " + dequeue.first());
        System.out.println("last():  " + dequeue.last());

        System.out.println("deleteFirstElem(): " + dequeue.deleteFirstElem());
        System.out.println("After deleteFirstElem:");
        dequeue.print();

        System.out.println("deleteLastElem(): " + dequeue.deleteLastElem());
        System.out.println("After deleteLastElem:");
        dequeue.print();

        System.out.println();
    }

    private static void testSort() {
        System.out.println("=== Task 2: Testing Sort ===");

        testSortCase("Lab1 data (ascending)", data);
        testSortCase("Reversed data", new int[]{50, 45, 40, 35, 30, 25, 20, 15, 10, 5});
        testSortCase("Shuffled data", new int[]{30, 5, 50, 15, 40, 10, 45, 25, 20, 35});
        testSortCase("Single element", new int[]{42});
    }

    private static void testSortCase(String label, int[] input) {
        System.out.println("-- " + label + " --");
        System.out.print("Input:  ");
        printArray(input);
        Sort sort = new Sort(input);
        sort.sort();
        System.out.print("Sorted: ");
        sort.print();
        System.out.println();
    }

    private static void printArray(int[] arr) {
        for (int value : arr) {
            System.out.print(value + " ");
        }
        System.out.println();
    }

}
