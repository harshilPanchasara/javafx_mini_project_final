import java.util.Arrays;

public class Question {

    private String question;
    private String[] options;
    private int correctAnswer; // 1-indexed

    public Question(String question, String[] options, int correctAnswer) {
        if (options.length != 4) {
            throw new IllegalArgumentException("Must have 4 options");
        }
        if (correctAnswer < 1 || correctAnswer > 4) {
            throw new IllegalArgumentException("Answer must be 1-4");
        }

        this.question = question;
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public String getQuestion() {
        return question;
    }

    public String getOption(int index) {
        if (index < 0 || index >= options.length) {
            return "Invalid";
        }
        return options[index];
    }

    public String getCorrectAnswerText() {
        return options[correctAnswer - 1];
    }

    public boolean isCorrect(int selected) {
        return selected == correctAnswer;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    @Override
    public String toString() {
        return question + " (" + getCorrectAnswerText() + ")";
    }
}