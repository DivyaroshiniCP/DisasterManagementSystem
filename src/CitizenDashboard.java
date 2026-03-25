import javafx.geometry.Insets;
import io.jsonwebtoken.Claims;
import javafx.scene.control.Alert;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class CitizenDashboard {

    public void show(Stage stage) {
    	
    	 try {
    	        Claims claims = JwtUtil.validateToken(Session.currentToken);
    	        String role = claims.get("role").toString();

    	        if (!role.equalsIgnoreCase("citizen")) {
    	            new Alert(Alert.AlertType.ERROR, "Access Denied").show();
    	            return;
    	        }

    	    } catch (Exception e) {
    	        new Alert(Alert.AlertType.ERROR, "Session Expired").show();
    	        return;
    	    }

        // ===== Header =====
        Label title = new Label("Citizen Disaster Dashboard");
        title.setFont(new Font("Segoe UI", 26));
        title.setTextFill(Color.WHITE);

        HBox header = new HBox(title);
        header.setPadding(new Insets(20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #1f4068;");

        // ===== Sidebar =====
        Button reportBtn = createMenuButton("Report Disaster");
        Button viewReportsBtn = createMenuButton("View My Reports");
        Button helpBtn = createMenuButton("Request Help");
        Button logoutBtn = createMenuButton("Logout");
        logoutBtn.setOnAction(e -> {
            // 🔐 Clear token
            Session.currentToken = null;

            // 🔄 Go back to login
            new AuthPage().start(stage);
        });

        VBox sidebar = new VBox(20, reportBtn, viewReportsBtn, helpBtn, logoutBtn);
        sidebar.setPadding(new Insets(30));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #162447;");

        // ===== Main Content Area =====
        Label welcomeText = new Label("Welcome, Citizen 👋\nStay Safe and Report Emergencies Easily.");
        welcomeText.setFont(new Font("Segoe UI", 20));
        welcomeText.setTextFill(Color.WHITE);

        VBox alertsBox = new VBox(10);

        List<String[]> broadcasts = BroadcastDAO.getBroadcastAlerts();

        for (String[] alert : broadcasts) {

            Label alertTitle = new Label("⚠ " + alert[0]);
            alertTitle.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#ff4d4d;");

            Label alertZone = new Label("Zone: " + alert[2]);
            alertZone.setStyle("-fx-text-fill:white;");

            VBox alertCard = new VBox(5, alertTitle, alertZone);
            alertCard.setPadding(new Insets(10));
            alertCard.setStyle(
                "-fx-background-color:#1f2937;" +
                "-fx-background-radius:8;"
            );

            alertsBox.getChildren().add(alertCard);
        }

        VBox mainContent = new VBox(20, welcomeText, alertsBox);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f2027, #203a43, #2c5364);");
        mainContent.setPadding(new Insets(20));
        
        
        
        // ===== Root Layout =====
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setLeft(sidebar);
        root.setCenter(mainContent);
        
        viewReportsBtn.setOnAction(e -> {

            TableView<String[]> table = new TableView<>();

            TableColumn<String[], String> typeCol = new TableColumn<>("Type");
            typeCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

            TableColumn<String[], String> severityCol = new TableColumn<>("Severity");
            severityCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

            TableColumn<String[], String> locationCol = new TableColumn<>("Location");
            locationCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));

            table.getColumns().addAll(typeCol, severityCol, locationCol);

            // 🔥 Load VERIFIED alerts only
            java.util.List<String[]> alerts = AlertDAO.getVerifiedAlerts();
            javafx.collections.ObservableList<String[]> data =
                    javafx.collections.FXCollections.observableArrayList(alerts);

            table.setItems(data);

            // Replace center content with table
            mainContent.getChildren().clear();
            mainContent.getChildren().add(table);
        });
        
        helpBtn.setOnAction(e -> {

            TextField zoneField = new TextField();
            zoneField.setPromptText("Enter your zone");

            TextArea descArea = new TextArea();
            descArea.setPromptText("Describe your emergency");

            Button submitBtn = new Button("Submit Request");

            submitBtn.setOnAction(ev -> {

                try {

                    Claims claims = JwtUtil.validateToken(Session.currentToken);
                    String email = claims.getSubject();

                    HelpRequestDAO.createRequest(
                            email,
                            descArea.getText(),
                            zoneField.getText()
                    );

                    new Alert(Alert.AlertType.INFORMATION, "Help request sent!").show();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            });

            VBox form = new VBox(10,
                    new Label("Emergency Zone"),
                    zoneField,
                    new Label("Description"),
                    descArea,
                    submitBtn
            );

            form.setPadding(new Insets(20));

            mainContent.getChildren().clear();
            mainContent.getChildren().add(form);

        });

        Scene scene = new Scene(root, 900, 550);

        stage.setTitle("Citizen Dashboard");
        stage.setScene(scene);
        stage.show();
        
        
    }
    
    

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        button.setPrefHeight(40);
        button.setStyle(
                "-fx-background-color: #1b1b2f;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-background-radius: 8;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color: #e43f5a;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color: #1b1b2f;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;"
                )
        );

        return button;
        
    }
}