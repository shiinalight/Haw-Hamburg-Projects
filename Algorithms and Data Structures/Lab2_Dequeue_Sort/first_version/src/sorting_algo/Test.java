// Author: Faizul Ahmed Robin, Nooshin Pourkamali
// Date: 23.04.2026
// Purpose: Test class that launches all tests for DLList, Dequeue and Stack
// Public methods: main

package sorting_algo;

public class Test {

    private static int[] data = {10, 14, 56, 67, 8, 45, 90, 100, 56, 6};

    public static void main(String[] args) {
    	testSort(data);
      
    }
    
    public static void testSort(int[] data) {
    	Dequeue input = new Dequeue();
 
    	for(int i=0; i<10; i++) {
    		input.insertToEnd(data[i]);
    	}
    	System.out.print("Unsorted Dequeue: ");
    	input.print();
    	
    	Sort sorted = new Sort(input);
    	sorted.sort();
    	sorted.printSorted();
    }
    
}