package drawingTool;

import java.awt.Graphics;
import javax.swing.JPanel;

public class DrawingArea extends JPanel {

    private static final long serialVersionUID = 1L;

    @Override
    protected void paintComponent(Graphics pen) {
        super.paintComponent(pen);

        // Create and draw the rooster
        Rooster rooster = new Rooster();
        rooster.draw(pen);
        
     // Create and draw the polygon
        PolygonShape polygon = new PolygonShape();
        polygon.draw(pen);
    }
}
