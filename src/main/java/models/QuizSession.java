package models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the state of a single quiz run:
 *  – shuffled question list
 *  – current position
 *  – per-question answer tracking
 *  – score calculation
 */
public class QuizSession {

    // ── Constants ─────────────────────────────────────────────────────────────
    public static final int QUESTIONS_PER_QUIZ  = 10;
    public static final int SECONDS_PER_QUESTION = 30;

    // ── State enum ────────────────────────────────────────────────────────────
    public enum SessionState { NOT_STARTED, IN_PROGRESS, FINISHED }

    // ── Fields ────────────────────────────────────────────────────────────────
    private final String          username;
    private final List<Question>  questions;       // shuffled subset
    private final int[]           userAnswers;     // -1 = no answer (timeout)
    private int                   currentIndex;
    private SessionState          state;
    private long                  startTimeMs;

    // ── Constructor ───────────────────────────────────────────────────────────

    /**
     * Creates a new session. Shuffles the full bank and picks the first
     * {@link #QUESTIONS_PER_QUIZ} questions.
     *
     * @param username  display name of the player
     * @param allQuestions  the full question bank (not modified)
     */
    public QuizSession(String username, List<Question> allQuestions) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username must not be blank.");
        }
        if (allQuestions == null || allQuestions.size() < QUESTIONS_PER_QUIZ) {
            throw new IllegalArgumentException(
                "Need at least " + QUESTIONS_PER_QUIZ + " questions in the bank.");
        }

        this.username = username.trim();

        // Shuffle a copy so the original bank is unmodified
        List<Question> shuffled = new ArrayList<>(allQuestions);
        Collections.shuffle(shuffled);
        this.questions = Collections.unmodifiableList(
                shuffled.subList(0, QUESTIONS_PER_QUIZ));

        this.userAnswers  = new int[QUESTIONS_PER_QUIZ];
        java.util.Arrays.fill(this.userAnswers, -1);   // -1 = unanswered / timeout

        this.currentIndex = 0;
        this.state        = SessionState.NOT_STARTED;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    public void start() {
        state       = SessionState.IN_PROGRESS;
        startTimeMs = System.currentTimeMillis();
    }

    /**
     * Records the answer for the current question, then advances.
     *
     * @param selectedIndex  0-3, or -1 for timeout
     * @return true if there are more questions after advancing
     */
    public boolean submitAnswer(int selectedIndex) {
        if (state != SessionState.IN_PROGRESS) return false;
        userAnswers[currentIndex] = selectedIndex;
        return advance();
    }

    /** Advance without recording an answer (timeout path already called submitAnswer(-1)). */
    private boolean advance() {
        currentIndex++;
        if (currentIndex >= QUESTIONS_PER_QUIZ) {
            state = SessionState.FINISHED;
            return false;
        }
        return true;
    }

    // ── Scoring ───────────────────────────────────────────────────────────────

    /** Returns number of correctly answered questions. */
    public int getCorrectCount() {
        int count = 0;
        for (int i = 0; i < QUESTIONS_PER_QUIZ; i++) {
            if (userAnswers[i] >= 0 && questions.get(i).isCorrect(userAnswers[i])) count++;
        }
        return count;
    }

    /** Returns percentage score 0-100. */
    public double getScorePercent() {
        return (getCorrectCount() * 100.0) / QUESTIONS_PER_QUIZ;
    }

    // ── Wrong-answer review ───────────────────────────────────────────────────

    /**
     * Builds a list of {@link ReviewItem} for every question answered incorrectly
     * or skipped (timeout).
     */
    public List<ReviewItem> getWrongAnswers() {
        List<ReviewItem> items = new ArrayList<>();
        for (int i = 0; i < QUESTIONS_PER_QUIZ; i++) {
            Question q = questions.get(i);
            int given  = userAnswers[i];
            if (given < 0 || !q.isCorrect(given)) {
                String givenText = (given >= 0) ? q.getOptions()[given] : "(No answer – timeout)";
                items.add(new ReviewItem(i + 1, q.getText(),
                        givenText, q.getCorrectAnswer(), q.getCategory()));
            }
        }
        return items;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String          getUsername()     { return username; }
    public SessionState    getState()        { return state; }
    public int             getCurrentIndex() { return currentIndex; }
    public int             getTotalCount()   { return QUESTIONS_PER_QUIZ; }
    public Question        getCurrentQuestion() {
        if (currentIndex >= QUESTIONS_PER_QUIZ) return null;
        return questions.get(currentIndex);
    }
    public int getUserAnswer(int idx)        { return userAnswers[idx]; }

    // ── Inner class ───────────────────────────────────────────────────────────

    /** Lightweight DTO used on the Results screen. */
    public static class ReviewItem {
        public final int    number;
        public final String questionText;
        public final String yourAnswer;
        public final String correctAnswer;
        public final String category;

        public ReviewItem(int number, String questionText,
                          String yourAnswer, String correctAnswer, String category) {
            this.number       = number;
            this.questionText = questionText;
            this.yourAnswer   = yourAnswer;
            this.correctAnswer = correctAnswer;
            this.category     = category;
        }
    }
}
