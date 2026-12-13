// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Doubly linked list used as base for Dequeue
// Public methods: addFront, addBack, removeFront, removeBack, print, isempty

package lab1;

public class DLList {
	private Element head;
	private Element tail;
	
	public DLList () {
		this.head = null;
		this.tail = null;
	}
	
	public boolean isEmpty() {
		if(head == null) {
		    return true;
		}
		else {
		    return false;
		}
	}
	
	public void addToFront(int data) {
		Element oldHead = head;
		Element element = new Element(data, oldHead, null);
		if(isEmpty()) {
		    tail = element;
		}
		else {
		    oldHead.setPrev(element);
		}
		head = element;
	}
	
	public void addToEnd (int data) {
		Element oldTail = tail;
		Element element = new Element(data, null, oldTail);
		
		if(isEmpty()) {
		    head = element;
		}
		else {
		    oldTail.setNext(element);
		}
		tail = element;
	}
	
	public int removeFirstElem() {
		int savedData = head.getData();
		head = head.getNext();
		
		if(isEmpty()) {
		    tail = null;
		}
		else {
		    head.setPrev(null);
		}
		
		return savedData;
	}
	
	public int removeLastElem() {
	    int savedData = tail.getData();
	    if(tail.getPrev() == null) {
	        head = null;
	        tail = null;
	    }
	    else {
	        tail = tail.getPrev();
	        tail.setNext(null);
	    }
	    return savedData;
	}
	
	public void print() {
	    Element current = head;
	    if(isEmpty()) {
	        System.out.println("List is empty");
	    }
	    else {
	        while(current != null) {
	            System.out.print(current.getData() + " ");
	            current = current.getNext();
	        }
	        System.out.println();
	    }
	}
	
	
	public static void testDLList(int[] data) {
	    DLList list = new DLList();
	    System.out.println("=== Testing DLList ===");
	    list.addToFront(data[0]);
	    list.addToFront(data[1]);
	    System.out.println("After adding to front:");
	    list.print();
	    list.addToEnd(data[2]);
	    list.addToEnd(data[3]);
	    System.out.println("After adding to end:");
	    list.print();
	    System.out.println("Removed first: " + list.removeFirstElem());
	    System.out.println("List after removing first:");
	    list.print();
	    System.out.println("Removed last: " + list.removeLastElem());
	    System.out.println("List after removing last:");
	    list.print();
	}
	
	

}
