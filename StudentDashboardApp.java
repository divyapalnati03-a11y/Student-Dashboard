import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class StudentDashboardApp extends Application {

    private Stage stage;

    // Student model
    public static class Student {
        private String name;
        private String studentClass;
        private boolean feesPending;

        public Student(String name, String studentClass, boolean feesPending) {
            this.name = name;
            this.studentClass = studentClass;
            this.feesPending = feesPending;
        }

        public String getName() { return name; }
        public String getStudentClass() { return studentClass; }
        public String getFeesStatus() { return feesPending ? "Pending" : "Paid"; }
        public boolean isFeesPending() { return feesPending; }
    }

    private ObservableList<Student> students = FXCollections.observableArrayList(
            new Student("Aarav", "10", true),
            new Student("Diya", "9", false),
            new Student("Rohan", "10", true),
            new Student("Meera", "8", false)
    );

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Modern Student Dashboard");
        stage.setScene(createLoginScene());
        stage.show();
    }

    // ---------------- LOGIN PAGE ----------------
    private Scene createLoginScene() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));

        Label title = new Label("Student Login");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField email = new TextField();
        email.setPromptText("Email");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label error = new Label();
        error.setStyle("-fx-text-fill: red;");

        Button loginBtn = new Button("Login");
        loginBtn.setPrefWidth(200);
        loginBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        loginBtn.setOnAction(e -> {
            if (!email.getText().contains("@")) {
                error.setText("Enter valid email");
            } else if (password.getText().length() < 6) {
                error.setText("Password must be at least 6 characters");
            } else {
                stage.setScene(createDashboardScene());
            }
        });

        root.getChildren().addAll(title, email, password, error, loginBtn);
        return new Scene(root, 400, 450);
    }

    // ---------------- DASHBOARD ----------------
    private Scene createDashboardScene() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label heading = new Label("Dashboard");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        HBox cards = new HBox(20,
                createCard("Total Students", String.valueOf(students.size())),
                createCard("Pending Fees", String.valueOf(
                        students.stream().filter(Student::isFeesPending).count()))
        );

        TextField search = new TextField();
        search.setPromptText("Search by name");

        ComboBox<String> filterClass = new ComboBox<>();
        filterClass.getItems().addAll("All", "8", "9", "10");
        filterClass.setValue("All");

        HBox filters = new HBox(10, search, filterClass);

        TableView<Student> table = new TableView<>(students);

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> classCol = new TableColumn<>("Class");
        classCol.setCellValueFactory(new PropertyValueFactory<>("studentClass"));

        TableColumn<Student, String> feesCol = new TableColumn<>("Fees Status");
        feesCol.setCellValueFactory(new PropertyValueFactory<>("feesStatus"));

        table.getColumns().addAll(nameCol, classCol, feesCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        search.textProperty().addListener((obs, o, n) -> applyFilter(table, search, filterClass));
        filterClass.valueProperty().addListener((obs, o, n) -> applyFilter(table, search, filterClass));

        root.getChildren().addAll(heading, cards, filters, table);
        return new Scene(root, 900, 600);
    }

    private VBox createCard(String title, String value) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);"
        );

        Label t = new Label(title);
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        card.getChildren().addAll(t, v);
        return card;
    }

    private void applyFilter(TableView<Student> table, TextField search, ComboBox<String> filterClass) {
        table.setItems(students.filtered(s ->
                s.getName().toLowerCase().contains(search.getText().toLowerCase()) &&
                (filterClass.getValue().equals("All") || s.getStudentClass().equals(filterClass.getValue()))
        ));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
