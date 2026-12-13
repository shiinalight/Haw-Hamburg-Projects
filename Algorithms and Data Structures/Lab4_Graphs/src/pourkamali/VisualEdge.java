package pourkamali;

import java.awt.Color;

/**
 * Authors: Björn Gottfried (original), Nooshin Pourkamali (adapted)
 * Date: 2026-06-16
 * Purpose: Draws a single edge between two VisualNodes as a line.
 *          Also supports drawing a highlighted (red) edge for path visualisation.
 * Public methods:
 *   - draw(): draws the edge in black
 *   - drawHighlighted(): draws the edge in red to mark it as part of a path
 */
public class VisualEdge {

    private int x1, y1, x2, y2;

    public VisualEdge(VisualNode sourceNode, VisualNode destinationNode) {
        x1 = sourceNode.getPos().x + (VisualNode.RADIUS / 2);
        y1 = sourceNode.getPos().y + (VisualNode.RADIUS / 2);
        x2 = destinationNode.getPos().x + (VisualNode.RADIUS / 2);
        y2 = destinationNode.getPos().y + (VisualNode.RADIUS / 2);
    }

    public void draw() {
        Canvas.PEN.setColor(Color.BLACK);
        Canvas.PEN.drawLine(x1, y1, x2, y2);
    }

    public void drawHighlighted() {
        Canvas.PEN.setColor(Color.RED);
        Canvas.PEN.drawLine(x1, y1, x2, y2);
    }
}
