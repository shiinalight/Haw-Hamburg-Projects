package sorting_algo;


public class Element {
	
	private int data;
	private Element next;
	private Element prev;
	
	public Element(int data, Element next, Element prev){
		this.data = data;
		this.next = next;
		this.prev = prev;
	}
	
	public int getData() {
		return data;
	}
	
	public Element getPrev() {
		return prev;
	}
	
	public Element getNext() {
		return next;
	}
	
	public void setPrev(Element prev) {
		this.prev = prev;
	}
	
	public void setNext(Element next) {
		this.next = next; 
	}
	
	
	

}