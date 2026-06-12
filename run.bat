@echo off
echo ===================================================
echo MindFlex Quiz: Compiling and Running Java Backend...
echo ===================================================

if not exist bin mkdir bin

echo Compiling source files...
javac -d bin src\Question.java src\QuizService.java src\QuizServer.java
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo Starting Server on http://localhost:8080 ...
java -cp bin src.QuizServer
if errorlevel 1 (
    echo [ERROR] Failed to start server.
    pause
    exit /b 1
)
