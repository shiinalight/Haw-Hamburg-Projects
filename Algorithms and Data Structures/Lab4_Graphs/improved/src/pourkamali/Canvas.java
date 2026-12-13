package pourkamali;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Authors: Björn Gottfried (original), Nooshin Pourkamali (adapted)
 * Date: 2026-06-16 (revised 2026-12)
 * Purpose: Provides a Swing window with a drawing panel and a button that
 *          moves the path to the next start vertex.
 * Public methods:
 *   - main(String[] args): launches the application window
 */
@SuppressWarnings("serial")
public class Canvas extends JFrame implements ActionListener {

    public static Graphics PEN;
    private CanvasPanel canvasPanel;
    private Application myApp;
    private JButton button;

    private class CanvasPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics pen) {
            super.paintComponent(pen);
            PEN = pen;
            myApp.draw();
        }
    }

    public Canvas(String title) {
        super(title);
        Dimension screenSize = getToolkit().getScreenSize();
        setLayout(new BorderLayout());
        myApp = new Application(screenSize);
        add(canvasPanel = new CanvasPanel(), BorderLayout.CENTER);
        button = new JButton("Show Path");
        button.addActionListener(this);
        add(button, BorderLayout.WEST);
        setBounds(0, 0, screenSize.width, screenSize.height);
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == button) {
            myApp.showPath();
            canvasPanel.repaint();
        }
    }

    public static void main(String[] args) {
        new Canvas("A Graph – pourkamali");
    }
}
