
public class Main {

    public static void main(String[] args) {

        WordleEngine engine = new WordleEngine();

        test(engine, "CRANE", "CRANE");
        test(engine, "ALLEY", "APPLE");
        test(engine, "LLAMA", "APPLE");

    }

    private static void test(
        WordleEngine engine,
        String guess,
        String answer
    ) {

        WordleEngine.Feedback[] result =
            engine.evaluate(guess, answer);

        System.out.println("\nGuess: " + guess);
        System.out.print("Result: ");

        for (WordleEngine.Feedback feedback : result) {
            System.out.print(feedback + " ");
        }

        System.out.println();
    }
}
