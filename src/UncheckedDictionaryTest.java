
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class UncheckedDictionaryTest {

    public static void main(String[] args) throws IOException {

        String testFile = "test-unchecked-dictionary.txt";

        Files.deleteIfExists(Paths.get(testFile));

        UncheckedDictionary dictionary =
            new UncheckedDictionary(testFile);

        System.out.println("TEST 1: Adding SHINY");
        System.out.println("Result: " + dictionary.addWord("SHINY"));

        System.out.println("\nTEST 2: Adding SHINY again");
        System.out.println("Result: " + dictionary.addWord("SHINY"));

        System.out.println("\nTEST 3: Adding lowercase apple");
        System.out.println("Result: " + dictionary.addWord("apple"));

        System.out.println("\nTEST 4: Adding invalid word ABC");
        System.out.println("Result: " + dictionary.addWord("ABC"));

        System.out.println("\nTEST 5: Checking word count");
        System.out.println("Count: " + dictionary.getWordCount());

        System.out.println("\nTEST 6: Checking persistence");

        UncheckedDictionary reopened =
            new UncheckedDictionary(testFile);

        System.out.println("SHINY exists: " + reopened.contains("SHINY"));
        System.out.println("APPLE exists: " + reopened.contains("APPLE"));

        System.out.println("\nTESTING COMPLETE.");
    }
}
