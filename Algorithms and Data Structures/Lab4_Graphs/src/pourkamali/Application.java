package pourkamali;

import java.awt.Point;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16
 * Purpose: Entry point of the graph application. Constructs a sample graph,
 *          creates VisualNode and VisualEdge objects for rendering, computes
 *          a path via Graph.somePath(), and highlights it on screen.
 * Public methods:
 *   - draw(): renders the full graph and highlights the computed path
 *   - showPath(): advances the start vertex and recomputes the path (triggered by button)
 */
public class Application {

    private Graph aGraph;
    private ArrayList<VisualNode> visualNodes;
    private ArrayList<VisualEdge> visualEdges;
    private AdjacencyList currentPath;
    private int pathStart;

    public Application() {
        aGraph = new Graph();
        visualNodes = new ArrayList<>();
        visualEdges = new ArrayList<>();
        pathStart = 0;

        // --- define 6 vertices with screen positions ---
        Point[] positions = {
            new Point(400, 100),  // 0
            new Point(650, 250),  // 1
            new Point(550, 480),  // 2
            new Point(250, 480),  // 3
            new Point(150, 250),  // 4
            new Point(400, 320)   // 5  (centre)
        };

        for (int i = 0; i < positions.length; i++) {
            aGraph.add(new Node(i));
            visualNodes.add(new VisualNode(i, positions[i]));
        }

        // --- define edges (u, v, weight) ---
        int[][] edges = {
            {0, 1, 2},
            {0, 4, 3},
            {1, 2, 4},
            {1, 5, 1},
            {2, 3, 2},
            {2, 5, 5},
            {3, 4, 3},
            {3, 5, 2},
            {4, 5, 4},
            {0, 5, 6}
        };

        for (int[] e : edges) {
            aGraph.addEdge(e[0], e[1], e[2]);
            visualEdges.add(new VisualEdge(visualNodes.get(e[0]), visualNodes.get(e[1])));
        }

        // compute initial path: start at vertex 0, length 4
        currentPath = aGraph.somePath(pathStart, 4);
    }

    public void draw() {
        // draw all edges first
        for (VisualEdge ve : visualEdges) {
            ve.draw();
        }

        // highlight path edges in red
        if (currentPath != null) {
            LinkedList<Integer> seq = currentPath.getAdjacencies();
            Integer[] pathArr = seq.toArray(new Integer[0]);
            for (int i = 0; i < pathArr.length - 1; i++) {
                VisualNode nu = visualNodes.get(pathArr[i]);
                VisualNode nv = visualNodes.get(pathArr[i + 1]);
                new VisualEdge(nu, nv).drawHighlighted();
            }
        }

        // draw all nodes on top
        for (VisualNode vn : visualNodes) {
            vn.draw();
        }

        // draw path nodes in red on top
        if (currentPath != null) {
            for (int nodeId : currentPath.getAdjacencies()) {
                visualNodes.get(nodeId).drawHighlighted();
            }
        }

        // draw edge weight labels
        int[][] edges = {
            {0, 1, 2}, {0, 4, 3}, {1, 2, 4}, {1, 5, 1}, {2, 3, 2},
            {2, 5, 5}, {3, 4, 3}, {3, 5, 2}, {4, 5, 4}, {0, 5, 6}
        };
        Canvas.PEN.setColor(java.awt.Color.DARK_GRAY);
        for (int[] e : edges) {
            Point p1 = visualNodes.get(e[0]).getPos();
            Point p2 = visualNodes.get(e[1]).getPos();
            int mx = (p1.x + p2.x) / 2 + VisualNode.RADIUS / 2;
            int my = (p1.y + p2.y) / 2 + VisualNode.RADIUS / 2;
            Canvas.PEN.drawString("w=" + e[2], mx, my);
        }

        // draw path label
        if (currentPath != null) {
            Canvas.PEN.setColor(java.awt.Color.RED);
            Canvas.PEN.drawString("Path from vertex " + pathStart + ": " + currentPath.getAdjacencies(), 20, 30);
        }
    }

    public void showPath() {
        // cycle start vertex through 0..5 so the button visibly does something
        pathStart = (pathStart + 1) % aGraph.numOfVertices();
        currentPath = aGraph.somePath(pathStart, 4);
    }
}
