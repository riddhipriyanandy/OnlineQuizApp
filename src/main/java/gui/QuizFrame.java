package gui;

import models.HighScores;
import models.Question;
import models.QuizSession;
import models.QuizSession.ReviewItem;
import utils.QuizLoader;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Main application window (JFrame).
 *
 * Screens are swapped via a {@link CardLayout}:
 *  • "START"   – username entry
 *  • "QUIZ"    – active question + countdown timer
 *  • "RESULTS" – score summary, wrong-answer review, high-scores
 */
public class QuizFrame extends JFrame {

    // ── Card names ────────────────────────────────────────────────────────────
    private static final String CARD_START   = "START";
    private static final String CARD_QUIZ    = "QUIZ";
    private static final String CARD_RESULTS = "RESULTS";

    // ── Theme colours ─────────────────────────────────────────────────────────
    private static final Color BG_DARK       = new Color(18,  18,  35);
    private static final Color BG_CARD       = new Color(30,  30,  55);
    private static final Color ACCENT        = new Color(99, 102, 241);   // indigo
    private static final Color ACCENT_LIGHT  = new Color(139, 92, 246);   // violet
    private static final Color SUCCESS       = new Color(52, 211, 153);
    private static final Color DANGER        = new Color(248, 113, 113);
    private static final Color WARNING       = new Color(251, 191,  36);
    private static final Color TEXT_PRIMARY  = new Color(241, 245, 249);
    private static final Color TEXT_MUTED    = new Color(148, 163, 184);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_LARGE  = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_MONO   = new Font("Consolas",  Font.BOLD,  20);

    // ── State ─────────────────────────────────────────────────────────────────
    private List<Question>  questionBank;
    private QuizSession     session;
    private javax.swing.Timer swingTimer;
    private int             secondsLeft;

    // ── Layout ────────────────────────────────────────────────────────────────
    private CardLayout  cards;
    private JPanel      mainPanel;

    // ── Start-screen widgets ──────────────────────────────────────────────────
    private JTextField  usernameField;

    // ── Quiz-screen widgets ───────────────────────────────────────────────────
    private JLabel          lblCategory;
    private JLabel          lblQuestionNum;
    private JLabel          lblQuestionText;
    private JRadioButton[]  radioButtons = new JRadioButton[4];
    private ButtonGroup     buttonGroup;
    private JButton         btnNext;
    private JLabel          lblTimer;
    private JProgressBar    timerBar;
    private JProgressBar    quizProgress;

    // ── Results-screen widgets ────────────────────────────────────────────────
    private JLabel    lblResultTitle;
    private JLabel    lblResultScore;
    private JLabel    lblResultGrade;
    private JTextArea taWrongAnswers;
    private JTextArea taHighScores;

    // ── Constructor ───────────────────────────────────────────────────────────

    public QuizFrame() {
        questionBank = QuizLoader.loadQuestions();
        initLookAndFeel();
        buildFrame();
        showCard(CARD_START);
    }

    // ── LAF ───────────────────────────────────────────────────────────────────

    private void initLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    // Override Nimbus defaults to our dark palette
                    UIManager.put("control",            BG_CARD);
                    UIManager.put("info",               BG_CARD);
                    UIManager.put("nimbusBase",         ACCENT);
                    UIManager.put("nimbusBlueGrey",     BG_DARK);
                    UIManager.put("nimbusLightBackground", BG_DARK);
                    UIManager.put("text",               TEXT_PRIMARY);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("[LAF] Nimbus not available, using default.");
        }
    }

    // ── Frame setup ───────────────────────────────────────────────────────────

    private void buildFrame() {
        setTitle("QuizMaster – Online Quiz Application");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setSize(780, 600);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { confirmExit(); }
        });

        cards     = new CardLayout();
        mainPanel = new JPanel(cards);
        mainPanel.setBackground(BG_DARK);

        mainPanel.add(buildStartPanel(),   CARD_START);
        mainPanel.add(buildQuizPanel(),    CARD_QUIZ);
        mainPanel.add(buildResultsPanel(), CARD_RESULTS);

        add(mainPanel);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // START SCREEN
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildStartPanel() {
        JPanel root = darkPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(40, 60, 40, 60));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = darkPanel(new BorderLayout(0, 8));
        JLabel icon   = new JLabel("🎓", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));

        JLabel title = label("QuizMaster", FONT_TITLE, TEXT_PRIMARY, SwingConstants.CENTER);
        JLabel sub   = label("Test your knowledge across multiple topics",
                             FONT_BODY, TEXT_MUTED, SwingConstants.CENTER);

        header.add(icon,  BorderLayout.NORTH);
        header.add(title, BorderLayout.CENTER);
        header.add(sub,   BorderLayout.SOUTH);
        root.add(header, BorderLayout.NORTH);

        // ── Centre card ───────────────────────────────────────────────────────
        JPanel card = roundPanel(new GridBagLayout());
        card.setBorder(new EmptyBorder(30, 40, 30, 40));
        card.setBackground(BG_CARD);

        GridBagConstraints g = new GridBagConstraints();
        g.gridwidth = GridBagConstraints.REMAINDER;
        g.fill      = GridBagConstraints.HORIZONTAL;
        g.insets    = new Insets(6, 0, 6, 0);

        card.add(label("Enter your username to begin:", FONT_BODY, TEXT_MUTED, -1), g);

        usernameField = new JTextField(20);
        styleTextField(usernameField);
        card.add(usernameField, g);

        // Info badges
        JPanel badges = darkPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        badges.setBackground(BG_CARD);
        badges.add(badge("📋 10 Questions"));
        badges.add(badge("⏱ 30s per question"));
        badges.add(badge("🔀 Random order"));
        card.add(badges, g);

        JButton btnStart = accentButton("▶  Start Quiz", ACCENT);
        btnStart.addActionListener(e -> handleStartQuiz());
        usernameField.addActionListener(e -> handleStartQuiz());  // Enter key
        card.add(btnStart, g);

        root.add(centred(card), BorderLayout.CENTER);

        // ── Footer ────────────────────────────────────────────────────────────
        JLabel footer = label("Built with Java Swing · MIT License",
                              FONT_SMALL, TEXT_MUTED, SwingConstants.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        return root;
    }

    private void handleStartQuiz() {
        String name = usernameField.getText().trim();
        if (name.isEmpty()) {
            shake(usernameField);
            JOptionPane.showMessageDialog(this,
                "Please enter a username to continue.", "Username Required",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (name.length() > 20) {
            JOptionPane.showMessageDialog(this,
                "Username must be 20 characters or fewer.", "Username Too Long",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        startNewSession(name);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // QUIZ SCREEN
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildQuizPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 0));
        root.setBorder(new EmptyBorder(20, 30, 20, 30));

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel topBar = darkPanel(new BorderLayout(10, 0));
        topBar.setBorder(new EmptyBorder(0, 0, 12, 0));

        lblCategory    = label("Category", FONT_SMALL, ACCENT_LIGHT, -1);
        lblQuestionNum = label("Q 1 / 10",  FONT_BODY, TEXT_MUTED, SwingConstants.RIGHT);

        quizProgress = new JProgressBar(0, QuizSession.QUESTIONS_PER_QUIZ);
        quizProgress.setValue(0);
        quizProgress.setStringPainted(false);
        quizProgress.setForeground(ACCENT);
        quizProgress.setBackground(BG_CARD);
        quizProgress.setPreferredSize(new Dimension(0, 4));

        topBar.add(lblCategory,    BorderLayout.WEST);
        topBar.add(lblQuestionNum, BorderLayout.EAST);
        topBar.add(quizProgress,   BorderLayout.SOUTH);
        root.add(topBar, BorderLayout.NORTH);

        // ── Question card ─────────────────────────────────────────────────────
        JPanel qCard = roundPanel(new BorderLayout(0, 16));
        qCard.setBorder(new EmptyBorder(24, 28, 24, 28));
        qCard.setBackground(BG_CARD);

        lblQuestionText = label("Question text goes here", FONT_LARGE, TEXT_PRIMARY, -1);

        qCard.add(lblQuestionText, BorderLayout.NORTH);

        // ── Options panel ─────────────────────────────────────────────────────
        JPanel optPanel = darkPanel(new GridLayout(4, 1, 0, 8));
        optPanel.setBackground(BG_CARD);
        buttonGroup = new ButtonGroup();
        for (int i = 0; i < 4; i++) {
            radioButtons[i] = buildRadioButton("");
            buttonGroup.add(radioButtons[i]);
            optPanel.add(radioButtons[i]);
        }
        qCard.add(optPanel, BorderLayout.CENTER);

        root.add(qCard, BorderLayout.CENTER);

        // ── Bottom bar ────────────────────────────────────────────────────────
        JPanel bottomBar = darkPanel(new BorderLayout(10, 0));
        bottomBar.setBorder(new EmptyBorder(14, 0, 0, 0));

        // Timer area
        JPanel timerPanel = darkPanel(new BorderLayout(8, 0));
        lblTimer = label("30", FONT_MONO, SUCCESS, -1);
        timerBar = new JProgressBar(0, QuizSession.SECONDS_PER_QUESTION);
        timerBar.setValue(QuizSession.SECONDS_PER_QUESTION);
        timerBar.setForeground(SUCCESS);
        timerBar.setBackground(new Color(30, 41, 59));
        timerBar.setPreferredSize(new Dimension(160, 10));
        timerPanel.add(label("⏱ ", FONT_BODY, TEXT_MUTED, -1), BorderLayout.WEST);
        timerPanel.add(lblTimer,  BorderLayout.CENTER);
        timerPanel.add(timerBar,  BorderLayout.SOUTH);

        btnNext = accentButton("Next  ➜", ACCENT);
        btnNext.addActionListener(e -> handleNext());

        bottomBar.add(timerPanel, BorderLayout.WEST);
        bottomBar.add(btnNext,    BorderLayout.EAST);
        root.add(bottomBar, BorderLayout.SOUTH);

        return root;
    }

    /** JRadioButton styled as an option card */
    private JRadioButton buildRadioButton(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setFont(FONT_BODY);
        rb.setForeground(TEXT_PRIMARY);
        rb.setBackground(new Color(40, 40, 65));
        rb.setOpaque(true);
        rb.setBorder(new CompoundBorder(
                new LineBorder(new Color(60, 60, 90), 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        rb.setFocusPainted(false);
        rb.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!rb.isSelected()) rb.setBackground(new Color(55, 55, 85));
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!rb.isSelected()) rb.setBackground(new Color(40, 40, 65));
            }
        });
        rb.addActionListener(e -> {
            // Highlight selected, reset others
            for (JRadioButton b : radioButtons) {
                b.setBackground(b.isSelected() ? new Color(60, 50, 100) : new Color(40, 40, 65));
                b.setBorder(new CompoundBorder(
                        new LineBorder(b.isSelected() ? ACCENT_LIGHT : new Color(60, 60, 90), 1, true),
                        new EmptyBorder(10, 14, 10, 14)));
            }
        });
        return rb;
    }

    // ── Question renderer ─────────────────────────────────────────────────────

    private void renderQuestion() {
        Question q = session.getCurrentQuestion();
        if (q == null) return;

        int idx = session.getCurrentIndex();

        lblCategory.setText("📚 " + q.getCategory());
        lblQuestionNum.setText("Q " + (idx + 1) + " / " + QuizSession.QUESTIONS_PER_QUIZ);
        quizProgress.setValue(idx);

        // Wrap long question text
        lblQuestionText.setText("<html><div style='width:550px'>"
                + escapeHtml(q.getText()) + "</div></html>");

        String[] opts = q.getOptions();
        String[] prefixes = {"A", "B", "C", "D"};
        for (int i = 0; i < 4; i++) {
            radioButtons[i].setText("  " + prefixes[i] + ".  " + opts[i]);
            radioButtons[i].setSelected(false);
            radioButtons[i].setBackground(new Color(40, 40, 65));
            radioButtons[i].setBorder(new CompoundBorder(
                    new LineBorder(new Color(60, 60, 90), 1, true),
                    new EmptyBorder(10, 14, 10, 14)));
        }
        buttonGroup.clearSelection();

        // Reset timer visuals
        secondsLeft = QuizSession.SECONDS_PER_QUESTION;
        lblTimer.setText(String.valueOf(secondsLeft));
        lblTimer.setForeground(SUCCESS);
        timerBar.setValue(secondsLeft);
        timerBar.setForeground(SUCCESS);

        btnNext.setEnabled(true);
    }

    // ── Timer logic ───────────────────────────────────────────────────────────

    private void startTimer() {
        if (swingTimer != null && swingTimer.isRunning()) swingTimer.stop();
        secondsLeft = QuizSession.SECONDS_PER_QUESTION;

        swingTimer = new javax.swing.Timer(1000, e -> {
            secondsLeft--;
            lblTimer.setText(String.valueOf(secondsLeft));
            timerBar.setValue(secondsLeft);

            // Colour transitions: green → yellow → red
            if (secondsLeft <= 10) {
                lblTimer.setForeground(DANGER);
                timerBar.setForeground(DANGER);
            } else if (secondsLeft <= 20) {
                lblTimer.setForeground(WARNING);
                timerBar.setForeground(WARNING);
            }

            if (secondsLeft <= 0) {
                swingTimer.stop();
                JOptionPane.showMessageDialog(QuizFrame.this,
                    "⏰  Time's up! Moving to the next question.",
                    "Time's Up", JOptionPane.INFORMATION_MESSAGE);
                advanceQuestion(-1);   // -1 = no answer
            }
        });
        swingTimer.start();
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void handleNext() {
        int selected = -1;
        for (int i = 0; i < 4; i++) {
            if (radioButtons[i].isSelected()) { selected = i; break; }
        }
        if (selected == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an answer before continuing.",
                "No Answer Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (swingTimer != null) swingTimer.stop();
        advanceQuestion(selected);
    }

    private void advanceQuestion(int selected) {
        boolean hasMore = session.submitAnswer(selected);
        if (hasMore) {
            renderQuestion();
            startTimer();
        } else {
            showResults();
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // RESULTS SCREEN
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel buildResultsPanel() {
        JPanel root = darkPanel(new BorderLayout(0, 10));
        root.setBorder(new EmptyBorder(20, 30, 20, 30));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = darkPanel(new GridLayout(3, 1, 0, 4));
        lblResultTitle = label("Quiz Complete!", FONT_TITLE, TEXT_PRIMARY, SwingConstants.CENTER);
        lblResultScore = label("",               FONT_LARGE, ACCENT_LIGHT, SwingConstants.CENTER);
        lblResultGrade = label("",               FONT_BODY,  TEXT_MUTED,   SwingConstants.CENTER);
        header.add(lblResultTitle);
        header.add(lblResultScore);
        header.add(lblResultGrade);
        root.add(header, BorderLayout.NORTH);

        // ── Two-column split ──────────────────────────────────────────────────
        JPanel split = darkPanel(new GridLayout(1, 2, 16, 0));

        // Wrong answers panel
        JPanel leftCard = roundPanel(new BorderLayout(0, 6));
        leftCard.setBackground(BG_CARD);
        leftCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        leftCard.add(label("❌  Review Wrong Answers", FONT_BODY, DANGER, -1), BorderLayout.NORTH);

        taWrongAnswers = new JTextArea();
        styleTextArea(taWrongAnswers);
        JScrollPane sp1 = new JScrollPane(taWrongAnswers);
        styleScrollPane(sp1);
        leftCard.add(sp1, BorderLayout.CENTER);

        // High scores panel
        JPanel rightCard = roundPanel(new BorderLayout(0, 6));
        rightCard.setBackground(BG_CARD);
        rightCard.setBorder(new EmptyBorder(16, 16, 16, 16));
        rightCard.add(label("🏆  High Scores", FONT_BODY, WARNING, -1), BorderLayout.NORTH);

        taHighScores = new JTextArea();
        styleTextArea(taHighScores);
        JScrollPane sp2 = new JScrollPane(taHighScores);
        styleScrollPane(sp2);
        rightCard.add(sp2, BorderLayout.CENTER);

        split.add(leftCard);
        split.add(rightCard);
        root.add(split, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btnPanel = darkPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        JButton btnReplay = accentButton("🔄  Play Again", ACCENT);
        JButton btnExit   = accentButton("🚪  Exit",       new Color(75, 85, 99));
        btnReplay.addActionListener(e -> handleReplay());
        btnExit.addActionListener(e   -> confirmExit());
        btnPanel.add(btnReplay);
        btnPanel.add(btnExit);
        root.add(btnPanel, BorderLayout.SOUTH);

        return root;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SESSION CONTROL
    // ─────────────────────────────────────────────────────────────────────────

    private void startNewSession(String username) {
        session = new QuizSession(username, questionBank);
        session.start();
        renderQuestion();
        showCard(CARD_QUIZ);
        startTimer();
    }

    private void showResults() {
        double pct  = session.getScorePercent();
        int correct = session.getCorrectCount();

        // Save to high scores
        HighScores.addAndSave(session.getUsername(), pct);

        // Header labels
        lblResultTitle.setText("🎉  Well done, " + session.getUsername() + "!");
        lblResultScore.setText(correct + " / " + QuizSession.QUESTIONS_PER_QUIZ
                + "  –  " + String.format("%.0f%%", pct));
        lblResultGrade.setText(gradeMessage(pct));

        // Colour-code score
        lblResultScore.setForeground(pct >= 70 ? SUCCESS : (pct >= 40 ? WARNING : DANGER));

        // Wrong answers review
        List<ReviewItem> wrongs = session.getWrongAnswers();
        if (wrongs.isEmpty()) {
            taWrongAnswers.setText("  🌟 Perfect score – no wrong answers!");
        } else {
            StringBuilder sb = new StringBuilder();
            for (ReviewItem r : wrongs) {
                sb.append("  Q").append(r.number).append(". ")
                  .append(r.questionText).append("\n")
                  .append("     ✗ Your answer : ").append(r.yourAnswer).append("\n")
                  .append("     ✓ Correct     : ").append(r.correctAnswer).append("\n")
                  .append("     Category      : ").append(r.category).append("\n\n");
            }
            taWrongAnswers.setText(sb.toString());
        }
        taWrongAnswers.setCaretPosition(0);

        // High scores
        taHighScores.setText(HighScores.formatForDisplay());
        taHighScores.setCaretPosition(0);

        showCard(CARD_RESULTS);
    }

    private void handleReplay() {
        if (swingTimer != null) swingTimer.stop();
        usernameField.setText(session.getUsername());
        showCard(CARD_START);
    }

    private void confirmExit() {
        int opt = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to quit QuizMaster?",
            "Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opt == JOptionPane.YES_OPTION) {
            if (swingTimer != null) swingTimer.stop();
            dispose();
            System.exit(0);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────────

    private void showCard(String name) {
        cards.show(mainPanel, name);
        if (CARD_START.equals(name)) {
            SwingUtilities.invokeLater(() -> usernameField.requestFocusInWindow());
        }
    }

    private String gradeMessage(double pct) {
        if (pct == 100) return "🌟 Perfect – Absolutely flawless!";
        if (pct >= 90)  return "🥇 Outstanding performance!";
        if (pct >= 70)  return "🥈 Great job – above average!";
        if (pct >= 50)  return "🥉 Good effort – keep practising!";
        if (pct >= 30)  return "📖 Keep studying – you'll improve!";
        return "💪 Don't give up – try again!";
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Simple horizontal shake animation on a component. */
    private void shake(JComponent c) {
        final int[] coords = {0};
        final int orig = c.getX();
        javax.swing.Timer t = new javax.swing.Timer(30, null);
        t.addActionListener(e -> {
            coords[0]++;
            c.setLocation(orig + (coords[0] % 2 == 0 ? 5 : -5), c.getY());
            if (coords[0] > 8) { t.stop(); c.setLocation(orig, c.getY()); }
        });
        t.start();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UI FACTORY METHODS
    // ─────────────────────────────────────────────────────────────────────────

    private JPanel darkPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(BG_DARK);
        p.setOpaque(true);
        return p;
    }

    /** Rounded-corner panel backed by BG_CARD */
    private JPanel roundPanel(LayoutManager lm) {
        JPanel p = new JPanel(lm) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBackground(BG_CARD);
        return p;
    }

    private JLabel label(String text, Font font, Color fg, int align) {
        JLabel l = align >= 0 ? new JLabel(text, align) : new JLabel(text);
        l.setFont(font);
        l.setForeground(fg);
        l.setOpaque(false);
        return l;
    }

    private JButton accentButton(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed()   ? bg.darker() :
                            getModel().isRollover()  ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_BODY);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 28, 10, 28));
        return b;
    }

    private JLabel badge(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        l.setBorder(new CompoundBorder(
                new LineBorder(new Color(60, 60, 90), 1, true),
                new EmptyBorder(4, 10, 4, 10)));
        l.setOpaque(true);
        l.setBackground(new Color(40, 40, 65));
        return l;
    }

    private void styleTextField(JTextField tf) {
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(new Color(40, 40, 65));
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setBorder(new CompoundBorder(
                new LineBorder(ACCENT, 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(0, 42));
    }

    private void styleTextArea(JTextArea ta) {
        ta.setEditable(false);
        ta.setFont(FONT_SMALL);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(new Color(22, 22, 40));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(new EmptyBorder(6, 6, 6, 6));
    }

    private void styleScrollPane(JScrollPane sp) {
        sp.setBorder(new LineBorder(new Color(50, 50, 80), 1));
        sp.getViewport().setBackground(new Color(22, 22, 40));
        sp.setBackground(new Color(22, 22, 40));
    }

    private JPanel centred(JComponent c) {
        JPanel p = darkPanel(new GridBagLayout());
        p.add(c);
        return p;
    }

    // Overriding lblQuestionText: using a JLabel with HTML for wrapping.
    // The field type is JLabel; we call setText with HTML in renderQuestion().
}
