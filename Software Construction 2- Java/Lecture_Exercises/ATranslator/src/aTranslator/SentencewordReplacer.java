package aTranslator;

import java.util.HashMap;
import java.util.Map;

public class SentencewordReplacer extends TextConverter {
    private static final Map<String, String> dictionary = new HashMap<>();
    static {
        dictionary.put("hello", "سلام");
        dictionary.put("my", "من");
        dictionary.put("name", "اسم");
        dictionary.put("is", "است");
        dictionary.put("cat", "گربه");
        dictionary.put("dog", "سگ");
        // ... add more
    }

    @Override
    protected void process() {
        StringBuilder sb = new StringBuilder();
        for (String word : text.trim().toLowerCase().split("\\s+")) {
            sb.append(dictionary.getOrDefault(word, word)).append(" ");
        }
        result = sb.toString().trim();
    }

    public static void main(String[] args) {
        new SentencewordReplacer().run();
    }
}
