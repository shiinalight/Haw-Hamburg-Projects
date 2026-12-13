package lab3;

/**
 * Author: Nooshin Pourkamali
 * Date: 25.05.2026
 * Purpose: Internal helper element for class Dequeue.
 * Public methods: none.
 */
class DequeueElement {

    private Node node;
    private DequeueElement previous;
    private DequeueElement next;

    DequeueElement(Node node) {
        this.node = node;          // Save node inside element
        previous = null;
        next = null;
    }

    Node getNode() {
        return node;
    }

    DequeueElement getPrevious() {
        return previous;
    }

    DequeueElement getNext() {
        return next;
    }

    void setPrevious(DequeueElement previous) {
        this.previous = previous;
    }

    void setNext(DequeueElement next) {
        this.next = next;
    }
}
