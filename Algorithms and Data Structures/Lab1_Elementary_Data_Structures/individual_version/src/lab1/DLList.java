package lab1;

/**
 * Author: Nooshin Pourkamali
 * Date: 2026-04-21
 * Purpose:
 * This class implements a double linked list.
 * It is used as the base data structure for the Dequeue class.
 *
 * Public methods:
 * - isEmpty(): checks whether the list is empty
 * - size(): returns the number of elements
 * - addFirst(int value): inserts a value at the front
 * - addLast(int value): inserts a value at the rear
 * - removeFirst(): removes and returns the first element
 * - removeLast(): removes and returns the last element
 * - getFirst(): returns the first element
 * - getLast(): returns the last element
 * - printList(): prints the list from front to rear
 */
public class DLList {

    /**
     * Inner node class.
     * Each node stores:
     * - one integer value
     * - a reference to the next node
     * - a reference to the previous node
     *
     * Because this is a double linked list, each node knows both directions.
     */
    private class Node {
        private int value;
        private Node next;
        private Node prev;

        /**
         * Creates a new node with the given integer value.
         * At the beginning, next and prev are null.
         */
        private Node(int value) {
            this.value = value;
            this.next = null;
            this.prev = null;
        }
    }

    /**
     * head points to the first element of the list.
     * tail points to the last element of the list.
     * size stores the number of elements currently in the list.
     */
    private Node head;
    private Node tail;
    private int size;

    /**
     * Constructor.
     * At the beginning the list is empty:
     * - no head
     * - no tail
     * - size = 0
     */
    public DLList() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Checks whether the list is empty.
     *
     * @return true if the list has no elements, otherwise false
     */
    public boolean isEmpty() {
        return head == null;
    }

    /**
     * Returns the number of stored elements.
     *
     * @return current size of the list
     */
    public int size() {
        return size;
    }

    /**
     * Inserts a new element at the front of the list.
     *
     * Case 1: the list is empty
     * -> the new node becomes both head and tail
     *
     * Case 2: the list already contains elements
     * -> the new node is linked before the current head
     * -> then head is updated
     *
     * @param value integer value to insert
     */
    public void addFirst(int value) {
        Node n;

        n = new Node(value);

        if (isEmpty()) {
            head = n;
            tail = n;
        } else {
            n.next = head;
            head.prev = n;
            head = n;
        }

        size++;
    }

    /**
     * Inserts a new element at the rear of the list.
     *
     * Case 1: the list is empty
     * -> the new node becomes both head and tail
     *
     * Case 2: the list already contains elements
     * -> the new node is linked after the current tail
     * -> then tail is updated
     *
     * @param value integer value to insert
     */
    public void addLast(int value) {
        Node n;

        n = new Node(value);

        if (isEmpty()) {
            head = n;
            tail = n;
        } else {
            tail.next = n;
            n.prev = tail;
            tail = n;
        }

        size++;
    }

    /**
     * Removes and returns the first element of the list.
     *
     * Case 1: the list is empty
     * -> runtime exception
     *
     * Case 2: there is exactly one element
     * -> after removal the list becomes empty
     *
     * Case 3: there are several elements
     * -> head moves one step to the right
     * -> new head gets prev = null
     *
     * @return removed value from the front
     */
    public int removeFirst() {
        int value;

        if (isEmpty()) {
            throw new RuntimeException("List is empty.");
        }

        value = head.value;

        if (head == tail) {
            head = null;
            tail = null;
        } else {
            head = head.next;
            head.prev = null;
        }

        size--;
        return value;
    }

    /**
     * Removes and returns the last element of the list.
     *
     * Case 1: the list is empty
     * -> runtime exception
     *
     * Case 2: there is exactly one element
     * -> after removal the list becomes empty
     *
     * Case 3: there are several elements
     * -> tail moves one step to the left
     * -> new tail gets next = null
     *
     * @return removed value from the rear
     */
    public int removeLast() {
        int value;

        if (isEmpty()) {
            throw new RuntimeException("List is empty.");
        }

        value = tail.value;

        if (head == tail) {
            head = null;
            tail = null;
        } else {
            tail = tail.prev;
            tail.next = null;
        }

        size--;
        return value;
    }

    /**
     * Returns the first element without removing it.
     *
     * @return value at the front
     */
    public int getFirst() {
        if (isEmpty()) {
            throw new RuntimeException("List is empty.");
        }

        return head.value;
    }

    /**
     * Returns the last element without removing it.
     *
     * @return value at the rear
     */
    public int getLast() {
        if (isEmpty()) {
            throw new RuntimeException("List is empty.");
        }

        return tail.value;
    }

    /**
     * Prints the whole list from front to rear.
     * This is useful for testing.
     */
    public void printList() {
        Node current;

        current = head;

        while (current != null) {
            System.out.print(current.value + " ");
            current = current.next;
        }

        System.out.println();
    }
}
