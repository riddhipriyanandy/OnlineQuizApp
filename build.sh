#!/usr/bin/env bash
# ============================================================
#  QuizMaster – macOS / Linux Build & Run Script
#  Requires JDK 17+ and lib/gson-2.10.1.jar to be present
# ============================================================

set -e

SRC="src/main/java"
OUT="out"
LIB="lib/gson-2.10.1.jar"
MAIN="Main"

echo "[1/3] Checking JDK..."
if ! command -v javac &>/dev/null; then
    echo "ERROR: javac not found. Please install JDK 17+ and add it to PATH."
    exit 1
fi
java -version

echo "[2/3] Checking Gson JAR..."
if [ ! -f "$LIB" ]; then
    echo "ERROR: $LIB not found."
    echo "Download from: https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
    echo "and place it in the lib/ folder."
    exit 1
fi

echo "[3/3] Compiling..."
mkdir -p "$OUT"

javac -cp "$LIB" -d "$OUT" \
    "$SRC/models/Question.java" \
    "$SRC/models/QuizSession.java" \
    "$SRC/models/HighScores.java" \
    "$SRC/utils/QuizLoader.java" \
    "$SRC/gui/QuizFrame.java" \
    "$SRC/Main.java"

echo ""
echo "========================================================"
echo " Build successful! Launching QuizMaster..."
echo "========================================================"
echo ""

java -cp "$OUT:$LIB" "$MAIN"
