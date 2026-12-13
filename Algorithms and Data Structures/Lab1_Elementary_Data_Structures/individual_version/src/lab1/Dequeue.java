package lab1;

/**
 * Author: Nooshin Pourkamali
 * Date: 2026-04-21
 * Purpose:
 * This class implements a dequeue based on the DLList class.
 * A dequeue allows insertion and deletion at both ends.
 *
 * Public methods:
 * - isEmpty(): checks whether the dequeue is empty
 * - size(): returns the number of elements
 * - addFront(int value): inserts an element at the front
 * - addRear(int value): inserts an element at the rear
 * - removeFront(): removes and returns the front element
 * - removeRear(): removes and returns the rear element
 * - front(): returns the front element without removing it
 * - rear(): returns the rear element without removing it
 * - toStack(): transforms the dequeue into a stack
 * - printDequeue(): prints the dequeue from front to rear
 */
public class Dequeue {

    /**
     * The dequeue does not store nodes directly.
     * Instead, it uses an object of class DLList.
     * This is composition:
     * Dequeue is built on top of DLList.
     */
    private DLList list;

    /**
     * Constructor.
     * Creates an empty dequeue by creating an empty double linked list.
     */
    public Dequeue() {
        list = new DLList();
    }

    /**
     * Checks whether the dequeue is empty.
     *
     * @return true if empty, otherwise false
     */
    public boolean isEmpty() {
        return list.isEmpty();
    }

    /**
     * Returns the number of elements currently stored.
     *
     * @return number of elements
     */
    public int size() {
        return list.size();
    }

    /**
     * Inserts an element at the front of the dequeue.
     * Internally this is the same as addFirst in DLList.
     *
     * @param value integer value to insert
     */
    public void addFront(int value) {
        list.addFirst(value);
    }

    /**
     * Inserts an element at the rear of the dequeue.
     * Internally this is the same as addLast in DLList.
     *
     * @param value integer value to insert
     */
    public void addRear(int value) {
        list.addLast(value);
    }

    /**
     * Removes and returns the front element.
     *
     * @return removed front value
     */
    public int removeFront() {
        return list.removeFirst();
    }

    /**
     * Removes and returns the rear element.
     *
     * @return removed rear value
     */
    public int removeRear() {
        return list.removeLast();
    }

    /**
     * Returns the front element without removing it.
     *
     * @return front value
     */
    public int front() {
        return list.getFirst();
    }

    /**
     * Returns the rear element without removing it.
     *
     * @return rear value
     */
    public int rear() {
        return list.getLast();
    }

    /**
     * Transforms this dequeue into a stack.
     *
     * Logic:
     * - remove elements one by one from the front of the dequeue
     * - store them temporarily in another dequeue so the original can be restored
     * - push each removed value onto the stack
     * - restore the original dequeue from the temporary dequeue
     *
     * Result:
     * The original dequeue stays unchanged,
     * and a new stack is returned.
     *
     * @return stack containing the transformed elements
     */
    public Stack toStack() {
        Dequeue temp;
        Stack stack;
        int value;

        temp = new Dequeue();
        stack = new Stack();

        while (!isEmpty()) {
            value = removeFront();
            temp.addRear(value);
            stack.push(value);
        }

        while (!temp.isEmpty()) {
            addRear(temp.removeFront());
        }

        return stack;
    }

    /**
     * Prints all elements from front to rear.
     * This is useful for testing and demonstration.
     */
    public void printDequeue() {
        list.printList();
    }
}
