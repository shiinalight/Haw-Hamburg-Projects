package aTranslator;

import javax.swing.JOptionPane;


public abstract class TextConverter {
    protected String text;      // the input text
    protected String result;    // the output/result text

    public void run() {
        text = textInput();
        process();
        textOutput();
    }

    // Each subclass must implement its translation/processing logic here
    protected abstract void process();

    private String textInput() {
        return JOptionPane.showInputDialog("Give me a text:");
    }

    private void textOutput() {
        JOptionPane.showMessageDialog(null, result);
    }
}
