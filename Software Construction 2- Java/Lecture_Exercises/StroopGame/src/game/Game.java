package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Game extends JFrame implements ActionListener {
    private static final long serialVersionUID = 1L;

    private JButton redButton, greenButton, blueButton, yellowButton;
    private JLabel colorLabel, infoLabel;
    private final String[] colorNames = {"RED", "GREEN", "BLUE", "YELLOW"};
    private final Color[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW};
    private String currentWord;
    private int currentWordIndex;

    public Game() {
        setTitle("Stroop Effect Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 200);
        setLayout(new BorderLayout(10, 10));

        // Main color word label
        colorLabel = new JLabel("Color", SwingConstants.CENTER);
        colorLabel.setFont(new Font("Arial", Font.BOLD, 32));
        add(colorLabel, BorderLayout.NORTH);

        // Info label (feedback)
        infoLabel = new JLabel("Click the button matching the TEXT (not the color!)", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        add(infoLabel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));

        redButton = makeButton("Red", Color.RED);
        greenButton = makeButton("Green", Color.GREEN);
        blueButton = makeButton("Blue", Color.BLUE);
        yellowButton = makeButton("Yellow", Color.YELLOW);

        buttonPanel.add(redButton);
        buttonPanel.add(greenButton);
        buttonPanel.add(blueButton);
        buttonPanel.add(yellowButton);

        add(buttonPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);

        nextChallenge();
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        if (bg.equals(Color.BLUE)) b.setForeground(Color.WHITE);
        b.addActionListener(this);
        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        JButton src = (JButton) e.getSource();
        String pressed = src.getText().toUpperCase();

        if (pressed.equals(currentWord)) {
            infoLabel.setText("Correct!");
            nextChallenge();
        } else {
            infoLabel.setText("Wrong! Try again.");
        }
    }

    private void nextChallenge() {
        Random rand = new Random();
        // Pick a color word
        currentWordIndex = rand.nextInt(colorNames.length);
        currentWord = colorNames[currentWordIndex];
        // Pick a random color for the text, different from the word
        int colorIndex;
        do {
            colorIndex = rand.nextInt(colors.length);
        } while (colorIndex == currentWordIndex);

        colorLabel.setText(currentWord);
        colorLabel.setForeground(colors[colorIndex]);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Game::new);
    }
}
