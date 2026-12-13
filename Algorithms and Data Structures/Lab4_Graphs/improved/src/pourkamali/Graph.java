package pourkamali;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16 (revised 2026-12)
 * Purpose: Represents an undirected weighted graph using adjacency lists (Group 1).
 *          Each vertex has its own AdjacencyList stored in an AdjacencyLists collection.
 *          Edge weights are stored in a separate 2D array.
 * Public methods:
 *   - Graph(): creates an empty graph
 *   - add(Node n): adds a vertex and initialises its adjacency list
 *   - addEdge(int u, int v, int weight): adds a weighted undirected edge between u and v
 *   - getNeighboursFor(int v): returns the AdjacencyList of vertex v
 *   - numOfVertices(): returns the total number of vertices
 *   - numOfEdges(): returns the total number of edges
 *   - getWeight(int u, int v): returns the weight of the edge between u and v
 *   - somePath(int u, int length): returns an AdjacencyList holding a path of the
 *                                   given length starting from vertex u
 *   - getNode(int id): returns the Node with the given id
 */
public class Graph {

    private static final int MAX_VERTICES = 20;
    private AdjacencyLists neighboursLists;
    private Node[] nodes;
    private int nodeCount;
    private int[][] weights;

    public Graph() {
        neighboursLists = new AdjacencyLists();
        nodes = new Node[MAX_VERTICES];
        weights = new int[MAX_VERTICES][MAX_VERTICES];
        nodeCount = 0;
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
        return count / 2; // every undirected edge is stored in two lists
    }

    public int getWeight(int u, int v) {
        return weights[u][v];
    }

    /**
     * Walks a path of the given length starting at vertex u.
     * At each step it takes the first neighbour that has not been visited yet.
     * If every neighbour was already visited, it falls back to the first
     * neighbour, so the walk can still continue.
     * The returned AdjacencyList has the start vertex as id and the whole
     * sequence of visited vertices as its entries.
     */
    public AdjacencyList somePath(int u, int length) {
        AdjacencyList path = new AdjacencyList(u);
        boolean[] visited = new boolean[nodeCount];
        int current = u;
        path.add(u);
        visited[u] = true;
        for (int step = 0; step < length; step++) {
            AdjacencyList neighbours = getNeighboursFor(current);
            int next = -1;
            for (int nb : neighbours.getAdjacencies()) {
                if (!visited[nb]) {
                    next = nb;
                    break;
                }
            }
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

    public Node getNode(int id) {
        return nodes[id];
    }
}
