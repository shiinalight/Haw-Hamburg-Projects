// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Generic doubly linked list used as the internal base structure for
//          Dequeue<E>; supports insertion and removal at both ends
// Public methods: addToFront, addToEnd, removeFirstElem, removeLastElem,
//                 peekFirst, peekLast, isEmpty, getHead, print

package lab3;

public class DLList<E extends Comparable<E>> {

    private DLListElement<E> head;
    private DLListElement<E> tail;

    public DLList() {
        this.head = null;
        this.tail = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public DLListElement<E> getHead() {
        return head;
    }

    public void addToFront(Node<E> data) {
        DLListElement<E> oldHead = head;
        DLListElement<E> element = new DLListElement<>(data, oldHead, null);
        if (isEmpty()) {
            tail = element;
        } else {
            oldHead.setPrev(element);
        }
        head = element;
    }

    public void addToEnd(Node<E> data) {
        DLListElement<E> oldTail = tail;
        DLListElement<E> element = new DLListElement<>(data, null, oldTail);
        if (isEmpty()) {
            head = element;
        } else {
            oldTail.setNext(element);
        }
        tail = element;
    }

    public Node<E> removeFirstElem() {
        Node<E> savedData = head.getData();
        head = head.getNext();
        if (isEmpty()) {
            tail = null;
        } else {
            head.setPrev(null);
        }
        return savedData;
    }

    public Node<E> removeLastElem() {
        Node<E> savedData = tail.getData();
        if (tail.getPrev() == null) {
            head = null;
            tail = null;
        } else {
            tail = tail.getPrev();
            tail.setNext(null);
        }
        return savedData;
    }

    public Node<E> peekFirst() {
        return head.getData();
    }

    public Node<E> peekLast() {
        return tail.getData();
    }

    public void print() {
        DLListElement<E> current = head;
        if (isEmpty()) {
            System.out.println("List is empty");
        } else {
            while (current != null) {
                System.out.print(current.getData().getKey() + " ");
                current = current.getNext();
            }
            System.out.println();
        }
    }

}
