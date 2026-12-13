package lab1;

public class Stack {
	private DLList list;
	
	public Stack(){
		this.list = new DLList();
	}
	
	public void push (int data) {
		list.addToEnd(data);
	}
	public int pop() {
		return list.removeLastElem();
	}
	public void print() {
		list.print();
	}
	
	public Dequeue toDequeue() {
		Dequeue deque = new Dequeue();
		while(!list.isEmpty()) {
			deque.insertToFront(pop());
		}
		return deque;
	}
	
	public static void testTransformations(int[] data) {
	    System.out.println("=== Testing Transformations ===");
	    Dequeue dequeue = new Dequeue();
	    dequeue.insertToFront(data[8]);
	    dequeue.insertToFront(data[9]);
	    System.out.println("Dequeue before transformation:");
	    dequeue.print();
	    Stack stack = dequeue.toStack();
	    System.out.println("Stack after transforming from Dequeue:");
	    stack.print();
	    Stack stack2 = new Stack();
	    stack2.push(data[8]);
	    stack2.push(data[9]);
	    System.out.println("Stack before transformation:");
	    stack2.print();
	    Dequeue dequeue2 = stack2.toDequeue();
	    System.out.println("Dequeue after transforming from Stack:");
	    dequeue2.print();
	}
	

}
