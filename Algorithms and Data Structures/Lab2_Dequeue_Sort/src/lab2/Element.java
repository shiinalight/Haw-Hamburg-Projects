// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Node element for a doubly linked list; stores integer data with
//          references to the next and previous nodes
// Public methods: getData, getPrev, getNext, setPrev, setNext

package lab2;

public class Element {          //attribute for the doubly linked list

    private int data;
    private Element next;
    private Element prev;

    public Element(int data, Element next, Element prev) {     //constructor for the element
        this.data = data;
        this.next = next;
        this.prev = prev;
    }

    public int getData() {      //getter methods
        return data;
    }

    public Element getPrev() {
        return prev;
    }

    public Element getNext() {
        return next;
    }

    public void setPrev(Element prev) {     //setter methods
        this.prev = prev;
    }

    public void setNext(Element next) {
        this.next = next;
    }

}
