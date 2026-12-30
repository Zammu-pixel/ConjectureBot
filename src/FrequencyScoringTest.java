
import java.util.Arrays;
import java.util.List;

public class FrequencyScoringTest {

    public static void main(String[] args) {

        WordleEngine engine = new WordleEngine();
        GuessOptimizer optimizer = new GuessOptimizer(engine);

        List<String> possibleAnswers = Arrays.asList(
            "EAGER",
            "ELDER",
            "EVENT",
            "EPOCH",
            "OTHER"
        );

        List<String> allowedGuesses = Arrays.asList(
            "EERIE",
            "EATER"
        );

        String result = optimizer.chooseGuess(
            possibleAnswers,
            allowedGuesses,
            GuessOptimizer.Strategy.FREQUENCY
        );

        System.out.println("CONJECTUREBOT - REPEATED LETTER TEST");
        System.out.println("------------------------------------");
        System.out.println("Recommended guess: " + result);

        if ("EATER".equals(result)) {
            System.out.println("Test passed!");
        } else {
            System.out.println("Test failed!");
        }
    }
}
