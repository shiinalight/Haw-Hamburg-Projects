package pourkamali;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16
 * Purpose: Represents a vertex (node) in the graph.
 * Public methods:
 *   - getId(): returns the integer id of this node
 */
public class Node {

    private int id;

    public Node(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }
}
