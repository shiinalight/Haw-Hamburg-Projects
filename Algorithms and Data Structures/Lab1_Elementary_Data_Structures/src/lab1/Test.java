// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Test class that launches all tests
// Public methods: main

package lab1;

public class Test {

    private static int[] data = {5, 10, 15, 20, 25, 30, 35, 40, 45, 50};

    public static void main(String[] args) {
        DLList.testDLList(data);
        Dequeue.testDequeue(data);
        Stack.testTransformations(data);
    }

}