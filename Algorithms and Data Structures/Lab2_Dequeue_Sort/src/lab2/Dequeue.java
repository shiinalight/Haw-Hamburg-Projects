// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Double-ended queue (Dequeue) built on DLList; provides exactly the
//          six operations defined in the course slides:
//          insert at front/end, watch front/end, delete from front/end
// Public methods: insertToFront, insertToEnd, first, last,
//                 deleteFirstElem, deleteLastElem

package lab2;

public class Dequeue {

    private DLList dllist;

    public Dequeue() {
        this.dllist = new DLList();
    }

    public void insertToFront(int data) {
        dllist.addToFront(data);
    }

    public void insertToEnd(int data) {
        dllist.addToEnd(data);
    }

    public int first() {
        return dllist.peekFirst();
    }

    public int last() {
        return dllist.peekLast();
    }

    public int deleteFirstElem() {
        return dllist.removeFirstElem();
    }

    public int deleteLastElem() {
        return dllist.removeLastElem();
    }

    public boolean isEmpty() {
        return dllist.isEmpty();
    }

    public void print() {
        dllist.print();
    }

}
