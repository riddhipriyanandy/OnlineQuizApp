package models;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Manages persistent high-score storage in {@code data/highscores.txt}.
 *
 * File format (pipe-delimited, one entry per line):
 *   username|score|date
 *
 * Keeps at most {@link #MAX_ENTRIES} entries, sorted by score descending.
 */
public class HighScores {

    public static final int    MAX_ENTRIES  = 10;
    public static final String FILE_PATH    = "data/highscores.txt";
    private static final String DELIMITER   = "|";
    private static final DateTimeFormatter DTF =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ── Inner record ─────────────────────────────────────────────────────────

    public static class Entry implements Comparable<Entry> {
        public final String username;
        public final double score;
        public final String date;

        public Entry(String username, double score, String date) {
            this.username = username;
            this.score    = score;
            this.date     = date;
        }

        @Override
        public int compareTo(Entry other) {
            // Higher score = higher rank
            return Double.compare(other.score, this.score);
        }

        @Override
        public String toString() {
            return String.format("%-18s %6.1f%%   %s", username, score, date);
        }
    }

    // ── Load ─────────────────────────────────────────────────────────────────

    /**
     * Reads all entries from the file. Returns an empty list if the file
     * does not exist yet.
     */
    public static List<Entry> load() {
        List<Entry> entries = new ArrayList<>();
        Path path = Paths.get(FILE_PATH);
        if (!Files.exists(path)) return entries;

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 3) {
                    try {
                        entries.add(new Entry(parts[0],
                                Double.parseDouble(parts[1]), parts[2]));
                    } catch (NumberFormatException ignored) { /* skip corrupt line */ }
                }
            }
        } catch (IOException e) {
            System.err.println("[HighScores] Could not read file: " + e.getMessage());
        }

        Collections.sort(entries);
        return entries;
    }

    // ── Save ─────────────────────────────────────────────────────────────────

    /**
     * Adds a new entry, re-sorts, trims to {@link #MAX_ENTRIES}, and persists.
     *
     * @param username player name
     * @param score    percentage score (0-100)
     */
    public static void addAndSave(String username, double score) {
        List<Entry> entries = load();
        entries.add(new Entry(username, score, LocalDateTime.now().format(DTF)));
        Collections.sort(entries);
        if (entries.size() > MAX_ENTRIES) {
            entries = entries.subList(0, MAX_ENTRIES);
        }
        save(entries);
    }

    /** Writes the list to disk, creating parent dirs if needed. */
    private static void save(List<Entry> entries) {
        try {
            Path path = Paths.get(FILE_PATH);
            Files.createDirectories(path.getParent());
            try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(path))) {
                for (Entry e : entries) {
                    pw.println(e.username + DELIMITER + e.score + DELIMITER + e.date);
                }
            }
        } catch (IOException ex) {
            System.err.println("[HighScores] Could not save: " + ex.getMessage());
        }
    }

    // ── Formatting helper ─────────────────────────────────────────────────────

    /**
     * Builds a multi-line string suitable for display in a JTextArea.
     */
    public static String formatForDisplay() {
        List<Entry> entries = load();
        if (entries.isEmpty()) return "  No scores yet – be the first!";

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  %-4s %-18s %-10s %s%n",
                "Rank", "Player", "Score", "Date"));
        sb.append("  " + "-".repeat(52) + "\n");
        int rank = 1;
        for (Entry e : entries) {
            sb.append(String.format("  %-4d %-18s %6.1f%%   %s%n",
                    rank++, e.username, e.score, e.date));
        }
        return sb.toString();
    }
}
