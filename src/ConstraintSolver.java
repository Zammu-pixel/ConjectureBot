
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConstraintSolver {

    private final WordleEngine engine;

    public ConstraintSolver(WordleEngine engine) {
        if (engine == null) {
            throw new IllegalArgumentException(
                "WordleEngine cannot be null."
            );
        }

        this.engine = engine;
    }

    public List<String> filterCandidates(
        List<String> candidates,
        List<String> guesses,
        List<WordleEngine.Feedback[]> feedbackHistory
    ) {

        if (candidates == null ||
            guesses == null ||
            feedbackHistory == null) {

            throw new IllegalArgumentException(
                "Input lists cannot be null."
            );
        }

        if (guesses.size() != feedbackHistory.size()) {
            throw new IllegalArgumentException(
                "Every guess must have corresponding feedback."
            );
        }

        List<String> remaining = new ArrayList<>();

        for (String candidate : candidates) {

            boolean possible = true;

            for (int i = 0; i < guesses.size(); i++) {

                WordleEngine.Feedback[] simulated =
                    engine.evaluate(guesses.get(i), candidate);

                WordleEngine.Feedback[] actual =
                    feedbackHistory.get(i);

                if (actual == null || actual.length != 5) {
                    throw new IllegalArgumentException(
                        "Feedback must contain exactly 5 states."
                    );
                }

                if (!Arrays.equals(simulated, actual)) {
                    possible = false;
                    break;
                }
            }

            if (possible) {
                remaining.add(candidate);
            }
        }

        return remaining;
    }
}
