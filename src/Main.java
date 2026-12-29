
public class Main {

    public static void main(String[] args) {

        try {
            WordDatabase database = WordDatabase.load("words.txt");

            System.out.println("CONJECTUREBOT - DATABASE TEST");
            System.out.println("------------------------------");

            System.out.println("Words loaded: " + database.getWordCount());

            System.out.println("Contains CRANE: " + database.contains("CRANE"));

            System.out.println("Contains XYZAB: " + database.contains("XYZAB"));

        } catch (Exception e) {
            System.out.println("Database loading failed!");
            e.printStackTrace();
        }
    }
}
