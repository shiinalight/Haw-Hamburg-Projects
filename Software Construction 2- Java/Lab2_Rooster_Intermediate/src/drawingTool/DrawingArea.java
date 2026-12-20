package drawingTool;

import rooster.Rooster;
import javax.swing.JPanel;
import java.awt.Graphics;

public class DrawingArea extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Rooster rooster = new Rooster();

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        rooster.drawAt(g, 200, 200);
    }
}
