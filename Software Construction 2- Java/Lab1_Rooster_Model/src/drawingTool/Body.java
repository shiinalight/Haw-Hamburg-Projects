package drawingTool;

import java.awt.Color;
import java.awt.Graphics;

public class Body {

    // Body base and highlight positions and dimensions
    private int baseX = 300, baseY = 200, baseWidth = 180, baseHeight = 120;
    private int highlightX = 310, highlightY = 210, highlightWidth = 160, highlightHeight = 100;

 // Sub-parts
    private Head head;
    private Legs legs;
    private TailFeathers feathers;
    private Wing wing;

    public Body() {
        head = new Head();
        legs = new Legs();
        feathers = new TailFeathers();
        wing = new Wing();
    }
    
    public void draw(Graphics g) {
        g.setColor(new Color(204, 102, 0)); // brown-orange
        g.fillOval(baseX, baseY, baseWidth, baseHeight);
        
        g.setColor(new Color(255, 140, 0)); // highlight
        g.fillOval(highlightX, highlightY, highlightWidth, highlightHeight);
      
     // Draw sub-parts
        feathers.draw(g); // behind body
        wing.draw(g);     // wing sits on body
        legs.draw(g);     // legs go below
        head.draw(g);     // head on top
        
    }
}
