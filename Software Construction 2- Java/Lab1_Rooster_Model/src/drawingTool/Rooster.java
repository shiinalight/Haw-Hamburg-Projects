package drawingTool;

import java.awt.Graphics;

public class Rooster {

	private BeakBottom beakBottom;
	private BeakTop beakTop;
    private Body body;
    private Claws claws;
    private Comb comb;
    private Eye eye;
    private Head head;
    private Legs legs;
    private TailFeathers tail;
    private Wing wing;

    public Rooster() {
    	beakBottom = new BeakBottom();
    	beakTop = new BeakTop();
        body = new Body();
        claws= new Claws();
        comb = new Comb();
        eye  = new Eye();
        head = new Head();
        legs = new Legs();
        tail = new TailFeathers();
        wing = new Wing();
    }

    public void draw(Graphics g) {
    	beakBottom.draw(g);
    	beakTop.draw(g);
        body.draw(g);
        claws.draw(g);
        comb.draw(g);
        eye.draw(g);
        head.draw(g);
        legs.draw(g);
        tail.draw(g);
        wing.draw(g);
    }
}
