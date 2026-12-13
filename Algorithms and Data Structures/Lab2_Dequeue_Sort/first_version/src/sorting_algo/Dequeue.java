// Author: Faizul Ahmed Robin, Nooshin Pourkamali
// Date: 23.04.2026
// Purpose: Implements a dequeue based on DLList
// Public methods: insertToFront, insertToEnd, deleteFirstElem, deleteLastElem, print, toStack, testDequeue

package sorting_algo;

public class Dequeue {
	private DLList dllist;

	public Dequeue() {
		this.dllist = new DLList();
	}
	
	public boolean isEmpty() {
	    return dllist.isEmpty();
	}

	public void insertToFront(int data) {
		dllist.addToFront(data);
	}

	public void insertToEnd(int data) {
		dllist.addToEnd(data);
	}

	public int deleteFirstElem() {
		return dllist.removeFirstElem();

	}

	public int deleteLastElem() {
		return dllist.removeLastElem();
	}

	public void print() {
		dllist.print();
	}
	
}