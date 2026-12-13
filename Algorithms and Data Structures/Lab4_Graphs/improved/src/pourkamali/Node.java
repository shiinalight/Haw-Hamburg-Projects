package pourkamali;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16 (revised 2026-12)
 * Purpose: Represents a vertex of the graph. Holds only what the graph logic
 *          needs: the vertex id.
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
