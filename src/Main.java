
import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        WordleEngine engine = new WordleEngine();
        ConstraintSolver solver = new ConstraintSolver(engine);

        // Controlled test dictionary
        List<String> candidates = Arrays.asList(
            "APPLE",
            "AMPLE",
            "ANGLE",
            "ALIEN",
            "CRANE"
        );

        // Two previous guesses
        List<String> guesses = Arrays.asList(
            "ALLEY",
            "PLUMB"
        );

        // Feedback received when the answer is APPLE
        List<WordleEngine.Feedback[]> history = Arrays.asList(

            engine.evaluate("ALLEY", "APPLE"),

            engine.evaluate("PLUMB", "APPLE")

        );

        List<String> remaining =
            solver.filterCandidates(candidates, guesses, history);

        System.out.println("CONJECTUREBOT - SOLVER TEST");
        System.out.println("---------------------------");

        System.out.println("Initial candidates: " + candidates.size());

        System.out.println("Remaining candidates: " + remaining.size());

        System.out.println("Possible answers: " + remaining);

        System.out.println(
            "Test passed: " +
            (remaining.size() == 1 && remaining.contains("APPLE"))
        );
    }
}
