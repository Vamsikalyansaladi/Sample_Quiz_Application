package src;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class QuizService {
    private final List<Question> questions = new ArrayList<>();

    public QuizService() {
        populateQuestions();
    }

    private void populateQuestions() {
        questions.add(new Question(
            1,
            "Which planet in our solar system is known for its prominent ring system?",
            Arrays.asList("Jupiter", "Saturn", "Uranus", "Neptune"),
            1 // Saturn
        ));

        questions.add(new Question(
            2,
            "What is the capital of Australia?",
            Arrays.asList("Sydney", "Melbourne", "Canberra", "Brisbane"),
            2 // Canberra
        ));

        questions.add(new Question(
            3,
            "In Java, what is the default value of a boolean variable defined as a class member?",
            Arrays.asList("true", "false", "null", "undefined"),
            1 // false
        ));

        questions.add(new Question(
            4,
            "Who was the first President of the United States?",
            Arrays.asList("Thomas Jefferson", "Benjamin Franklin", "George Washington", "John Adams"),
            2 // George Washington
        ));

        questions.add(new Question(
            5,
            "Which company originally developed the Android operating system before it was acquired by Google?",
            Arrays.asList("Android Inc.", "Apple", "Nokia", "Motorola"),
            0 // Android Inc.
        ));

        questions.add(new Question(
            6,
            "Who wrote the classic play 'Romeo and Juliet'?",
            Arrays.asList("Charles Dickens", "William Shakespeare", "Mark Twain", "Jane Austen"),
            1 // William Shakespeare
        ));

        questions.add(new Question(
            7,
            "Which artist painted the famous 'Mona Lisa'?",
            Arrays.asList("Vincent van Gogh", "Pablo Picasso", "Leonardo da Vinci", "Michelangelo"),
            2 // Leonardo da Vinci
        ));

        questions.add(new Question(
            8,
            "What is the chemical symbol for Gold?",
            Arrays.asList("Go", "Gd", "Ag", "Au"),
            3 // Au
        ));

        questions.add(new Question(
            9,
            "Approximately how long does it take for light from the Sun to reach Earth?",
            Arrays.asList("8 minutes", "1 minute", "30 minutes", "24 hours"),
            0 // 8 minutes
        ));

        questions.add(new Question(
            10,
            "How many players are on the field for a single standard soccer team during a match?",
            Arrays.asList("9", "10", "11", "12"),
            2 // 11
        ));
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public Question getQuestionById(int id) {
        for (Question q : questions) {
            if (q.getId() == id) {
                return q;
            }
        }
        return null;
    }

    /**
     * Validates if the selected answer index is correct for a given question.
     * 
     * @param questionId The ID of the question.
     * @param selectedIndex The index selected by the user.
     * @return boolean true if correct, false otherwise.
     */
    public boolean validateAnswer(int questionId, int selectedIndex) {
        Question q = getQuestionById(questionId);
        if (q != null) {
            return q.getCorrectOptionIndex() == selectedIndex;
        }
        return false;
    }
}
