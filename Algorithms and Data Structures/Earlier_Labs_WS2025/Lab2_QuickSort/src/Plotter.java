import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Shows the keys of the list as a bar chart, so each sorting step can be watched. */
public class Plotter extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int BAR_GAP = 4;
    private List<Integer> keys = new ArrayList<>();

    public Plotter(String title) {
        setPreferredSize(new Dimension(600, 300));
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.add(this);
        frame.pack();
        frame.setVisible(true);
    }

    public void plot(List<Node> data) {
        List<Integer> snapshot = new ArrayList<>();
        for (Node n : data) {
            snapshot.add(n.getKey());
        }
        SwingUtilities.invokeLater(() -> {
            keys = snapshot;
            repaint();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (keys.isEmpty()) {
            return;
        }
        int max = keys.stream().mapToInt(Integer::intValue).max().orElse(1);
        int barWidth = Math.max(1, getWidth() / keys.size() - BAR_GAP);
        g.setColor(new Color(70, 110, 180));
        for (int i = 0; i < keys.size(); i++) {
            int h = (int) ((double) keys.get(i) / Math.max(1, max) * (getHeight() - 20));
            g.fillRect(i * (barWidth + BAR_GAP), getHeight() - h, barWidth, h);
        }
    }
}
