package pourkamali;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Point;

/**
 * Authors: Nooshin Pourkamali
 * Date: 2026-06-16 (revised 2026-12)
 * Purpose: Entry point of the graph application. Builds a sample graph out of
 *          VisualNodes, computes a path with Graph.somePath() and draws both.
 *          Everything that is drawn is read back from the Graph through its
 *          getters, so the graph data exists in one place only.
 * Public methods:
 *   - draw(): draws the graph, the edge weights and the highlighted path
 *   - showPath(): moves the start vertex on by one and recomputes the path
 */
public class Application {

    private static final int PATH_LENGTH = 4;
    private Graph aGraph;
    private Dimension screenSize;
    private AdjacencyList currentPath;
    private int pathStart;

    public Application(Dimension screenSize) {
        this.screenSize = screenSize;
        aGraph = new Graph();
        // vertex positions relative to the centre of the screen
        int cx = screenSize.width / 2;
        int cy = screenSize.height / 2;
        Point[] positions = {
            new Point(cx, cy - 220),        // 0
            new Point(cx + 250, cy - 70),   // 1
            new Point(cx + 150, cy + 160),  // 2
            new Point(cx - 150, cy + 160),  // 3
            new Point(cx - 250, cy - 70),   // 4
            new Point(cx, cy)               // 5 (centre)
        };
        for (int i = 0; i < positions.length; i++) {
            aGraph.add(new VisualNode(i, positions[i]));
        }
        int[][] edges = {
            {0, 1, 2}, {0, 4, 3}, {1, 2, 4}, {1, 5, 1}, {2, 3, 2},
            {2, 5, 5}, {3, 4, 3}, {3, 5, 2}, {4, 5, 4}, {0, 5, 6}
        };
        for (int[] e : edges) {
            aGraph.addEdge(e[0], e[1], e[2]);
        }
        pathStart = 0;
        currentPath = aGraph.somePath(pathStart, PATH_LENGTH);
    }

    public void draw() {
        drawEdges();
        drawPathEdges();
        drawNodes();
        Canvas.PEN.setColor(Color.RED);
        Canvas.PEN.drawString("Path from vertex " + pathStart + ": " + currentPath.getAdjacencies(), 20, 30);
    }

    public void showPath() {
        pathStart = (pathStart + 1) % aGraph.numOfVertices();
        currentPath = aGraph.somePath(pathStart, PATH_LENGTH);
    }

    private VisualNode visualNode(int id) {
        return (VisualNode) aGraph.getNode(id);
    }

    /** Draws every edge once, with its weight read from the graph. */
    private void drawEdges() {
        for (int u = 0; u < aGraph.numOfVertices(); u++) {
            for (int v : aGraph.getNeighboursFor(u).getAdjacencies()) {
                if (u < v) { // each undirected edge appears in two lists; draw it once
                    new VisualEdge(visualNode(u), visualNode(v)).draw();
                    drawWeight(u, v);
                }
            }
        }
    }

    private void drawWeight(int u, int v) {
        Point p1 = visualNode(u).getPos();
        Point p2 = visualNode(v).getPos();
        int mx = (p1.x + p2.x) / 2 + VisualNode.RADIUS / 2;
        int my = (p1.y + p2.y) / 2 + VisualNode.RADIUS / 2;
        Canvas.PEN.setColor(Color.DARK_GRAY);
        Canvas.PEN.drawString("w=" + aGraph.getWeight(u, v), mx, my);
    }

    private void drawPathEdges() {
        Integer[] path = currentPath.getAdjacencies().toArray(new Integer[0]);
        for (int i = 0; i < path.length - 1; i++) {
            new VisualEdge(visualNode(path[i]), visualNode(path[i + 1])).drawHighlighted();
        }
    }

    private void drawNodes() {
        for (int id = 0; id < aGraph.numOfVertices(); id++) {
            if (currentPath.contains(id)) {
                visualNode(id).drawHighlighted();
            } else {
                visualNode(id).draw();
            }
        }
    }
}
