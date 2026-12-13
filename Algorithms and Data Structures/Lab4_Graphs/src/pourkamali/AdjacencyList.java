package pourkamali;

import java.util.LinkedList;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16
 * Purpose: Stores the adjacency list of a single vertex as a linked list of neighbour ids.
 * Public methods:
 *   - getId(): returns the vertex id this list belongs to
 *   - add(int neighbour): adds a neighbour id to the list
 *   - getAdjacencies(): returns the full linked list of neighbour ids
 *   - contains(int v): returns true if v is in the list
 *   - size(): returns the number of entries
 */
public class AdjacencyList {

    private int id;
    private LinkedList<Integer> adjacencies;

    public AdjacencyList(int id) {
        this.id = id;
        this.adjacencies = new LinkedList<>();
    }

    public int getId() {
        return id;
    }

    public void add(int neighbour) {
        adjacencies.add(neighbour);
    }

    public LinkedList<Integer> getAdjacencies() {
        return adjacencies;
    }

    public boolean contains(int v) {
        return adjacencies.contains(v);
    }

    public int size() {
        return adjacencies.size();
    }
}
