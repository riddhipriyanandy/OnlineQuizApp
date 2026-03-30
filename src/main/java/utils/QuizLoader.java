package utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import models.Question;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.util.*;

/**
 * Responsible for loading {@link Question} objects from either:
 *  1. {@code data/questions.json} (via Gson) – primary source
 *  2. A hardcoded fallback list – used when JSON is missing/corrupt
 *
 * The JSON file must contain an array of objects matching the Question schema:
 * <pre>
 * [
 *   {
 *     "text": "...",
 *     "options": ["A","B","C","D"],
 *     "correctIndex": 0,
 *     "category": "Science"
 *   },
 *   ...
 * ]
 * </pre>
 */
public class QuizLoader {

    public static final String JSON_FILE = "data/questions.json";

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Attempts to load questions from JSON; falls back to hardcoded data.
     *
     * @return unmodifiable list of at least 15 questions
     */
    public static List<Question> loadQuestions() {
        List<Question> questions = loadFromJson();
        if (questions == null || questions.isEmpty()) {
            System.out.println("[QuizLoader] JSON not found or empty – using fallback data.");
            questions = getFallbackQuestions();
        }
        return Collections.unmodifiableList(questions);
    }

    // ── JSON loading ──────────────────────────────────────────────────────────

    private static List<Question> loadFromJson() {
        Path path = Paths.get(JSON_FILE);
        if (!Files.exists(path)) return null;

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<Question>>() {}.getType();
            List<Question> list = gson.fromJson(reader, listType);
            if (list != null) {
                System.out.println("[QuizLoader] Loaded " + list.size()
                        + " questions from " + JSON_FILE);
            }
            return list;
        } catch (Exception e) {
            System.err.println("[QuizLoader] Error reading JSON: " + e.getMessage());
            return null;
        }
    }

    // ── Hardcoded fallback ────────────────────────────────────────────────────

    private static List<Question> getFallbackQuestions() {
        List<Question> q = new ArrayList<>();

        // ── Java ──────────────────────────────────────────────────────────────
        q.add(new Question(
            "Which keyword is used to define a constant in Java?",
            new String[]{"static", "final", "const", "immutable"}, 1, "Java"));

        q.add(new Question(
            "What is the default value of an int variable in Java?",
            new String[]{"null", "undefined", "0", "-1"}, 2, "Java"));

        q.add(new Question(
            "Which collection allows duplicate elements and maintains insertion order?",
            new String[]{"HashSet", "TreeSet", "ArrayList", "HashMap"}, 2, "Java"));

        q.add(new Question(
            "Which method must every Java thread implement or override?",
            new String[]{"start()", "run()", "execute()", "init()"}, 1, "Java"));

        q.add(new Question(
            "What does JVM stand for?",
            new String[]{"Java Virtual Machine", "Java Verified Module",
                         "Java Value Manager", "Just-in-time Verifier Module"}, 0, "Java"));

        // ── OOP ───────────────────────────────────────────────────────────────
        q.add(new Question(
            "Which OOP concept allows a class to inherit from multiple interfaces in Java?",
            new String[]{"Multiple inheritance via classes",
                         "Multiple interface implementation",
                         "Abstract inheritance", "Polymorphic extension"}, 1, "OOP"));

        q.add(new Question(
            "What is encapsulation in OOP?",
            new String[]{"Inheriting from a parent class",
                         "Overriding a parent method",
                         "Bundling data and methods that operate on that data",
                         "Creating multiple objects from one class"}, 2, "OOP"));

        q.add(new Question(
            "Which design pattern ensures only one instance of a class exists?",
            new String[]{"Factory", "Observer", "Singleton", "Decorator"}, 2, "OOP"));

        // ── Data Structures ───────────────────────────────────────────────────
        q.add(new Question(
            "What is the time complexity of searching in a balanced BST?",
            new String[]{"O(1)", "O(n)", "O(log n)", "O(n log n)"}, 2, "Data Structures"));

        q.add(new Question(
            "Which data structure uses LIFO (Last In, First Out)?",
            new String[]{"Queue", "Stack", "LinkedList", "Heap"}, 1, "Data Structures"));

        q.add(new Question(
            "In a HashMap, what happens when two keys produce the same hash code?",
            new String[]{"A NullPointerException is thrown",
                         "The second key overwrites the first",
                         "A collision occurs, handled by chaining or open addressing",
                         "The map auto-resizes"}, 2, "Data Structures"));

        // ── Computer Science ──────────────────────────────────────────────────
        q.add(new Question(
            "What does SQL stand for?",
            new String[]{"Structured Query Language", "Standard Query Logic",
                         "Simple Question Language", "Sequential Queue List"}, 0, "Databases"));

        q.add(new Question(
            "Which HTTP method is typically used to update an existing resource?",
            new String[]{"GET", "POST", "PUT", "DELETE"}, 2, "Networking"));

        q.add(new Question(
            "What is the result of 5 % 3 in Java?",
            new String[]{"1", "2", "0", "1.67"}, 1, "Java"));

        q.add(new Question(
            "Which Swing layout manager arranges components in a grid of equal-sized cells?",
            new String[]{"FlowLayout", "BorderLayout", "GridLayout", "BoxLayout"}, 2, "Swing"));

        q.add(new Question(
            "What is an abstract class in Java?",
            new String[]{"A class with no methods",
                         "A class that cannot be instantiated and may have abstract methods",
                         "A class with only static methods",
                         "A final class that cannot be extended"}, 1, "Java"));

        q.add(new Question(
            "What does the 'throws' keyword indicate in a method signature?",
            new String[]{"The method always throws an exception",
                         "The method catches an exception internally",
                         "The method may throw a checked exception",
                         "The method is asynchronous"}, 2, "Java"));

        q.add(new Question(
            "Which access modifier makes a member accessible only within its own class?",
            new String[]{"public", "protected", "default", "private"}, 3, "Java"));

        return q;
    }
}
