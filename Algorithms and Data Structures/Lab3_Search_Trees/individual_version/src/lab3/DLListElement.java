// Authors: Nooshin Pourkamali
// Date: 25.05.2026
// Purpose: Generic node element for DLList<E>; stores a Node<E> with
//          references to the next and previous elements in the list
// Public methods: getData, getPrev, getNext, setPrev, setNext

package lab3;

public class DLListElement<E extends Comparable<E>> {

    private Node<E> data;
    private DLListElement<E> next;
    private DLListElement<E> prev;

    public DLListElement(Node<E> data, DLListElement<E> next, DLListElement<E> prev) {
        this.data = data;
        this.next = next;
        this.prev = prev;
    }

    public Node<E> getData() {
        return data;
    }

    public DLListElement<E> getPrev() {
        return prev;
    }

    public DLListElement<E> getNext() {
        return next;
    }

    public void setPrev(DLListElement<E> prev) {
        this.prev = prev;
    }

    public void setNext(DLListElement<E> next) {
        this.next = next;
    }

}
