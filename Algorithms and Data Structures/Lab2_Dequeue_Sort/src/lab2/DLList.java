// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Doubly linked list used as the internal base structure for Dequeue;
//          supports insertion and removal at both ends
// Public methods: addToFront, addToEnd, removeFirstElem, removeLastElem,
//                 peekFirst, peekLast, isEmpty, print

package lab2;

public class DLList {

    private Element head;
    private Element tail;

    public DLList() {
        this.head = null;
        this.tail = null;
    }

    public boolean isEmpty() {
        if (head == null) {
            return true;
        } else {
            return false;
        }
    }

    public void addToFront(int data) {
        Element oldHead = head;
        Element element = new Element(data, oldHead, null);
        if (isEmpty()) {
            tail = element;
        } else {
            oldHead.setPrev(element);
        }
        head = element;
    }

    public void addToEnd(int data) {
        Element oldTail = tail;
        Element element = new Element(data, null, oldTail);
        if (isEmpty()) {
            head = element;
        } else {
            oldTail.setNext(element);
        }
        tail = element;
    }

    public int removeFirstElem() {
        int savedData = head.getData();
        head = head.getNext();
        if (isEmpty()) {
            tail = null;
        } else {
            head.setPrev(null);
        }
        return savedData;
    }

    public int removeLastElem() {
        int savedData = tail.getData();
        if (tail.getPrev() == null) {
            head = null;
            tail = null;
        } else {
            tail = tail.getPrev();
            tail.setNext(null);
        }
        return savedData;
    }

    public int peekFirst() {
        return head.getData();
    }

    public int peekLast() {
        return tail.getData();
    }

    public void print() {
        Element current = head;
        if (isEmpty()) {
            System.out.println("List is empty");
        } else {
            while (current != null) {
                System.out.print(current.getData() + " ");
                current = current.getNext();
            }
            System.out.println();
        }
    }

}
