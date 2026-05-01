import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.animation.*;
import javafx.util.Duration;

import java.io.*;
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
    private Stage mainStage;

    @Override
    public void start(Stage stage) {
        this.mainStage = stage;
        loadQuestions();

        Scene scene = new Scene(root, 900, 700);

        try {
            File cssFile = new File("style.css");
            if (cssFile.exists()) {
                scene.getStylesheets().add(cssFile.toURI().toString());
            }
        } catch (Exception e) {
            System.out.println("CSS load error");
        }

        stage.setTitle("Ultimate Quiz Challenge");
        stage.setScene(scene);
        stage.show();

        showMenu();
    }

    private void showMenu() {
        root.getChildren().clear();
        card.getChildren().clear();
        card.setAlignment(Pos.CENTER);

        Label title = new Label("QUIZ MASTER PRO");
        title.setStyle("-fx-font-size: 42px; -fx-text-fill: #ffffff; -fx-font-weight: bold;");

        Button startBtn = new Button("Start Quiz");
        startBtn.getStyleClass().add("button");
        startBtn.setPrefWidth(300);
        startBtn.setOnAction(e -> {
            if (allQuestions.isEmpty()) {
                showError("No questions found! Add some in Admin mode.");
            } else {
                startQuiz();
            }
        });

        Button adminBtn = new Button("Admin Dashboard");
        adminBtn.getStyleClass().add("button");
        adminBtn.setStyle("-fx-background-color: linear-gradient(to right, #475569, #64748b);");
        adminBtn.setPrefWidth(300);
        adminBtn.setOnAction(e -> showLogin());

        card.getChildren().addAll(title, startBtn, adminBtn);
        root.getChildren().add(card);
    }

    private void showLogin() {
        root.getChildren().clear();
        VBox loginCard = new VBox(20);
        loginCard.getStyleClass().add("card");
        loginCard.setMaxWidth(400);
        loginCard.setAlignment(Pos.CENTER);

        Label loginTitle = new Label("ADMIN ACCESS");
        loginTitle.getStyleClass().add("title-label");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter Password");
        passField.setMaxWidth(300);

        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("button");
        loginBtn.setPrefWidth(300);

        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #ef4444;");

        loginBtn.setOnAction(e -> {
            if (passField.getText().equals("harshil")) {
                showAdminDashboard();
            } else {
                errorLabel.setText("Incorrect Password!");
                shakeAnimation(loginCard);
            }
        });

        Button backBtn = new Button("Back to Menu");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> showMenu());

        loginCard.getChildren().addAll(loginTitle, passField, loginBtn, errorLabel, backBtn);
        root.getChildren().add(loginCard);
    }

    private void showAdminDashboard() {
        root.getChildren().clear();
        VBox adminCard = new VBox(15);
        adminCard.getStyleClass().add("card");
        adminCard.setMaxWidth(600);
        adminCard.setAlignment(Pos.TOP_CENTER);

        Label adminTitle = new Label("ADD NEW QUESTION");
        adminTitle.getStyleClass().add("title-label");

        TextField qField = new TextField();
        qField.setPromptText("Question Text");

        TextField[] optFields = new TextField[4];
        for (int i = 0; i < 4; i++) {
            optFields[i] = new TextField();
            optFields[i].setPromptText("Option " + (i + 1));
        }

        ComboBox<Integer> correctCombo = new ComboBox<>();
        correctCombo.getItems().addAll(1, 2, 3, 4);
        correctCombo.setPromptText("Select Correct Option Number");
        correctCombo.setPrefWidth(Double.MAX_VALUE);

        Button saveBtn = new Button("Save Question");
        saveBtn.getStyleClass().add("button");
        saveBtn.setPrefWidth(Double.MAX_VALUE);

        saveBtn.setOnAction(e -> {
            if (qField.getText().isEmpty() || correctCombo.getValue() == null) {
                showError("Please fill all fields");
                return;
            }
            for (TextField f : optFields) {
                if (f.getText().isEmpty()) {
                    showError("Please fill all options");
                    return;
                }
            }

            String qText = qField.getText();
            String[] opts = {optFields[0].getText(), optFields[1].getText(), optFields[2].getText(), optFields[3].getText()};
            int correct = correctCombo.getValue();

            Question newQ = new Question(qText, opts, correct);
            if (saveQuestionToFile(newQ)) {
                allQuestions.add(newQ);
                showSuccess("Question Added Successfully!");
                qField.clear();
                for (TextField f : optFields) f.clear();
                correctCombo.setValue(null);
            }
        });

        Button backBtn = new Button("Finish & Exit");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> showMenu());

        Button manageBtn = new Button("Manage Existing Questions");
        manageBtn.getStyleClass().add("button");
        manageBtn.setStyle("-fx-background-color: #6366f1;");
        manageBtn.setPrefWidth(Double.MAX_VALUE);
        manageBtn.setOnAction(e -> showManageQuestions());

        adminCard.getChildren().addAll(adminTitle, new Label("Question:"), qField, 
            new Label("Options:"), optFields[0], optFields[1], optFields[2], optFields[3],
            new Label("Correct Answer:"), correctCombo, saveBtn, manageBtn, backBtn);

        // Styling helper for labels in admin card
        adminCard.getChildren().forEach(n -> {
            if (n instanceof Label && !n.getStyleClass().contains("title-label")) {
                n.getStyleClass().add("form-label");
            }
        });

        root.getChildren().add(adminCard);
    }

    private boolean saveQuestionToFile(Question q) {
        try {
            File file = new File("questions.txt");
            boolean needsNewline = false;
            
            // Check if file has content and if it ends with a newline
            if (file.exists() && file.length() > 0) {
                try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
                    raf.seek(file.length() - 1);
                    int lastByte = raf.read();
                    if (lastByte != '\n' && lastByte != '\r') {
                        needsNewline = true;
                    }
                }
            }

            try (FileWriter fw = new FileWriter(file, true);
                 BufferedWriter bw = new BufferedWriter(fw);
                 PrintWriter out = new PrintWriter(bw)) {
                
                if (needsNewline) {
                    out.println();
                }
                
                StringBuilder sb = new StringBuilder();
                sb.append(q.getQuestion()).append("|");
                sb.append(q.getOption(0)).append("|");
                sb.append(q.getOption(1)).append("|");
                sb.append(q.getOption(2)).append("|");
                sb.append(q.getOption(3)).append("|");
                sb.append(q.getCorrectAnswer());
                
                out.print(sb.toString()); // Use print + println for consistency
                out.println(); 
                return true;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void showManageQuestions() {
        root.getChildren().clear();
        VBox manageCard = new VBox(20);
        manageCard.getStyleClass().add("card");
        manageCard.setMaxWidth(800);
        manageCard.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("MANAGE QUESTIONS");
        title.getStyleClass().add("title-label");

        VBox listContainer = new VBox(10);
        listContainer.getStyleClass().add("manage-list");

        for (Question q : allQuestions) {
            HBox row = new HBox(15);
            row.getStyleClass().add("manage-item");
            row.setAlignment(Pos.CENTER_LEFT);

            Label qLabel = new Label(q.getQuestion());
            qLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
            qLabel.setWrapText(true);
            HBox.setHgrow(qLabel, Priority.ALWAYS);

            Button delBtn = new Button("Delete");
            delBtn.getStyleClass().add("delete-button");
            delBtn.setOnAction(e -> {
                if (deleteQuestion(q)) {
                    listContainer.getChildren().remove(row);
                }
            });

            row.getChildren().addAll(qLabel, delBtn);
            listContainer.getChildren().add(row);
        }

        ScrollPane scroll = new ScrollPane(listContainer);
        scroll.getStyleClass().add("scroll-pane");
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(500);

        Button backBtn = new Button("Back to Admin");
        backBtn.getStyleClass().add("back-button");
        backBtn.setOnAction(e -> showAdminDashboard());

        manageCard.getChildren().addAll(title, scroll, backBtn);
        root.getChildren().add(manageCard);
    }

    private boolean deleteQuestion(Question q) {
        allQuestions.remove(q);
        try (PrintWriter out = new PrintWriter(new FileWriter("questions.txt"))) {
            for (Question question : allQuestions) {
                StringBuilder sb = new StringBuilder();
                sb.append(question.getQuestion()).append("|");
                sb.append(question.getOption(0)).append("|");
                sb.append(question.getOption(1)).append("|");
                sb.append(question.getOption(2)).append("|");
                sb.append(question.getOption(3)).append("|");
                sb.append(question.getCorrectAnswer());
                out.println(sb.toString());
            }
            return true;
        } catch (IOException e) {
            showError("Error deleting question!");
            e.printStackTrace();
            return false;
        }
    }

    private void showSuccess(String message) {
        Label success = new Label(message);
        success.setStyle("-fx-text-fill: #22c55e; -fx-font-size: 16px;");
        VBox currentCard = (VBox) root.getChildren().get(0);
        currentCard.getChildren().add(currentCard.getChildren().size() - 1, success);
        
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> currentCard.getChildren().remove(success));
        pause.play();
    }

    private void startQuiz() {
        index = 0;
        score = 0;
        wrongDetails.clear();
        Collections.shuffle(allQuestions);
        testQuestions = new ArrayList<>(allQuestions.subList(0, Math.min(10, allQuestions.size())));
        
        root.getChildren().clear();
        setupUI();
        showQuestion();
    }

    private void setupUI() {
        card.getChildren().clear();
        group = new ToggleGroup(); // Fix: Reset ToggleGroup to prevent accumulation of old radio buttons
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
        err.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 16px;");
        if (!root.getChildren().isEmpty() && root.getChildren().get(0) instanceof VBox) {
            VBox currentCard = (VBox) root.getChildren().get(0);
            if (!currentCard.getChildren().contains(err)) {
                currentCard.getChildren().add(currentCard.getChildren().size() - 1, err);
                PauseTransition pause = new PauseTransition(Duration.seconds(2));
                pause.setOnFinished(e -> currentCard.getChildren().remove(err));
                pause.play();
            }
        } else {
            root.getChildren().add(err);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}