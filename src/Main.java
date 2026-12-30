
import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        WordleEngine engine = new WordleEngine();
        GuessOptimizer optimizer = new GuessOptimizer(engine);

        List<String> possibleAnswers = Arrays.asList(
            "APPLE",
            "AMPLE",
            "ANGLE",
            "ALIEN",
            "CRANE"
        );

        List<String> allowedGuesses = Arrays.asList(
            "APPLE",
            "AMPLE",
            "ANGLE",
            "ALIEN",
            "CRANE",
            "SLATE",
            "TRACE",
            "ADIEU"
        );

        System.out.println("CONJECTUREBOT - OPTIMIZER TEST");
        System.out.println("--------------------------------");

        for (GuessOptimizer.Strategy strategy :
                GuessOptimizer.Strategy.values()) {

            String guess = optimizer.chooseGuess(
                possibleAnswers,
                allowedGuesses,
                strategy
            );

            boolean valid = allowedGuesses.contains(guess);

            System.out.println("\nStrategy: " + strategy);
            System.out.println("Recommended guess: " + guess);
            System.out.println("Valid guess: " + valid);

            if (!valid) {
                throw new AssertionError(
                    "Optimizer returned an invalid guess."
                );
            }
        }

        System.out.println("\nBoth strategies passed!");
    }
}
