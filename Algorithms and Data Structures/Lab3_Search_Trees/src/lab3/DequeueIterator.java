package lab3;

/**
 
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Iterator for class Dequeue.
 * Public methods: hasNext, next.
 */

import java.util.Iterator;

public class DequeueIterator implements Iterator<Node> {

    private DequeueElement current;

    public DequeueIterator(DequeueElement first) {
        current = first;
    }

    @Override
    public boolean hasNext() {
        return current != null; // True if element exists
    }

    @Override
    public Node next() {

        Node node = current.getNode(); // Save current node

        current = current.getNext(); // Move iterator forward

        return node;
    }
}