// Author: Faizul Ahmed Robin
// Date: 23.04.2026
// Purpose: Sorts integer data using only Dequeue instances as temporary storage;
//          implements a selection-sort-style algorithm over dequeues
// Public methods: sort, print

package lab2;

public class Sort {

    private Dequeue sorted;
    private Dequeue unsorted;

    public Sort(int[] data) {
        this.sorted = new Dequeue();
        this.unsorted = new Dequeue();
        for (int value : data) {
            unsorted.insertToEnd(value);
        }
    }

    /**
     * Sorts the data by repeatedly finding the minimum in the unsorted dequeue
     * and appending it to the sorted dequeue.
     *
     * Algorithm idea (dequeue-based selection sort):
     *   While unsorted is not empty:
     *     1. Scan all elements to find the minimum value,
     *        preserving all elements in a temporary dequeue.
     *     2. Remove that minimum from unsorted.
     *     3. Append minimum to sorted.
     */
    public void sort() {
        while (!unsorted.isEmpty()) {
            int min = findMin();
            removeFirst(min);
            sorted.insertToEnd(min);
        }
    }

    private int findMin() {
        Dequeue temp = new Dequeue();
        int min = unsorted.deleteFirstElem();
        temp.insertToEnd(min);
        while (!unsorted.isEmpty()) {
            int current = unsorted.deleteFirstElem();
            if (current < min) {
                min = current;
            }
            temp.insertToEnd(current);
        }
        while (!temp.isEmpty()) {
            unsorted.insertToEnd(temp.deleteFirstElem());
        }
        return min;
    }

    private void removeFirst(int value) {
        Dequeue temp = new Dequeue();
        boolean removed = false;
        while (!unsorted.isEmpty()) {
            int current = unsorted.deleteFirstElem();
            if (!removed && current == value) {
                removed = true;
            } else {
                temp.insertToEnd(current);
            }
        }
        while (!temp.isEmpty()) {
            unsorted.insertToEnd(temp.deleteFirstElem());
        }
    }

    public void print() {
        sorted.print();
    }

}
