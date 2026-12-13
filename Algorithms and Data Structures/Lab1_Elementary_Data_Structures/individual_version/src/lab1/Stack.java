package lab1;

/**
 * Author: Nooshin Pourkamali
 * Date: 2026-04-21
 * Purpose:
 * This class implements a stack with LIFO principle
 * (Last In, First Out).
 *
 * Public methods:
 * - isEmpty(): checks whether the stack is empty
 * - size(): returns the number of elements
 * - push(int value): puts an element on top
 * - pop(): removes and returns the top element
 * - top(): returns the top element without removing it
 * - toDequeue(): transforms the stack into a dequeue
 * - printStack(): prints the stack from top to bottom
 */
public class Stack {

    /**
     * Inner node class for the stack.
     * Each node stores:
     * - one integer value
     * - a reference to the next node
     *
     * Because a stack only needs access to the top,
     * a single linked structure is enough here.
     */
    private class Node {
        private int value;
        private Node next;

        /**
         * Creates a new node with a given integer value.
         */
        private Node(int value) {
            this.value = value;
            this.next = null;
        }
    }

    /**
     * head points to the current top element of the stack.
     * size stores the number of elements.
     */
    private Node head;
    private int size;

    /**
     * Constructor.
     * Initially the stack is empty.
     */
    public Stack() {
        head = null;
        size = 0;
    }

    /**
     * Checks whether the stack is empty.
     *
     * @return true if empty, otherwise false
     */
    public boolean isEmpty() {
        return head == null;
    }

    /**
     * Returns the number of elements.
     *
     * @return stack size
     */
    public int size() {
        return size;
    }

    /**
     * Pushes a new value onto the top of the stack.
     *
     * Logic:
     * - create a new node
     * - let it point to the current head
     * - make it the new head
     *
     * @param value integer value to push
     */
    public void push(int value) {
        Node n;

        n = new Node(value);
        n.next = head;
        head = n;
        size++;
    }

    /**
     * Removes and returns the top element of the stack.
     *
     * Logic:
     * - read the head value
     * - move head to the next node
     *
     * @return removed top value
     */
    public int pop() {
        int value;

        if (isEmpty()) {
            throw new RuntimeException("Stack is empty.");
        }

        value = head.value;
        head = head.next;
        size--;
        return value;
    }

    /**
     * Returns the top value without removing it.
     *
     * @return top value
     */
    public int top() {
        if (isEmpty()) {
            throw new RuntimeException("Stack is empty.");
        }

        return head.value;
    }

    /**
     * Transforms this stack into a dequeue.
     *
     * Logic:
     * - first move all stack elements into a temporary stack
     *   so that the original order can be reconstructed
     * - then move them back into the original stack
     *   and at the same time insert them into the dequeue
     *
     * Result:
     * The original stack remains unchanged,
     * and a new dequeue is returned.
     *
     * @return dequeue containing the transformed elements
     */
    public Dequeue toDequeue() {
        Stack temp;
        Dequeue dequeue;
        int value;

        temp = new Stack();
        dequeue = new Dequeue();

        while (!isEmpty()) {
            temp.push(pop());
        }

        while (!temp.isEmpty()) {
            value = temp.pop();
            push(value);
            dequeue.addRear(value);
        }

        return dequeue;
    }

    /**
     * Prints the stack from top to bottom.
     * This is useful for testing.
     */
    public void printStack() {
        Node current;

        current = head;

        while (current != null) {
            System.out.print(current.value + " ");
            current = current.next;
        }

        System.out.println();
    }
}
