import java.util.LinkedHashSet;
import java.util.Set;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[42;30m";
    private static final String YELLOW = "\u001B[43;30m";
    private static final String GREY = "\u001B[100;97m";

    private static boolean colorEnabled = true;

    public static void main(String[] args) {

        if (args.length > 0 &&
            args[0].equalsIgnoreCase("--no-color")) {
            colorEnabled = false;
        }

        System.out.println();
        System.out.println("==================================");
        System.out.println("       CONJECTUREBOT");
        System.out.println("       WORDLE SOLVER");
        System.out.println("==================================");
        System.out.println();

        try {
            startSession();
        } catch (IOException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void startSession() throws IOException {

        WordDatabase database = WordDatabase.load("words.txt");

UncheckedDictionary uncheckedDatabase =
    new UncheckedDictionary("unchecked-dictionary.txt");

Set<String> verifiedWords =
    new LinkedHashSet<>(database.getWords());

Set<String> combinedWords = new LinkedHashSet<>();

combinedWords.addAll(database.getWords());
combinedWords.addAll(uncheckedDatabase.getWords());

List<String> allWords = new ArrayList<>(combinedWords);
List<String> candidates = new ArrayList<>(allWords);

        WordleEngine engine = new WordleEngine();
        ConstraintSolver solver = new ConstraintSolver(engine);
        GuessOptimizer optimizer = new GuessOptimizer(engine);

        List<String> guessHistory = new ArrayList<>();
        List<WordleEngine.Feedback[]> feedbackHistory =
            new ArrayList<>();

        Scanner scanner = new Scanner(System.in);

        System.out.println("Verified words: "
    + database.getWordCount());

System.out.println("Unverified words: "
    + uncheckedDatabase.getWordCount());

System.out.println("Total available words: "
    + allWords.size());

        System.out.println();
        System.out.println("Choose your strategy:");
        System.out.println("1. FREQUENCY");
        System.out.println("2. ENTROPY");

        GuessOptimizer.Strategy strategy = null;

        while (strategy == null) {

            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                strategy = GuessOptimizer.Strategy.FREQUENCY;
            } else if (choice.equals("2")) {
                strategy = GuessOptimizer.Strategy.ENTROPY;
            } else {
                System.out.println("Please enter 1 or 2.");
            }
        }

        System.out.println();
        System.out.println("Strategy selected: " + strategy);
        System.out.println();
        System.out.println("Feedback format:");
        System.out.println("G = GREEN");
        System.out.println("Y = YELLOW");
        System.out.println("B = GREY");
        System.out.println("Example: GYBBG");
        System.out.println("Enter Q to quit.");
        System.out.println();

        int turn = 1;

        while (true) {

            List<String> allowedGuesses = new ArrayList<>(allWords);
            allowedGuesses.removeAll(guessHistory);

            if (allowedGuesses.isEmpty()) {
                allowedGuesses.addAll(candidates);
            }

            String guess = optimizer.chooseGuess(
                candidates,
                allowedGuesses,
                strategy
            );

            System.out.println("----------------------------------");
            System.out.println("TURN " + turn);
            System.out.println("----------------------------------");

            System.out.print("CONJECTUREBOT SUGGESTS: ");
            System.out.println(guess);

            System.out.println();
            System.out.print("Enter feedback: ");

            String input = scanner.nextLine()
                .trim()
                .toUpperCase(Locale.ROOT)
                .replace(" ", "");

            if (input.equals("Q")) {
                System.out.println("Session ended.");
                break;
            }

            WordleEngine.Feedback[] feedback =
                parseFeedback(input);

            if (feedback == null) {
                System.out.println(
                    "Invalid feedback. Use exactly 5 characters: G, Y, B."
                );
                continue;
            }

            System.out.print("RESULT: ");
            displayTiles(guess, feedback);
            System.out.println();

            if (input.equals("GGGGG")) {

    System.out.println();

    if (verifiedWords.contains(guess)) {

        System.out.println("WORD SOLVED!");
        System.out.println("ANSWER STATUS: VERIFIED");

    } else {

        System.out.println("CONJECTUREBOT WON!");
        System.out.println("ANSWER STATUS: UNVERIFIED");
        System.out.println(
            "This answer came from the Unchecked Dictionary."
        );
        System.out.println(
            "Its validity has not yet been confirmed."
        );
    }

    System.out.println("Answer: " + guess);
    System.out.println("ConjectureBot succeeded in "
        + turn + " guesses.");

    break;
}

            guessHistory.add(guess);
            feedbackHistory.add(feedback);

            candidates = solver.filterCandidates(
                candidates,
                guessHistory,
                feedbackHistory
            );

            System.out.println();
            System.out.println("Remaining possible answers: "
                + candidates.size());

            if (candidates.isEmpty()) {

                System.out.println();
                System.out.println(
                    "No possible answers remain."
                );

                handleDictionaryFailure(
                    database,
                    engine,
                    guessHistory,
                    feedbackHistory,
                    scanner
                );

                break;
            }

            if (candidates.size() <= 20) {
                System.out.println("Candidates: " + candidates);
            }

            System.out.println();
            turn++;
        }
    }

    private static void handleDictionaryFailure(
        WordDatabase database,
        WordleEngine engine,
        List<String> guesses,
        List<WordleEngine.Feedback[]> feedbacks,
        Scanner scanner
    ) throws IOException {

        System.out.println();
        System.out.println("==================================");
        System.out.println("       DICTIONARY CHECK");
        System.out.println("==================================");

        while (true) {

            System.out.print(
                "Was all the feedback entered correctly? (Y/N): "
            );

            String confirmation = scanner.nextLine()
                .trim()
                .toUpperCase(Locale.ROOT);

            if (confirmation.equals("N")) {
                System.out.println(
                    "No word recorded. Please check your feedback."
                );
                return;
            }

            if (confirmation.equals("Y")) {
                break;
            }

            System.out.println("Please enter Y or N.");
        }

        System.out.print(
            "Enter the actual five-letter target word: "
        );

        String answer = scanner.nextLine()
            .trim()
            .toUpperCase(Locale.ROOT);

        if (!answer.matches("[A-Z]{5}")) {
            System.out.println(
                "Invalid word. Expected exactly five letters (A-Z)."
            );
            return;
        }

        // Verify every recorded feedback against the actual answer.
        for (int i = 0; i < guesses.size(); i++) {

            WordleEngine.Feedback[] expected =
                engine.evaluate(guesses.get(i), answer);

            WordleEngine.Feedback[] entered = feedbacks.get(i);

            if (!Arrays.equals(expected, entered)) {

                System.out.println();
                System.out.println(
                    "VERIFICATION FAILED!"
                );

                System.out.println(
                    "The submitted answer does not match the feedback."
                );

                System.out.println(
                    "No word has been recorded."
                );

                return;
            }
        }

        System.out.println();
        System.out.println("Feedback verification successful!");

        if (database.contains(answer)) {

            System.out.println(
                answer + " already exists in words.txt."
            );

            System.out.println(
                "No dictionary submission was created."
            );

            return;
        }

        UncheckedDictionary unchecked =
            new UncheckedDictionary("unchecked-dictionary.txt");

        if (unchecked.addWord(answer)) {

            System.out.println();
            System.out.println("NEW WORD DISCOVERED: " + answer);

            System.out.println(
                "Saved to unchecked-dictionary.txt"
            );

            System.out.println(
                "Total unchecked words: "
                    + unchecked.getWordCount()
            );

        } else {

            System.out.println();
            System.out.println(
                answer + " is already in the Unchecked Dictionary."
            );
        }
    }

    private static WordleEngine.Feedback[] parseFeedback(
        String input
    ) {

        if (input.length() != 5) {
            return null;
        }

        WordleEngine.Feedback[] result =
            new WordleEngine.Feedback[5];

        for (int i = 0; i < 5; i++) {

            char symbol = input.charAt(i);

            switch (symbol) {

                case 'G':
                    result[i] = WordleEngine.Feedback.GREEN;
                    break;

                case 'Y':
                    result[i] = WordleEngine.Feedback.YELLOW;
                    break;

                case 'B':
                    result[i] = WordleEngine.Feedback.GREY;
                    break;

                default:
                    return null;
            }
        }

        return result;
    }

    private static void displayTiles(
        String guess,
        WordleEngine.Feedback[] feedback
    ) {

        for (int i = 0; i < 5; i++) {

            String color = "";

            if (colorEnabled) {

                switch (feedback[i]) {

                    case GREEN:
                        color = GREEN;
                        break;

                    case YELLOW:
                        color = YELLOW;
                        break;

                    case GREY:
                        color = GREY;
                        break;
                }
            }

            System.out.print(
                color + " " + guess.charAt(i) + " " +
                (colorEnabled ? RESET : "")
            );

            System.out.print(" ");
        }
    }
}
