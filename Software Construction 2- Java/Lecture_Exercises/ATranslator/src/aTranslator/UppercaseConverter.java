package aTranslator;

public class UppercaseConverter extends TextConverter {
    @Override
    protected void process() {
        // Converts the input text to Uppercase and stores in result
        result = text.toUpperCase();
    }

    public static void main(String[] args) {
        new UppercaseConverter().run();
    }
}
