# MindFlex Trivia Quiz Application

A beautiful, modern, single-page trivia quiz application with a Java backend and a responsive glassmorphism web frontend.

---

## Features
- **Interactive Gameplay**: Questions are served one by one with progress bars, timers/animations, and instant feedback.
- **Score Keeping**: Automatically tracks score and presents a gorgeous animated results wheel.
- **Anti-Cheat Design**: Correct answer indices are **never** sent to the client during the question fetch phase. Instead, answers are validated securely on the backend, and correct answers are revealed only *after* submission.
- **10 Sample Questions**: Features 10 engaging trivia questions across Science, History, Geography, Programming, Sports, and Art.
- **Premium Aesthetics**: Sleek dark mode design, glowing ambient backdrops, subtle card hover animations, and SVG illustrations.

---

## Project Structure
```
├── public/
│   ├── index.html        # Single-page interface layout
│   ├── style.css         # Custom premium CSS, layouts and glassmorphism styling
│   └── app.js            # App states, API fetches, and front-end interaction logic
├── src/
│   ├── Question.java     # Question model (with safe JSON serialization)
│   ├── QuizService.java  # Questions database and validation operations
│   └── QuizServer.java   # Native Java HTTP Server (serves APIs and frontend)
├── run.bat               # Windows batch compiler and runner
└── README.md             # Documentation and run instructions
```

---

## API Documentation

### 1. Get Questions
* **URL**: `/api/questions`
* **Method**: `GET`
* **Response**: A JSON array of questions *without* correct options (preventing cheating).
* **Sample Payload**:
```json
[
  {
    "id": 1,
    "text": "Which planet in our solar system is known for its prominent ring system?",
    "options": ["Jupiter", "Saturn", "Uranus", "Neptune"]
  }
]
```

### 2. Submit Answer
* **URL**: `/api/submit`
* **Method**: `POST`
* **Request Body**:
```json
{
  "questionId": 1,
  "selectedIndex": 1
}
```
* **Response**: Evaluates the answer on the server and returns confirmation along with the true index.
* **Sample Payload**:
```json
{
  "correct": true,
  "correctOptionIndex": 1
}
```

---

## How to Run

### Option A: Using the Windows Batch File (Recommended)
1. Double-click the `run.bat` file in the root folder, or execute it in your terminal:
   ```cmd
   .\run.bat
   ```
2. The script compiles the Java files and starts the server.
3. Open your browser and go to: **[http://localhost:8080](http://localhost:8080)**.

### Option B: Manual CLI Run
If you prefer running commands manually, execute the following in your command prompt/terminal from the project root:

1. **Compile the code**:
   ```cmd
   mkdir bin
   javac -d bin src\*.java
   ```
2. **Start the server**:
   ```cmd
   java -cp bin src.QuizServer
   ```
3. Open your browser and navigate to: **[http://localhost:8080](http://localhost:8080)**.
