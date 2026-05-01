import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;

import java.io.InputStream;
import java.io.File;
import java.util.*;

public class Main extends Application {

    private List<Question> allQuestions = new ArrayList<>();
    private List<Question> testQuestions = new ArrayList<>();
    private List<String[]> wrongDetails = new ArrayList<>();

    private int index = 0;
    private int score = 0;

    private Label progressLabel = new Label();
    private ProgressBar progressBar = new ProgressBar(0);
    private Label questionLabel = new Label();

    private RadioButton[] radioButtons = new RadioButton[4];
    private ToggleGroup group = new ToggleGroup();
    private Button nextBtn = new Button("Next Question");

    private VBox card = new VBox(25);
    private StackPane root = new StackPane();

    @Override
    public void start(Stage stage) {
        loadQuestions();

        if (allQuestions.isEmpty()) {
            showError("No questions found! Please check questions.txt");
            return;
        }

        Collections.shuffle(allQuestions);
        testQuestions = new ArrayList<>(allQuestions.subList(0, Math.min(10, allQuestions.size())));

        setupUI();

        Scene scene = new Scene(root, 900, 700);

        // ✅ FIXED CSS LOADING (works with run.bat ZIP)
        try {
            File cssFile = new File("style.css");
            if (cssFile.exists()) {
                scene.getStylesheets().add(cssFile.toURI().toString());
            } else {
                System.out.println("style.css not found in root folder");
            }
        } catch (Exception e) {
            System.out.println("CSS load error");
        }

        stage.setTitle("Ultimate Quiz Challenge");
        stage.setScene(scene);
        stage.show();

        showQuestion();
    }

    private void setupUI() {
        progressLabel.getStyleClass().add("title-label");
        questionLabel.getStyleClass().add("question-label");
        progressBar.getStyleClass().add("progress-bar");

        for (int i = 0; i < 4; i++) {
            radioButtons[i] = new RadioButton();
            radioButtons[i].setToggleGroup(group);
            radioButtons[i].setMaxWidth(Double.MAX_VALUE);
            radioButtons[i].getStyleClass().add("radio-button");
        }

        nextBtn.setOnAction(e -> handleNext());
        nextBtn.getStyleClass().add("button");

        card.getStyleClass().add("card");
        card.setMaxWidth(600);
        card.setAlignment(Pos.CENTER);
        card.getChildren().addAll(progressLabel, progressBar, questionLabel,
                radioButtons[0], radioButtons[1], radioButtons[2], radioButtons[3], nextBtn);

        root.getChildren().add(card);
        root.setAlignment(Pos.CENTER);
    }

    private void loadQuestions() {
        try {
            // ✅ FIXED: load from file (works with ZIP)
            File file = new File("questions.txt");
            if (!file.exists()) {
                System.out.println("questions.txt not found!");
                return;
            }

            Scanner sc = new Scanner(file);
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    try {
                        String qText = parts[0];
                        String[] opts = {parts[1], parts[2], parts[3], parts[4]};
                        int correct = Integer.parseInt(parts[5].trim());
                        allQuestions.add(new Question(qText, opts, correct));
                    } catch (Exception e) {
                        System.out.println("Error parsing line: " + line);
                    }
                }
            }
            sc.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showQuestion() {
        if (index < testQuestions.size()) {
            Question q = testQuestions.get(index);

            progressLabel.setText("QUESTION " + (index + 1) + " OF " + testQuestions.size());
            progressBar.setProgress((double) index / testQuestions.size());
            questionLabel.setText(q.getQuestion());

            for (int i = 0; i < 4; i++) {
                radioButtons[i].setText(q.getOption(i));
                radioButtons[i].setSelected(false);
                radioButtons[i].setDisable(false);
                radioButtons[i].setStyle("");
            }

            group.selectToggle(null);

            FadeTransition ft = new FadeTransition(Duration.millis(500), card);
            ft.setFromValue(0.4);
            ft.setToValue(1.0);
            ft.play();

        } else {
            showResult();
        }
    }

    private void handleNext() {
        if (group.getSelectedToggle() == null) {
            shakeAnimation(nextBtn);
            return;
        }

        int selected = group.getToggles().indexOf(group.getSelectedToggle()) + 1;
        Question current = testQuestions.get(index);

        boolean correct = current.isCorrect(selected);
        if (correct) {
            score++;
            nextBtn.setText("Correct! ✨");
            nextBtn.setStyle("-fx-background-color: #22c55e;");
        } else {
            nextBtn.setText("Incorrect ❌");
            nextBtn.setStyle("-fx-background-color: #ef4444;");
            wrongDetails.add(new String[]{
                    current.getQuestion(),
                    current.getOption(selected - 1),
                    current.getCorrectAnswerText() // needs method in Question.java
            });
        }

        for (RadioButton rb : radioButtons) rb.setDisable(true);
        nextBtn.setDisable(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.2));
        pause.setOnFinished(e -> {
            nextBtn.setText("Next Question");
            nextBtn.setStyle("");
            nextBtn.setDisable(false);
            index++;
            showQuestion();
        });
        pause.play();
    }

    private void showResult() {
        card.getChildren().clear();
        progressBar.setProgress(1.0);

        Label finishLabel = new Label("QUIZ COMPLETED");
        finishLabel.getStyleClass().add("title-label");

        Label scoreLabel = new Label(score + " / " + testQuestions.size());
        scoreLabel.setStyle("-fx-font-size: 48px; -fx-text-fill: #ffffff; -fx-font-weight: bold;");

        Label percentLabel = new Label(Math.round((double) score / testQuestions.size() * 100) + "% Score");
        percentLabel.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 20px;");

        Button restartBtn = new Button("Try Again");
        restartBtn.getStyleClass().add("button");
        restartBtn.setOnAction(e -> restartQuiz());

        card.getChildren().addAll(finishLabel, scoreLabel, percentLabel, restartBtn);
    }

    private void restartQuiz() {
        index = 0;
        score = 0;
        wrongDetails.clear();
        Collections.shuffle(allQuestions);
        testQuestions = new ArrayList<>(allQuestions.subList(0, Math.min(10, allQuestions.size())));
        card.getChildren().clear();
        setupUI();
        showQuestion();
    }

    private void shakeAnimation(javafx.scene.Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), node);
        tt.setByX(10);
        tt.setCycleCount(4);
        tt.setAutoReverse(true);
        tt.play();
    }

    private void showError(String message) {
        Label err = new Label(message);
        err.setStyle("-fx-text-fill: red; -fx-font-size: 20px;");
        root.getChildren().add(err);
    }

    public static void main(String[] args) {
        launch(args);
    }
}