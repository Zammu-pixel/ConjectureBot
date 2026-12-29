
public class WordleEngine {

    public enum Feedback {
        GREEN,
        YELLOW,
        GREY
    }

    public Feedback[] evaluate(String guess, String answer) {

        guess = guess.toUpperCase();
        answer = answer.toUpperCase();

        if (guess.length() != 5 || answer.length() != 5) {
            throw new IllegalArgumentException(
                "Guess and answer must contain exactly 5 letters."
            );
        }

        Feedback[] result = new Feedback[5];
        boolean[] answerUsed = new boolean[5];

        // First pass: identify green letters.
        for (int i = 0; i < 5; i++) {

            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = Feedback.GREEN;
                answerUsed[i] = true;
            }
        }

        // Second pass: identify yellow and grey letters.
        for (int i = 0; i < 5; i++) {

            if (result[i] == Feedback.GREEN) {
                continue;
            }

            result[i] = Feedback.GREY;

            for (int j = 0; j < 5; j++) {

                if (!answerUsed[j] &&
                    guess.charAt(i) == answer.charAt(j)) {

                    result[i] = Feedback.YELLOW;
                    answerUsed[j] = true;
                    break;
                }
            }
        }

        return result;
    }
}
