// ==========================================================================
// APP STATE & CONSTANTS
// ==========================================================================
let username = "";
let questions = [];
let currentQuestionIndex = 0;
let score = 0;
let selectedOptionIndex = null;
let isSubmitted = false;

const OPTION_LABELS = ["A", "B", "C", "D"];

// SVG Icons for option feedback
const CORRECT_ICON = `
<svg class="option-status-icon" viewBox="0 0 24 24" width="18" height="18" stroke="currentColor" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round">
    <polyline points="20 6 9 17 4 12"></polyline>
</svg>`;

const WRONG_ICON = `
<svg class="option-status-icon" viewBox="0 0 24 24" width="18" height="18" stroke="currentColor" stroke-width="3" fill="none" stroke-linecap="round" stroke-linejoin="round">
    <line x1="18" y1="6" x2="6" y2="18"></line>
    <line x1="6" y1="6" x2="18" y2="18"></line>
</svg>`;

// ==========================================================================
// DOM ELEMENTS
// ==========================================================================
const startScreen = document.getElementById("start-screen");
const quizScreen = document.getElementById("quiz-screen");
const summaryScreen = document.getElementById("summary-screen");

const usernameInput = document.getElementById("username-input");
const nameError = document.getElementById("name-error");
const startBtn = document.getElementById("start-btn");

const currentQNum = document.getElementById("current-q-num");
const totalQNum = document.getElementById("total-q-num");
const currentScore = document.getElementById("current-score");
const progressBar = document.getElementById("progress-bar");
const questionText = document.getElementById("question-text");
const optionsContainer = document.getElementById("options-container");
const submitBtn = document.getElementById("submit-btn");
const nextBtn = document.getElementById("next-btn");

const congratsText = document.getElementById("congrats-text");
const circleProgress = document.getElementById("circle-progress");
const finalPercentage = document.getElementById("final-percentage");
const finalScoreFraction = document.getElementById("final-score-fraction");
const playerGreeting = document.getElementById("player-greeting");
const performanceMsg = document.getElementById("performance-msg");
const restartBtn = document.getElementById("restart-btn");

// ==========================================================================
// EVENT LISTENERS
// ==========================================================================
document.addEventListener("DOMContentLoaded", () => {
    startBtn.addEventListener("click", handleStartQuiz);
    submitBtn.addEventListener("click", handleSubmitAnswer);
    nextBtn.addEventListener("click", handleNextQuestion);
    restartBtn.addEventListener("click", handleRestartQuiz);

    // Enter key support for input name
    usernameInput.addEventListener("keydown", (e) => {
        if (e.key === "Enter") {
            handleStartQuiz();
        }
    });

    // Clear error message on type
    usernameInput.addEventListener("input", () => {
        nameError.classList.remove("show");
    });
});

// ==========================================================================
// SCREEN NAVIGATION
// ==========================================================================
function switchScreen(fromScreen, toScreen) {
    fromScreen.classList.remove("active");
    setTimeout(() => {
        fromScreen.style.display = "none";
        toScreen.style.display = "block";
        setTimeout(() => {
            toScreen.classList.add("active");
        }, 50);
    }, 400); // match transitions in CSS
}

// ==========================================================================
// START SCREEN LOGIC
// ==========================================================================
async function handleStartQuiz() {
    const enteredName = usernameInput.value.trim();
    if (!enteredName) {
        nameError.classList.add("show");
        usernameInput.focus();
        return;
    }
    username = enteredName;
    
    // Disable start button during fetch
    startBtn.disabled = true;
    startBtn.querySelector("span").innerText = "Loading Quiz...";

    try {
        const response = await fetch("http://localhost:8080/api/questions");
        if (!response.ok) {
            throw new Error("Failed to fetch questions");
        }
        questions = await response.json();
        
        if (questions.length === 0) {
            throw new Error("No questions returned from server");
        }

        // Initialize quiz states
        currentQuestionIndex = 0;
        score = 0;
        totalQNum.innerText = questions.length;
        currentScore.innerText = "0";

        // Transition to Quiz Screen
        switchScreen(startScreen, quizScreen);
        displayQuestion(currentQuestionIndex);
    } catch (err) {
        alert("Unable to connect to the server. Please ensure the Java server is running on port 8080.");
        console.error(err);
    } finally {
        startBtn.disabled = false;
        startBtn.querySelector("span").innerText = "Begin Challenge";
    }
}

// ==========================================================================
// QUIZ GAMEPLAY LOGIC
// ==========================================================================
function displayQuestion(index) {
    selectedOptionIndex = null;
    isSubmitted = false;

    const question = questions[index];
    
    // Update Header Indicators
    currentQNum.innerText = index + 1;
    const progressPercent = ((index + 1) / questions.length) * 100;
    progressBar.style.width = `${progressPercent}%`;

    // Render Question Text
    questionText.innerText = question.text;

    // Render Option Cards
    optionsContainer.innerHTML = "";
    question.options.forEach((option, idx) => {
        const optionBtn = document.createElement("button");
        optionBtn.className = "option-btn";
        optionBtn.setAttribute("data-index", idx);
        
        optionBtn.innerHTML = `
            <div style="display: flex; align-items: center; gap: 14px;">
                <span class="option-badge">${OPTION_LABELS[idx]}</span>
                <span class="option-text">${escapeHTML(option)}</span>
            </div>
            <div class="option-status-wrapper"></div>
        `;
        
        optionBtn.addEventListener("click", () => handleSelectOption(idx));
        optionsContainer.appendChild(optionBtn);
    });

    // Reset action buttons
    submitBtn.disabled = true;
    submitBtn.classList.remove("hidden");
    nextBtn.classList.add("hidden");
}

function handleSelectOption(index) {
    if (isSubmitted) return;

    selectedOptionIndex = index;
    submitBtn.disabled = false;

    // Toggle CSS classes on options
    const optionButtons = optionsContainer.querySelectorAll(".option-btn");
    optionButtons.forEach((btn, idx) => {
        if (idx === index) {
            btn.classList.add("selected");
        } else {
            btn.classList.remove("selected");
        }
    });
}

async function handleSubmitAnswer() {
    if (selectedOptionIndex === null || isSubmitted) return;
    isSubmitted = true;

    // Lock option buttons and submit button
    submitBtn.disabled = true;
    const optionButtons = optionsContainer.querySelectorAll(".option-btn");
    optionButtons.forEach(btn => btn.classList.add("locked"));

    const currentQuestion = questions[currentQuestionIndex];

    try {
        const response = await fetch("http://localhost:8080/api/submit", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                questionId: currentQuestion.id,
                selectedIndex: selectedOptionIndex
            })
        });

        if (!response.ok) {
            throw new Error("Answer validation request failed");
        }

        const data = await response.json(); // {correct: boolean, correctOptionIndex: number}
        const correctIndex = data.correctOptionIndex;

        // Apply visual highlights
        optionButtons.forEach((btn, idx) => {
            const statusWrapper = btn.querySelector(".option-status-wrapper");
            
            if (idx === correctIndex) {
                // Highlight the correct answer in Green
                btn.classList.remove("selected");
                btn.classList.add("correct");
                statusWrapper.innerHTML = CORRECT_ICON;
            } else if (idx === selectedOptionIndex) {
                // User picked wrong, highlight in Red
                btn.classList.remove("selected");
                btn.classList.add("wrong");
                statusWrapper.innerHTML = WRONG_ICON;
            } else {
                // Dim all other options
                btn.classList.add("dimmed");
            }
        });

        // Update score if correct
        if (data.correct) {
            score++;
            currentScore.innerText = score;
        }

        // Show Next button and hide Submit button
        submitBtn.classList.add("hidden");
        nextBtn.classList.remove("hidden");
        nextBtn.focus();

    } catch (err) {
        alert("Server error validating answer. Please reload or check connection.");
        console.error(err);
        isSubmitted = false;
        optionButtons.forEach(btn => btn.classList.remove("locked"));
        submitBtn.disabled = false;
    }
}

function handleNextQuestion() {
    currentQuestionIndex++;
    if (currentQuestionIndex < questions.length) {
        displayQuestion(currentQuestionIndex);
    } else {
        // Quiz completed
        switchScreen(quizScreen, summaryScreen);
        showSummary();
    }
}

// ==========================================================================
// SUMMARY SCREEN LOGIC
// ==========================================================================
function showSummary() {
    const totalQuestions = questions.length;
    const percentage = Math.round((score / totalQuestions) * 100);

    // Animate Circular Progress
    // R = 50 -> Circumference = 2 * PI * R = 314
    const circumference = 314;
    const offset = circumference - (score / totalQuestions) * circumference;
    
    // Trigger progress fill after animation screen finishes entering
    setTimeout(() => {
        circleProgress.style.strokeDashoffset = offset;
    }, 450);

    // Update Scores
    finalPercentage.innerText = `${percentage}%`;
    finalScoreFraction.innerText = `${score} / ${totalQuestions}`;
    playerGreeting.innerText = `Great job, ${escapeHTML(username)}!`;

    // Personalized Message
    if (percentage === 100) {
        congratsText.innerText = "Flawless Victory! 🎉";
        performanceMsg.innerText = "You answered every single question correctly! You're a true trivia master.";
    } else if (percentage >= 80) {
        congratsText.innerText = "Exceptional Job! 🌟";
        performanceMsg.innerText = "Incredible score! Your general knowledge is truly impressive.";
    } else if (percentage >= 50) {
        congratsText.innerText = "Well Played! 👍";
        performanceMsg.innerText = "Good performance! You have a solid grasp, but there is still room to grow.";
    } else {
        congratsText.innerText = "Keep Learning! 📚";
        performanceMsg.innerText = "Don't give up! Quiz again and see if you can beat your score.";
    }
}

function handleRestartQuiz() {
    // Reset inputs
    usernameInput.value = "";
    nameError.classList.remove("show");

    // Reset progress wheel stroke offset
    circleProgress.style.strokeDashoffset = 314;

    // Transition back to Start Screen
    switchScreen(summaryScreen, startScreen);
}

// ==========================================================================
// UTILITY FUNCTIONS
// ==========================================================================
function escapeHTML(str) {
    if (!str) return "";
    return str.replace(/[&<>'"]/g, 
        tag => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            "'": '&#39;',
            '"': '&quot;'
        }[tag] || tag)
    );
}
