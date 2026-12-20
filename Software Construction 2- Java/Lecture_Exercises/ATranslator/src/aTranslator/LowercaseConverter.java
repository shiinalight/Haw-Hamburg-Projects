package aTranslator;

public class LowercaseConverter extends TextConverter {
    @Override
    protected void process() {
        // Converts the input text to lowercase and stores in result
        result = text.toLowerCase();
    }

    public static void main(String[] args) {
        new LowercaseConverter().run();
    }
}
