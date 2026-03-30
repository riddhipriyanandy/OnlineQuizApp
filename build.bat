@echo off
REM ============================================================
REM  QuizMaster – Windows Build & Run Script
REM  Requires JDK 17+ and lib\gson-2.10.1.jar to be present
REM ============================================================

setlocal

set SRC=src\main\java
set OUT=out
set LIB=lib\gson-2.10.1.jar
set MAIN=Main

echo [1/3] Checking JDK...
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java not found. Please install JDK 17+ and add it to PATH.
    pause & exit /b 1
)

echo [2/3] Checking Gson JAR...
if not exist "%LIB%" (
    echo ERROR: %LIB% not found.
    echo Please download gson-2.10.1.jar from:
    echo   https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar
    echo and place it in the lib\ folder.
    pause & exit /b 1
)

echo [3/3] Compiling source files...
if not exist "%OUT%" mkdir "%OUT%"

javac -encoding UTF-8 -cp "%LIB%" -d "%OUT%" ^
    "%SRC%\models\Question.java" ^
    "%SRC%\models\QuizSession.java" ^
    "%SRC%\models\HighScores.java" ^
    "%SRC%\utils\QuizLoader.java" ^
    "%SRC%\gui\QuizFrame.java" ^
    "%SRC%\Main.java"

if errorlevel 1 (
    echo ERROR: Compilation failed. See errors above.
    pause & exit /b 1
)

echo.
echo ========================================================
echo  Build successful! Launching QuizMaster...
echo ========================================================
echo.

java -cp "%OUT%;%LIB%" %MAIN%

endlocal
