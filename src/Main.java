
import java.io.IOException;
import java.util.ArrayList;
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

        if (args.length > 0 && args[0].equalsIgnoreCase("--no-color")) {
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
            System.out.println("ERROR: Could not load words.txt");
            System.out.println(e.getMessage());
        }
    }

    private static void startSession() throws IOException {

        WordDatabase database = WordDatabase.load("words.txt");

        List<String> allWords = database.getWords();
        List<String> candidates = new ArrayList<>(allWords);

        WordleEngine engine = new WordleEngine();
        ConstraintSolver solver = new ConstraintSolver(engine);
        GuessOptimizer optimizer = new GuessOptimizer(engine);

        List<String> guessHistory = new ArrayList<>();
        List<WordleEngine.Feedback[]> feedbackHistory =
            new ArrayList<>();

        Scanner scanner = new Scanner(System.in);

        System.out.println("Dictionary loaded: " + database.getWordCount()
            + " words.");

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
                System.out.println("WORD SOLVED!");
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
                System.out.println(
                    "Check whether the feedback was entered correctly."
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
