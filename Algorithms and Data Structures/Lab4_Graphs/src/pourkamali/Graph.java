package pourkamali;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16
 * Purpose: Represents an undirected weighted graph using adjacency lists (Group 1).
 *          Each vertex has its own AdjacencyList stored in an AdjacencyLists collection.
 *          Edge weights are stored in a separate parallel 2D array.
 * Public methods:
 *   - Graph(): creates an empty graph
 *   - add(Node n): adds a vertex and initialises its adjacency list
 *   - addEdge(int u, int v, int weight): adds a weighted undirected edge between u and v
 *   - getNeighboursFor(int v): returns the AdjacencyList of vertex v
 *   - numOfVertices(): returns the total number of vertices
 *   - numOfEdges(): returns the total number of edges
 *   - getWeight(int u, int v): returns the weight of edge between u and v
 *   - somePath(int u, int length): returns an AdjacencyList representing a path
 *                                   of given length starting from vertex u
 *   - getNode(int index): returns the Node at the given index
 */
public class Graph {

    private static final int MAX_VERTICES = 20;

    private AdjacencyLists neighboursLists;
    private Node[] nodes;
    private int nodeCount;
    private int[][] weights;

    public Graph() {
        this.neighboursLists = new AdjacencyLists();
        this.nodes = new Node[MAX_VERTICES];
        this.weights = new int[MAX_VERTICES][MAX_VERTICES];
        this.nodeCount = 0;
    }

    public void add(Node n) {
        nodes[nodeCount] = n;
        nodeCount++;
        neighboursLists.add(new AdjacencyList(n.getId()));
    }

    public void addEdge(int u, int v, int weight) {
        neighboursLists.get(u).add(v);
        neighboursLists.get(v).add(u);
        weights[u][v] = weight;
        weights[v][u] = weight;
    }

    public AdjacencyList getNeighboursFor(int v) {
        return neighboursLists.get(v);
    }

    public int numOfVertices() {
        return nodeCount;
    }

    public int numOfEdges() {
        int count = 0;
        for (int i = 0; i < nodeCount; i++) {
            count += neighboursLists.get(i).size();
        }
        return count / 2; // each edge stored twice (undirected)
    }

    public int getWeight(int u, int v) {
        return weights[u][v];
    }

    /**
     * Generates a path of the given length starting from vertex u.
     * Algorithm: at each step, pick the first unvisited neighbour from the
     * adjacency list; if all neighbours are visited, fall back to the first
     * neighbour overall (allows revisiting).
     * The result is an AdjacencyList whose id is the start vertex and whose
     * adjacencies contain the full sequence of visited vertices.
     */
    public AdjacencyList somePath(int u, int length) {
        AdjacencyList path = new AdjacencyList(u);
        path.add(u);
        boolean[] visited = new boolean[nodeCount];
        visited[u] = true;
        int current = u;
        for (int step = 0; step < length; step++) {
            AdjacencyList neighbours = getNeighboursFor(current);
            int next = -1;
            for (int nb : neighbours.getAdjacencies()) {
                if (!visited[nb]) {
                    next = nb;
                    break;
                }
            }
            // fallback: revisit first neighbour if all visited
            if (next == -1 && neighbours.size() > 0) {
                next = neighbours.getAdjacencies().getFirst();
            }
            if (next == -1) {
                break;
            }
            path.add(next);
            visited[next] = true;
            current = next;
        }
        return path;
    }

    public Node getNode(int index) {
        return nodes[index];
    }
}
