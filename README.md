# 🎓 QuizMaster – Online Quiz Application

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=java)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-blue?style=flat-square)
![Gson](https://img.shields.io/badge/JSON-Gson%202.10-green?style=flat-square)
![License](https://img.shields.io/badge/license-MIT-lightgrey?style=flat-square)

A fully-featured desktop quiz application built with **pure Java (JDK 17+)** and **Java Swing**.  
Demonstrates OOP design, collections, Swing event-driven GUI, file I/O persistence, and timer threading — a complete intermediate-level Java project.

---

## 📸 Screenshots

| Start Screen | Quiz Screen | Results Screen |
|---|---|---|
| *(username input, feature badges)* | *(question card, radio options, countdown timer)* | *(score %, wrong-answer review, high-scores table)* |

> Run the app to see the dark-themed UI with Nimbus Look & Feel.

---

## ✨ Features

| Feature | Details |
|---|---|
| **Swing GUI** | JFrame with CardLayout (Start → Quiz → Results) |
| **Question Bank** | 18 MCQs loaded from `data/questions.json` via Gson; hardcoded fallback if file missing |
| **Randomisation** | `Collections.shuffle()` on every quiz start; 10 questions drawn from the bank |
| **Countdown Timer** | 30s per question; auto-advances on timeout; colour-coded (green → yellow → red) |
| **Scoring** | Correct count, percentage, grade badge |
| **Wrong-Answer Review** | Full review panel showing your answer vs. correct answer per question |
| **User Profiles** | Username input, validated (1–20 chars) |
| **High Scores** | Top 10 persisted to `data/highscores.txt` (pipe-delimited), sorted by score |
| **Polish** | Nimbus LAF, dark colour theme, rounded panels, shake animation on invalid input |

---

## 📁 Project Structure

```
OnlineQuizApp/
├── src/
│   └── main/
│       └── java/
│           ├── Main.java                  ← Entry point
│           ├── models/
│           │   ├── Question.java          ← Data model (text, options, correctIndex)
│           │   ├── QuizSession.java       ← Session state, scoring, review items
│           │   └── HighScores.java        ← File I/O for high-score persistence
│           ├── gui/
│           │   └── QuizFrame.java         ← All Swing UI (3 screens, timer, events)
│           └── utils/
│               └── QuizLoader.java        ← Gson JSON loader + hardcoded fallback
├── data/
│   ├── questions.json                     ← 18 MCQs (editable)
│   └── highscores.txt                     ← Auto-created on first run
├── lib/
│   └── gson-2.10.1.jar                    ← Download separately (see below)
├── build.bat                              ← Windows one-click build & run
├── build.sh                               ← macOS/Linux build & run
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- **JDK 17+** – [Download](https://adoptium.net/)
- **Gson 2.10.1 JAR** – [Download from Maven Central](https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar)  
  Place the downloaded JAR in the `lib/` folder.

### Run on Windows

```bat
build.bat
```

### Run on macOS / Linux

```bash
chmod +x build.sh
./build.sh
```

### Manual compile & run

```bash
# From the OnlineQuizApp/ directory
# Compile
javac -cp "lib/gson-2.10.1.jar" -d out \
    src/main/java/models/*.java \
    src/main/java/utils/*.java \
    src/main/java/gui/*.java \
    src/main/java/Main.java

# Run
java -cp "out:lib/gson-2.10.1.jar" Main
```

Windows paths use `;` instead of `:`.

---

## 📦 Building a Runnable JAR

```bash
# 1. Compile (see above)
# 2. Extract Gson into out/
cd out
jar xf ../lib/gson-2.10.1.jar
cd ..

# 3. Package
jar cfm QuizApp.jar manifest.txt -C out .

# manifest.txt contents:
# Main-Class: Main
# Class-Path: lib/gson-2.10.1.jar

# 4. Run
java -jar QuizApp.jar
```

---

## 🧪 How to Demo / Test

| Scenario | Steps |
|---|---|
| **Happy path** | Enter a username → answer all 10 questions → view score and high scores |
| **Timeout** | Leave a question unanswered; timer will auto-advance after 30s |
| **No answer** | Click Next without selecting an option → warning dialog appears |
| **High scores** | Play 3+ rounds with different usernames; verify `data/highscores.txt` is updated |
| **JSON fallback** | Rename `data/questions.json` temporarily; app uses hardcoded questions |
| **Invalid username** | Submit empty username → shake animation + warning dialog |

---

## 🏗️ UML Class Diagram

```
┌──────────────────────────────────────┐
│              Main                    │
│  + main(args: String[]) : void       │
└──────────────┬───────────────────────┘
               │ creates
               ▼
┌──────────────────────────────────────┐
│           QuizFrame                  │◄──── uses ──── QuizLoader
│  - session : QuizSession             │◄──── uses ──── HighScores
│  - questionBank : List<Question>     │
│  - swingTimer : Timer                │
│  + buildStartPanel() : JPanel        │
│  + buildQuizPanel() : JPanel         │
│  + buildResultsPanel() : JPanel      │
│  + startNewSession(name) : void      │
│  + showResults() : void              │
└───────────────┬──────────────────────┘
                │ creates/uses
                ▼
┌──────────────────────────────────────┐
│           QuizSession                │
│  - username : String                 │
│  - questions : List<Question>        │
│  - userAnswers : int[]               │
│  - state : SessionState (enum)       │
│  + submitAnswer(idx) : boolean       │
│  + getCorrectCount() : int           │
│  + getScorePercent() : double        │
│  + getWrongAnswers() : List<ReviewItem>│
└──────────────────────────────────────┘

┌──────────────────────────────────────┐
│             Question                 │
│  - text : String                     │
│  - options : String[4]               │
│  - correctIndex : int                │
│  - category : String                 │
│  + isCorrect(idx) : boolean          │
│  + getCorrectAnswer() : String       │
└──────────────────────────────────────┘

┌──────────────────────────────────────┐
│           HighScores                 │  (static utility)
│  + load() : List<Entry>              │
│  + addAndSave(name, score) : void    │
│  + formatForDisplay() : String       │
│  ──────────────────────────────────  │
│  ▸ Entry (inner class)               │
│    - username, score, date           │
└──────────────────────────────────────┘

┌──────────────────────────────────────┐
│           QuizLoader                 │  (static utility)
│  + loadQuestions() : List<Question>  │
│  - loadFromJson() : List<Question>   │
│  - getFallbackQuestions() : List     │
└──────────────────────────────────────┘
```

---

## 🛠️ Technologies Used

- **Java 17+** – language features (records-style inner class, modern APIs)
- **Java Swing** – JFrame, JPanel, JLabel, JRadioButton, ButtonGroup, JProgressBar, JTextArea, JScrollPane, CardLayout, GridBagLayout, Timer
- **Gson 2.10.1** – JSON deserialisation of `questions.json`
- **java.io / java.nio** – BufferedReader, PrintWriter, Files, Paths
- **java.util** – ArrayList, Collections, Arrays, List, Map

---

## 📝 Adding Your Own Questions

Edit `data/questions.json`. Each entry must have:

```json
{
  "text": "Your question here?",
  "options": ["Option A", "Option B", "Option C", "Option D"],
  "correctIndex": 0,
  "category": "Your Category"
}
```

`correctIndex` is **0-based** (0 = A, 1 = B, 2 = C, 3 = D).  
The bank must contain **at least 10 questions**.

---

## 📄 License

This project is licensed under the **MIT License**.  
Feel free to use, modify, and distribute for educational or personal projects.

---

*Built as a Java class submission project demonstrating intermediate OOP, Swing GUI, and file I/O.*
