package pourkamali;

import java.awt.Color;
import java.awt.Point;

/**
 * Authors: Björn Gottfried (original), Nooshin Pourkamali (adapted)
 * Date: 2026-06-16 (revised 2026-12)
 * Purpose: A Node that can also draw itself: it inherits the id from Node and
 *          adds a screen position. Because it is a Node, it can be added to the
 *          Graph directly, and the Graph never needs to know about drawing.
 * Public methods:
 *   - draw(): draws the node as a blue circle with its id
 *   - drawHighlighted(): draws the node in red to mark it as part of a path
 *   - getPos(): returns the screen position of this node
 */
public class VisualNode extends Node {

    protected static final int RADIUS = 40;
    private Point position;

    public VisualNode(int id, Point position) {
        super(id);
        this.position = position;
    }

    public void draw() {
        drawCircle(Color.BLUE);
    }

    public void drawHighlighted() {
        drawCircle(Color.RED);
    }

    public Point getPos() {
        return position;
    }

    private void drawCircle(Color fill) {
        Canvas.PEN.setColor(fill);
        Canvas.PEN.fillOval(position.x, position.y, RADIUS, RADIUS);
        Canvas.PEN.setColor(Color.WHITE);
        Canvas.PEN.drawString("" + getId(), position.x + 15, position.y + 25);
    }
}
