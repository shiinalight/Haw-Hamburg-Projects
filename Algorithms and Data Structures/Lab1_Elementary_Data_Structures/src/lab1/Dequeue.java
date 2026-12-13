package lab1;

public class Dequeue {
	private DLList dllist;
	
	public Dequeue(){
		this.dllist = new DLList();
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
	public Stack toStack() {
		Stack stack = new Stack();
		while(!dllist.isEmpty()) {
			stack.push(deleteFirstElem());
		}
		return stack;
	}
	
	public static void testDequeue(int[] data) {
	    Dequeue dequeue = new Dequeue();
	    System.out.println("=== Testing Dequeue ===");
	    dequeue.insertToFront(data[4]);
	    dequeue.insertToFront(data[5]);
	    System.out.println("After inserting to front:");
	    dequeue.print();
	    dequeue.insertToEnd(data[6]);
	    dequeue.insertToEnd(data[7]);
	    System.out.println("After inserting to end:");
	    dequeue.print();
	    System.out.println("Deleted first: " + dequeue.deleteFirstElem());
	    System.out.println("Dequeue after deleting first:");
	    dequeue.print();
	    System.out.println("Deleted last: " + dequeue.deleteLastElem());
	    System.out.println("Dequeue after deleting last:");
	    dequeue.print();
	}

}
