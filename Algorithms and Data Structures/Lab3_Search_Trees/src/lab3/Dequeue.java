package lab3;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Dequeue implementation which stores nodes instead of simple data items.
 * Public methods: addFirst, addLast, removeFirst, removeLast, peekFirst, peekLast, isEmpty, size, clear, iterator.
 */
public class Dequeue implements Iterable<Node> {

    private DequeueElement first;
    private DequeueElement last;
    private int size;

    public Dequeue() {
        first = null;
        last = null;
        size = 0;
    }

    public void addFirst(Node node) {
        DequeueElement element = new DequeueElement(node);

        if (isEmpty()) {
            first = element;
            last = element;
        } else {
            element.setNext(first);
            first.setPrevious(element);
            first = element;
        }

        size++;
    }

    public void addLast(Node node) {
        DequeueElement element = new DequeueElement(node);

        if (isEmpty()) {
            first = element;
            last = element;
        } else {
            last.setNext(element);
            element.setPrevious(last);
            last = element;
        }

        size++;
    }

    public Node removeFirst() {
        if (isEmpty()) {
            return null;
        }

        Node node = first.getNode();
        first = first.getNext();

        if (first == null) {
            last = null;
        } else {
            first.setPrevious(null);
        }

        size--;
        return node;
    }

    public Node removeLast() {
        if (isEmpty()) {
            return null;
        }

        Node node = last.getNode();
        last = last.getPrevious();

        if (last == null) {
            first = null;
        } else {
            last.setNext(null);
        }

        size--;
        return node;
    }

    public Node peekFirst() {
        if (isEmpty()) {
            return null;
        }

        return first.getNode();
    }

    public Node peekLast() {
        if (isEmpty()) {
            return null;
        }

        return last.getNode();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public void clear() {
        first = null;
        last = null;
        size = 0;
    }

    @Override
    public DequeueIterator iterator() {
        return new DequeueIterator(first);
    }
    

}
