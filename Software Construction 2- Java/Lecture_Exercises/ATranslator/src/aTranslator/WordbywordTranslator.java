package aTranslator;

import java.util.HashMap;
import java.util.Map;

public class WordbywordTranslator extends TextConverter {
    private static final Map<String, String> dictionary = new HashMap<>();

    static {
        // Add your word mappings here
        dictionary.put("hello", "سلام");
        dictionary.put("world", "دنیا");
        dictionary.put("cat", "گربه");
        dictionary.put("dog", "سگ");
        dictionary.put("how are you", "چطوری");
        // ... add more as needed
    }

    @Override
    protected void process() {
        // Default to just output the original text
        String lower = text.trim().toLowerCase();
        result = dictionary.getOrDefault(lower, "Translation not found: " + text);
    }

    public static void main(String[] args) {
        new WordbywordTranslator().run();
    }
}
