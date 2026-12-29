
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class WordDatabase {

    private final List<String> words;

    private WordDatabase(List<String> words) {
        this.words = Collections.unmodifiableList(words);
    }

    public static WordDatabase load(String filePath) throws IOException {

        List<String> lines = Files.readAllLines(
            Paths.get(filePath),
            StandardCharsets.UTF_8
        );

        Set<String> validWords = new LinkedHashSet<>();

        for (String line : lines) {

            String word = line.trim().toUpperCase(Locale.ROOT);

            if (word.length() != 5) {
                continue;
            }

            if (word.matches("[A-Z]{5}")) {
                validWords.add(word);
            }
        }

        return new WordDatabase(new ArrayList<>(validWords));
    }

    public List<String> getWords() {
        return words;
    }

    public int getWordCount() {
        return words.size();
    }

    public boolean contains(String word) {
        if (word == null) {
            return false;
        }

        return words.contains(word.toUpperCase(Locale.ROOT));
    }
}
