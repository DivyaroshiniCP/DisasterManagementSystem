import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import io.jsonwebtoken.Claims;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class Dashboard {

    public void show(Stage stage) {
    	

        try {

            // 🔐 Check token exists
            if (Session.currentToken == null) {
                new Alert(Alert.AlertType.ERROR, "Please login first!").show();
                return;
            }

            // 🔐 Validate token
            Claims claims = JwtUtil.validateToken(Session.currentToken);
            String role = claims.get("role").toString();

            // 🔐 Check role
            if (!role.equalsIgnoreCase("admin")) {
                new Alert(Alert.AlertType.ERROR, "Access Denied").show();
                return;
            }

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Invalid or Expired Session").show();
            return;
        }


        // ===== TITLE =====
        Label welcome = new Label("Welcome to Disaster Management Dashboard");
        welcome.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        welcome.setTextFill(Color.WHITE);

        // ===== SUBTITLE =====
        Label subtitle = new Label("Manage reports and monitor emergencies efficiently");
        subtitle.setTextFill(Color.LIGHTGRAY);

        // ===== ACTION BUTTONS =====
        Button viewReports = new Button("View Reports");
        Button addReport = new Button("Add Report");
        Button broadcastBtn = new Button("Broadcast Alert");
        Button helpRequestsBtn = new Button("View Help Requests");
        Button rescueOpsBtn = new Button("Rescue Operations");
        Button logoutBtn = new Button("Logout");

        String buttonStyle =
                "-fx-background-color: #22c55e;" +
                "-fx-text-fill: black;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 20 8 20;";

        viewReports.setStyle(buttonStyle);
        addReport.setStyle(buttonStyle);
        broadcastBtn.setStyle(buttonStyle);
        helpRequestsBtn.setStyle(buttonStyle);
        rescueOpsBtn.setStyle(buttonStyle);
        logoutBtn.setStyle(
                "-fx-background-color: #ef4444;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 20 8 20;"
        );

        // ===== BUTTON ACTIONS =====
        viewReports.setOnAction(e -> {

            Stage alertStage = new Stage();

            TableView<String[]> table = new TableView<>();

            TableColumn<String[], String> idCol = new TableColumn<>("ID");
            idCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

            TableColumn<String[], String> typeCol = new TableColumn<>("Type");
            typeCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

            TableColumn<String[], String> severityCol = new TableColumn<>("Severity");
            severityCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));

            TableColumn<String[], String> locationCol = new TableColumn<>("Location");
            locationCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

            table.getColumns().addAll(idCol, typeCol, severityCol, locationCol);

            // Load pending alerts
            System.out.println("Loading ONLY PENDING alerts...");
            java.util.List<String[]> alerts = AlertDAO.getPendingAlerts();
            javafx.collections.ObservableList<String[]> data =
                    javafx.collections.FXCollections.observableArrayList(alerts);

            table.setItems(data);

            Button approveBtn = new Button("Approve Selected");

            approveBtn.setOnAction(ev -> {

                String[] selected = table.getSelectionModel().getSelectedItem();

                if (selected != null) {

                    int id = Integer.parseInt(selected[0]);

                    AlertDAO.approveAlert(id);

                    table.getItems().remove(selected);
                }
            });

            VBox layout = new VBox(10, table, approveBtn);
            layout.setPadding(new Insets(20));

            Scene scene = new Scene(layout, 600, 400);
            alertStage.setScene(scene);
            alertStage.setTitle("Pending Alerts");
            alertStage.show();
        });
        
        broadcastBtn.setOnAction(e -> {

            Stage broadcastStage = new Stage();

            TextField titleField = new TextField();
            titleField.setPromptText("Enter Alert Title");

            TextArea descArea = new TextArea();
            descArea.setPromptText("Enter Alert Description");

            ComboBox<String> zoneBox = new ComboBox<>();
            zoneBox.getItems().addAll(
                    "Coastal Area",
                    "Mountain Region",
                    "Urban Area",
                    "Flood Plains"
            );
            zoneBox.setPromptText("Select Zone");

            Button sendBtn = new Button("Broadcast Alert");

            sendBtn.setOnAction(ev -> {

                String title = titleField.getText();
                String desc = descArea.getText();
                String zone = zoneBox.getValue();

                BroadcastDAO.broadcastAlert(title, desc, zone);

                new Alert(Alert.AlertType.INFORMATION, "Alert Broadcasted!").show();

                broadcastStage.close();
            });

            VBox layout = new VBox(10, titleField, descArea, zoneBox, sendBtn);
            layout.setPadding(new Insets(20));

            Scene scene = new Scene(layout, 400, 300);
            broadcastStage.setScene(scene);
            broadcastStage.setTitle("Broadcast Alert");
            broadcastStage.show();
        });
        
        addReport.setOnAction(e ->
                new Alert(Alert.AlertType.INFORMATION, "Add Report Clicked").show()
        );

        logoutBtn.setOnAction(e -> {
            new AuthPage().start(stage); // Back to Login
        });
        
        helpRequestsBtn.setOnAction(e -> {

            Stage helpStage = new Stage();

            TableView<String[]> table = new TableView<>();

            TableColumn<String[], String> idCol = new TableColumn<>("ID");
            idCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

            TableColumn<String[], String> emailCol = new TableColumn<>("Citizen");
            emailCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

            TableColumn<String[], String> descCol = new TableColumn<>("Description");
            descCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));

            TableColumn<String[], String> zoneCol = new TableColumn<>("Zone");
            zoneCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

            TableColumn<String[], String> statusCol = new TableColumn<>("Status");
            statusCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[4]));

            table.getColumns().addAll(idCol, emailCol, descCol, zoneCol, statusCol);

            java.util.List<String[]> requests = HelpRequestDAO.getHelpRequests();

            ObservableList<String[]> data =
                    FXCollections.observableArrayList(requests);

            table.setItems(data);

            VBox layout = new VBox(10, table);
            layout.setPadding(new Insets(20));

            Scene scene = new Scene(layout, 700, 400);

            helpStage.setTitle("Citizen Help Requests");
            helpStage.setScene(scene);
            helpStage.show();
        });
        
        rescueOpsBtn.setOnAction(e -> {

            Stage rescueStage = new Stage();

            ComboBox<String> zoneCombo = new ComboBox<>();
            zoneCombo.getItems().addAll(
                    "Coastal Area",
                    "Hill Region",
                    "Flood Zone"
            );
            zoneCombo.setPromptText("Select Zone");

            ComboBox<String> responderCombo = new ComboBox<>();
            responderCombo.getItems().addAll(
                    "Responder 1",
                    "Responder 2",
                    "Responder 3"
            );
            responderCombo.setPromptText("Select Responder");

            TextArea taskArea = new TextArea();
            taskArea.setPromptText("Enter Task Description");
            TextField latField = new TextField();
            latField.setPromptText("Enter Latitude");

            TextField lngField = new TextField();
            lngField.setPromptText("Enter Longitude");

            TableView<String[]> table = new TableView<>();

            TableColumn<String[], String> idCol = new TableColumn<>("ID");
            idCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

            TableColumn<String[], String> zoneCol = new TableColumn<>("Zone");
            zoneCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

            TableColumn<String[], String> responderCol = new TableColumn<>("Responder");
            responderCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[2]));

            TableColumn<String[], String> taskCol = new TableColumn<>("Task");
            taskCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

            TableColumn<String[], String> statusCol = new TableColumn<>("Status");
            statusCol.setCellValueFactory(data ->
                    new javafx.beans.property.SimpleStringProperty(data.getValue()[4]));

            table.getColumns().addAll(idCol, zoneCol, responderCol, taskCol, statusCol);


            // Load tasks initially
            java.util.List<String[]> tasks = RescueTaskDAO.getTasks();
            ObservableList<String[]> data = FXCollections.observableArrayList(tasks);
            table.setItems(data);


            // Assign Button
            Button assignBtn = new Button("Assign Task");

            assignBtn.setOnAction(ev -> {

                String zone = zoneCombo.getValue();
                String responder = responderCombo.getValue();
                String task = taskArea.getText();

                if(zone == null || responder == null || task.isEmpty()
                        || latField.getText().isEmpty() || lngField.getText().isEmpty()){
                    new Alert(Alert.AlertType.ERROR,"Fill all fields").show();
                    return;
                }

                double lat, lng;

                try {
                    lat = Double.parseDouble(latField.getText());
                    lng = Double.parseDouble(lngField.getText());
                } catch(Exception ex){
                    new Alert(Alert.AlertType.ERROR,"Invalid coordinates").show();
                    return;
                }

                RescueTaskDAO.assignTask(zone, responder, task, lat, lng);

                java.util.List<String[]> newTasks = RescueTaskDAO.getTasks();
                table.setItems(FXCollections.observableArrayList(newTasks));

                new Alert(Alert.AlertType.INFORMATION,"Task Assigned").show();

            }); 
            
            Button updateBtn = new Button("Mark Completed");
            updateBtn.setOnAction(ev -> {

                String[] selected = table.getSelectionModel().getSelectedItem();

                if(selected == null){
                    new Alert(Alert.AlertType.ERROR,"Select a task").show();
                    return;
                }

                int id = Integer.parseInt(selected[0]);

                // Update database
                RescueTaskDAO.updateStatus(id,"COMPLETED");

                // Reload tasks
                java.util.List<String[]> newTasks = RescueTaskDAO.getTasks();

                ObservableList<String[]> newData =
                        FXCollections.observableArrayList(newTasks);

                table.setItems(newData);

                new Alert(Alert.AlertType.INFORMATION,"Task Updated").show();

            });
            VBox layout = new VBox(
                    10,
                    new Label("Assign Rescue Task"),
                    zoneCombo,
                    responderCombo,
                    taskArea,
                    latField,   // 🔥 ADD THIS
                    lngField,   // 🔥 ADD THIS
                    assignBtn,
                    new Label("Active Rescue Tasks"),
                    table,
                    updateBtn
            );
            layout.setPadding(new Insets(20));

            Scene scene = new Scene(layout,600,500);;

            rescueStage.setScene(scene);
            rescueStage.setTitle("Assign Rescue Task");
            rescueStage.show();

        });
        
        Button analyticsBtn = new Button("View Analytics");
        analyticsBtn.setStyle(buttonStyle);
        
        analyticsBtn.setOnAction(e -> {
            new AnalyticsDashboard().show(new Stage());
        });
        
        Button riskBtn = new Button("Risk Dashboard");
        riskBtn.setStyle(buttonStyle);
        
        riskBtn.setOnAction(e -> {
            new RiskDashboard().show(new Stage());
        });
        

        VBox buttonsBox = new VBox(15,
        	    viewReports,
        	    addReport,
        	    broadcastBtn,
        	    helpRequestsBtn,
        	    rescueOpsBtn,
        	    analyticsBtn,
        	    riskBtn,
        	    logoutBtn
        	);        
        buttonsBox.setAlignment(Pos.CENTER);

        // ===== ROOT LAYOUT =====
        VBox root = new VBox(20, welcome, subtitle, buttonsBox);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #0f2027, #203a43, #2c5364);"
        );

        Scene scene = new Scene(root, 700, 500);
        stage.setScene(scene);
        stage.setTitle("Dashboard");
        stage.show();
        
        
    }
}