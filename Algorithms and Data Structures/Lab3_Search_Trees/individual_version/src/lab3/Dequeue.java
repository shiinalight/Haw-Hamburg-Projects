// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Generic double-ended queue (Dequeue) that stores Node<E> objects;
//          built on DLList<E> and provides an in-order Iterator
// Public methods: insertToFront, insertToEnd, first, last,
//                 deleteFirstElem, deleteLastElem, isEmpty, iterator, print

package lab3;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class Dequeue<E extends Comparable<E>> implements Iterable<Node<E>> {

    private DLList<E> dllist;

    public Dequeue() {
        this.dllist = new DLList<>();
    }

    public void insertToFront(Node<E> node) {
        dllist.addToFront(node);
    }

    public void insertToEnd(Node<E> node) {
        dllist.addToEnd(node);
    }

    public Node<E> first() {
        return dllist.peekFirst();
    }

    public Node<E> last() {
        return dllist.peekLast();
    }

    public Node<E> deleteFirstElem() {
        return dllist.removeFirstElem();
    }

    public Node<E> deleteLastElem() {
        return dllist.removeLastElem();
    }

    public boolean isEmpty() {
        return dllist.isEmpty();
    }

    public void print() {
        dllist.print();
    }

    @Override
    public Iterator<Node<E>> iterator() {
        return new DequeueIterator();
    }

    private class DequeueIterator implements Iterator<Node<E>> {

        private DLListElement<E> current = dllist.getHead();

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public Node<E> next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            Node<E> node = current.getData();
            current = current.getNext();
            return node;
        }

    }

}
