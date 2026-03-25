import javafx.application.Application;
import io.jsonwebtoken.Claims;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.sql.*;

public class AuthPage extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        Label title = new Label("Authentication");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        title.setTextFill(Color.WHITE);

        // ================= LOGIN PANEL =================
        TextField loginEmail = new TextField();
        loginEmail.setPromptText("Email");

        PasswordField loginPassword = new PasswordField();
        loginPassword.setPromptText("Password");

        TextField visiblePassword = new TextField();
        visiblePassword.setManaged(false);
        visiblePassword.setVisible(false);

        CheckBox showPassword = new CheckBox("Show Password");
        showPassword.setTextFill(Color.WHITE);

        showPassword.setOnAction(e -> {
            if (showPassword.isSelected()) {
                visiblePassword.setText(loginPassword.getText());
                visiblePassword.setVisible(true);
                visiblePassword.setManaged(true);
                loginPassword.setVisible(false);
                loginPassword.setManaged(false);
            } else {
                loginPassword.setText(visiblePassword.getText());
                loginPassword.setVisible(true);
                loginPassword.setManaged(true);
                visiblePassword.setVisible(false);
                visiblePassword.setManaged(false);
            }
        });

        Button loginBtn = new Button("Login");

        VBox loginBox = new VBox(10,
                loginEmail,
                loginPassword,
                visiblePassword,
                showPassword,
                loginBtn
        );

        // ================= REGISTER PANEL =================
        TextField regEmail = new TextField();
        regEmail.setPromptText("Email");

        TextField regName = new TextField();
        regName.setPromptText("Full Name");

        TextField regPhone = new TextField();
        regPhone.setPromptText("Phone Number");

        TextField regLocation = new TextField();
        regLocation.setPromptText("Location");

        PasswordField regPassword = new PasswordField();
        regPassword.setPromptText("Password");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Admin", "Citizen", "Responder");
        roleBox.setPromptText("Select Role");

        Button registerBtn = new Button("Register");

        VBox registerBox = new VBox(10,
                regEmail,
                regName,
                regPhone,
                regLocation,
                regPassword,
                roleBox,
                registerBtn
        );

        registerBox.setVisible(false);
        registerBox.setManaged(false);

        // ================= SWITCH LINK =================
        Hyperlink switchLink = new Hyperlink("Don't have an account? Sign up");
        switchLink.setTextFill(Color.LIGHTGREEN);

        switchLink.setOnAction(e -> {
            boolean showingLogin = loginBox.isVisible();
            loginBox.setVisible(!showingLogin);
            loginBox.setManaged(!showingLogin);

            registerBox.setVisible(showingLogin);
            registerBox.setManaged(showingLogin);

            if (showingLogin) {
                switchLink.setText("Already have an account? Login");
            } else {
                switchLink.setText("Don't have an account? Sign up");
            }
        });

        // ================= LOGIN ACTION =================
        loginBtn.setOnAction(e -> {

            String email = loginEmail.getText();
            String password = showPassword.isSelected() ?
                    visiblePassword.getText() :
                    loginPassword.getText();

            try (Connection conn = DBConnection.getConnection()) {

                String sql = "SELECT role FROM users WHERE email=? AND password=?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                stmt.setString(2, password);

                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {

                    String role = rs.getString("role");
                    System.out.println("Login Successful!");

                    // 🔐 Generate JWT
                    String token = JwtUtil.generateToken(email, role);
                    Session.currentToken = token;
                    System.out.println("===== JWT GENERATED =====");
                    System.out.println(token);
                    System.out.println("=========================");

                    try {
                        // 🔐 Validate JWT before opening dashboard
                        Claims claims = JwtUtil.validateToken(Session.currentToken);
                        String userRole = claims.get("role").toString();

                        if (userRole.equalsIgnoreCase("admin")) {

                            new Dashboard().show(stage);

                        } else if (userRole.equalsIgnoreCase("responder")) {

                            new ResponderDashboard().show(stage);

                        } else {

                            new CitizenDashboard().show(stage);
                        }

                    } catch (Exception ex2) {
                        new Alert(Alert.AlertType.ERROR,
                                "Session expired. Please login again.").show();
                    }

                }else {
                    new Alert(Alert.AlertType.ERROR,
                            "Invalid Credentials").show();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ================= REGISTER ACTION =================
        registerBtn.setOnAction(e -> {

            if (roleBox.getValue() == null) {
                new Alert(Alert.AlertType.ERROR,
                        "Please select a role").show();
                return;
            }

            try (Connection conn = DBConnection.getConnection()) {

                String sql = "INSERT INTO users (email,name,phone,location,password,role) VALUES (?,?,?,?,?,?)";
                PreparedStatement stmt = conn.prepareStatement(sql);

                stmt.setString(1, regEmail.getText());
                stmt.setString(2, regName.getText());
                stmt.setString(3, regPhone.getText());
                stmt.setString(4, regLocation.getText());
                stmt.setString(5, regPassword.getText());
                stmt.setString(6, roleBox.getValue().toLowerCase());

                stmt.executeUpdate();

                new Alert(Alert.AlertType.INFORMATION,
                        "Registration Successful!").show();

                regEmail.clear();
                regName.clear();
                regPhone.clear();
                regLocation.clear();
                regPassword.clear();
                roleBox.setValue(null);

            } catch (SQLIntegrityConstraintViolationException ex) {
                new Alert(Alert.AlertType.ERROR,
                        "Email already exists!").show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // ================= STYLING =================
        String fieldStyle =
                "-fx-background-color: rgba(255,255,255,0.1);" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: #cccccc;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 8;";

        loginEmail.setStyle(fieldStyle);
        loginPassword.setStyle(fieldStyle);
        visiblePassword.setStyle(fieldStyle);
        regEmail.setStyle(fieldStyle);
        regName.setStyle(fieldStyle);
        regPhone.setStyle(fieldStyle);
        regLocation.setStyle(fieldStyle);
        regPassword.setStyle(fieldStyle);
        roleBox.setStyle(fieldStyle);

        loginBtn.setStyle(
                "-fx-background-color: #22c55e;" +
                "-fx-text-fill: black;" +
                "-fx-font-weight: bold;"
        );

        registerBtn.setStyle(
                "-fx-background-color: #22c55e;" +
                "-fx-text-fill: black;" +
                "-fx-font-weight: bold;"
        );

        VBox root = new VBox(15,
                title,
                loginBox,
                registerBox,
                switchLink
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #0f2027, #203a43, #2c5364);"
        );

        Scene scene = new Scene(root, 450, 700);
        stage.setScene(scene);
        stage.setTitle("Authentication");
        stage.show();
    }
}