package helloWorldGUI;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.Color; // Added for better label visibility

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField tfName;
    private JLabel lbWelcome;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    MainFrame frame = new MainFrame();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public MainFrame() {
        setTitle("Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 450, 300);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null); //Using null layout, we need to set Bounds

        JLabel lblNewLabel = new JLabel("Name");
        lblNewLabel.setBounds(10, 10, 61, 16); // Set the position of the label
        contentPane.add(lblNewLabel);

        tfName = new JTextField();
        tfName.setBounds(75, 10, 298, 26); //Corrected the Y position.
        contentPane.add(tfName);
        tfName.setColumns(10);

        lbWelcome = new JLabel("");
        lbWelcome.setBounds(75, 100, 300, 26); // Increased size and changed Y to 100
        lbWelcome.setForeground(Color.BLUE);  //Added color to the label.
        contentPane.add(lbWelcome);

        JButton btnOK = new JButton("OK");
        btnOK.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = tfName.getText();
                lbWelcome.setText("Hello " + text); // Corrected the string concatenation
            }
        });
        btnOK.setBounds(75, 50, 298, 26); // Changed Y position
        contentPane.add(btnOK);
    }
}
