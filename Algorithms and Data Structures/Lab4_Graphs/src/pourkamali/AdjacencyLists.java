package pourkamali;

import java.util.ArrayList;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16
 * Purpose: Holds one AdjacencyList per vertex; represents the full adjacency lists
 *          structure of the graph (Group 1).
 * Public methods:
 *   - AdjacencyLists(): creates an empty collection
 *   - add(AdjacencyList list): appends a new adjacency list
 *   - get(int index): returns the AdjacencyList at position index
 *   - size(): returns the number of lists stored
 */
public class AdjacencyLists {

    private ArrayList<AdjacencyList> neighbourList;

    public AdjacencyLists() {
        this.neighbourList = new ArrayList<>();
    }

    public void add(AdjacencyList list) {
        neighbourList.add(list);
    }

    public AdjacencyList get(int index) {
        return neighbourList.get(index);
    }

    public int size() {
        return neighbourList.size();
    }
}
