import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public class UncheckedDictionary {

    private final Path filePath;
    private final Set<String> words;

    public UncheckedDictionary(String filePath) throws IOException {

        this.filePath = Paths.get(filePath);
        this.words = new LinkedHashSet<>();

        Path parent = this.filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        if (!Files.exists(this.filePath)) {
            Files.createFile(this.filePath);
        }

        loadWords();
    }

    private void loadWords() throws IOException {

        for (String line : Files.readAllLines(
                filePath, StandardCharsets.UTF_8)) {

            String word = normalize(line);

            if (isValidWord(word)) {
                words.add(word);
            }
        }
    }

    public synchronized boolean addWord(String input)
            throws IOException {

        if (input == null) {
            return false;
        }

        String word = normalize(input);

        if (!isValidWord(word)) {
            return false;
        }

        if (words.contains(word)) {
            return false;
        }

        Files.write(
            filePath,
            (word + System.lineSeparator()).getBytes(
                StandardCharsets.UTF_8
            ),
            StandardOpenOption.APPEND
        );

        words.add(word);

        return true;
    }

    public synchronized boolean contains(String input) {

        if (input == null) {
            return false;
        }

        return words.contains(normalize(input));
    }

public synchronized List<String> getWords() {
    return new ArrayList<>(words);
}

    public synchronized int getWordCount() {
        return words.size();
    }

    private String normalize(String word) {
        return word.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isValidWord(String word) {
        return word.matches("[A-Z]{5}");
    }
}
