package models;

/**
 * Represents a single quiz question with 4 options.
 * Immutable data model used throughout the application.
 */
public class Question {

    private String text;
    private String[] options;   // exactly 4 options
    private int correctIndex;   // 0-based index into options[]
    private String category;    // optional category label

    // ── Constructors ──────────────────────────────────────────────────────────

    /** No-arg constructor required by Gson deserialisation. */
    public Question() {}

    public Question(String text, String[] options, int correctIndex, String category) {
        if (options == null || options.length != 4) {
            throw new IllegalArgumentException("A question must have exactly 4 options.");
        }
        if (correctIndex < 0 || correctIndex > 3) {
            throw new IllegalArgumentException("correctIndex must be 0-3.");
        }
        this.text         = text;
        this.options      = options;
        this.correctIndex = correctIndex;
        this.category     = category;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String   getText()         { return text; }
    public String[] getOptions()      { return options; }
    public int      getCorrectIndex() { return correctIndex; }
    public String   getCategory()     { return category != null ? category : "General"; }

    /** Convenience: the text of the correct answer. */
    public String getCorrectAnswer() { return options[correctIndex]; }

    /** Returns true if the supplied 0-based index matches the correct answer. */
    public boolean isCorrect(int selectedIndex) { return selectedIndex == correctIndex; }

    @Override
    public String toString() {
        return String.format("Question{text='%s', correct=%d}", text, correctIndex);
    }
}
