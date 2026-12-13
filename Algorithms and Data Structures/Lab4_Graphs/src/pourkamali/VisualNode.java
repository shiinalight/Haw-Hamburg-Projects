package pourkamali;

import java.awt.Color;
import java.awt.Point;

/**
 * Authors: Björn Gottfried (original), Nooshin Pourkamali (adapted)
 * Date: 2026-06-16
 * Purpose: Draws a single graph vertex as a filled circle with its id label.
 * Public methods:
 *   - draw(): draws the node using the shared Canvas.PEN graphics context
 *   - drawHighlighted(): draws the node in red to indicate it is part of a path
 *   - getPos(): returns the screen position of this node
 *   - getId(): returns the vertex id
 */
public class VisualNode {

    protected final static int RADIUS = 40;
    private int id;
    private Point position;

    public VisualNode(int id, Point position) {
        this.id = id;
        this.position = position;
    }

    public void draw() {
        Canvas.PEN.setColor(Color.BLUE);
        Canvas.PEN.fillOval(position.x, position.y, RADIUS, RADIUS);
        Canvas.PEN.setColor(Color.WHITE);
        Canvas.PEN.drawString("" + id, position.x + 15, position.y + 25);
    }

    public void drawHighlighted() {
        Canvas.PEN.setColor(Color.RED);
        Canvas.PEN.fillOval(position.x, position.y, RADIUS, RADIUS);
        Canvas.PEN.setColor(Color.WHITE);
        Canvas.PEN.drawString("" + id, position.x + 15, position.y + 25);
    }

    public Point getPos() {
        return position;
    }

    public int getId() {
        return id;
    }
}
