import gui.QuizFrame;
import javax.swing.SwingUtilities;

/**
 * Application entry point.
 *
 * All Swing component creation is delegated to the Event Dispatch Thread (EDT)
 * via {@link SwingUtilities#invokeLater} as required by the Swing threading model.
 *
 * Run:
 *   java -cp ".:lib/gson-2.10.1.jar" Main          (macOS / Linux)
 *   java -cp ".;lib\gson-2.10.1.jar" Main          (Windows)
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            QuizFrame frame = new QuizFrame();
            frame.setVisible(true);
        });
    }
}
