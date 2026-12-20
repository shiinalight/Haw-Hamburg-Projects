package stackExample;

public class List {
	private Element head;

	public List() {
		this.head = null;
	}

	/** check if list is empty */
	public boolean empty() {
		return head == null;
	}

	/** get head element */
	public Element getHead() {
		return head;
	}

	/** add new element to the front of the list */
	public void addToFront(String s) {
		Element newElement = new Element(s);
		newElement.setNext(head);
		head = newElement;
	}

	/** add a new element to the list after the previous e */
	public void append(String s) {
	    // create a new node
	    Element newElement = new Element(s);

	    // Case 1: if list is empty, new node becomes head
	    if (head == null) {
	        head = newElement;
	    } 
	    // Case 2: otherwise, find the last node and attach new one
	    else {
	        Element current = head;
	        while (current.getNext() != null) {
	            current = current.getNext();
	        }
	        current.setNext(newElement);
	    }
	}

	/** include new element s at a given position (0-based) */
	public void includeAt(int position, String s) {
		if (position < 0) {
			System.out.println("Invalid position.");
			return;
		}
		// insert at head
		if (position == 0) {
			addToFront(s);
			return;
		}

		Element newElement = new Element(s);
		Element current = head;
		int count = 0;

		// move to node before target position
		while (current != null && count < position - 1) {
			current = current.getNext();
			count++;
		}

		if (current == null) {
			System.out.println("Position out of range.");
			return;
		}

		newElement.setNext(current.getNext());
		current.setNext(newElement);
	}

	/** remove element at the given position (0-based) */
	public void removeAt(int position) {
		if (position < 0 || head == null) {
			System.out.println("Invalid position or empty list.");
			return;
		}

		if (position == 0) {
			head = head.getNext();
			return;
		}

		Element current = head;
		int count = 0;

		// walk to node before the one to remove
		while (current.getNext() != null && count < position - 1) {
			current = current.getNext();
			count++;
		}

		if (current.getNext() == null) {
			System.out.println("Position out of range.");
			return;
		}

		current.setNext(current.getNext().getNext());
	}

	/** count and return number of elements in the list */
	public int length() {
		int count = 0;
		Element current = head;
		while (current != null) {
			count++;
			current = current.getNext();
		}
		return count;
	}

	/** search for a given String value */
	public boolean search(String s) {
		Element current = head;
		while (current != null) {
			if (s == null ? current.getContents() == null : s.equals(current.getContents())) {
				return true;
			}
			current = current.getNext();
		}
		return false;
	}

	/** print list contents in a readable format */
	public void print() {
		if (head == null) {
			System.out.println("List is empty!");
			return;
		}
		Element current = head;
		while (current != null) {
			System.out.print(current.getContents());
			if (current.getNext() != null)
				System.out.print(" -> ");
			current = current.getNext();
		}
		System.out.println();
	}
}
