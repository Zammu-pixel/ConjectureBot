
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GuessOptimizer {

    public enum Strategy {
        FREQUENCY,
        ENTROPY
    }

    private final WordleEngine engine;

    public GuessOptimizer(WordleEngine engine) {

        if (engine == null) {
            throw new IllegalArgumentException(
                "WordleEngine cannot be null."
            );
        }

        this.engine = engine;
    }

    public String chooseGuess(
        List<String> possibleAnswers,
        List<String> allowedGuesses,
        Strategy strategy
    ) {

        if (possibleAnswers == null || possibleAnswers.isEmpty()) {
            throw new IllegalArgumentException(
                "Possible answers cannot be empty."
            );
        }

        if (allowedGuesses == null || allowedGuesses.isEmpty()) {
            throw new IllegalArgumentException(
                "Allowed guesses cannot be empty."
            );
        }

        if (strategy == null) {
            throw new IllegalArgumentException(
                "Strategy cannot be null."
            );
        }

        String bestGuess = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (String guess : allowedGuesses) {

            double score;

            if (strategy == Strategy.FREQUENCY) {
                score = calculateFrequencyScore(
                    guess, possibleAnswers
                );
            } else {
                score = calculateEntropy(
                    guess, possibleAnswers
                );
            }

            boolean isPossibleAnswer =
                possibleAnswers.contains(guess);

            boolean bestIsPossibleAnswer =
                bestGuess != null &&
                possibleAnswers.contains(bestGuess);

            if (score > bestScore ||
                (score == bestScore &&
                 isPossibleAnswer && !bestIsPossibleAnswer) ||
                (score == bestScore &&
                 isPossibleAnswer == bestIsPossibleAnswer &&
                 (bestGuess == null || guess.compareTo(bestGuess) < 0))) {

                bestScore = score;
                bestGuess = guess;
            }
        }

        return bestGuess;
    }

    
private double calculateFrequencyScore(
    String guess,
    List<String> possibleAnswers
) {

    int[] frequencies = new int[26];

    // Count each letter once per possible answer.
    for (String word : possibleAnswers) {

        boolean[] counted = new boolean[26];

        for (int i = 0; i < 5; i++) {

            int index = word.charAt(i) - 'A';

            if (!counted[index]) {
                frequencies[index]++;
                counted[index] = true;
            }
        }
    }

    // Count each letter once in the proposed guess too.
    boolean[] countedGuess = new boolean[26];

    double score = 0;

    for (int i = 0; i < 5; i++) {

        int index = guess.charAt(i) - 'A';

        if (!countedGuess[index]) {
            score += frequencies[index];
            countedGuess[index] = true;
        }
    }

    return score;
}


    private double calculateEntropy(
        String guess,
        List<String> possibleAnswers
    ) {

        Map<Integer, Integer> patterns = new HashMap<>();

        for (String answer : possibleAnswers) {

            WordleEngine.Feedback[] feedback =
                engine.evaluate(guess, answer);

            int pattern = 0;

            for (WordleEngine.Feedback state : feedback) {

                int value;

                switch (state) {
                    case GREEN:
                        value = 2;
                        break;

                    case YELLOW:
                        value = 1;
                        break;

                    default:
                        value = 0;
                        break;
                }

                pattern = pattern * 3 + value;
            }

            patterns.put(
                pattern,
                patterns.getOrDefault(pattern, 0) + 1
            );
        }

        double entropy = 0;
        double total = possibleAnswers.size();

        for (int count : patterns.values()) {

            double probability = count / total;

            entropy -= probability *
                (Math.log(probability) / Math.log(2));
        }

        return entropy;
    }
}
