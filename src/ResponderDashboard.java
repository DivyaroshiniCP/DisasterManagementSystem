import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.collections.*;
import javafx.scene.web.WebView;
import javafx.scene.web.WebEngine;
import io.jsonwebtoken.Claims;

import java.sql.*;

public class ResponderDashboard {

    public void show(Stage stage) {

        try {
            Claims claims = JwtUtil.validateToken(Session.currentToken);
            String role = claims.get("role").toString();

            if (!role.equalsIgnoreCase("responder")) {
                new Alert(Alert.AlertType.ERROR, "Access Denied").show();
                return;
            }

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Session Expired").show();
            return;
        }

        Label title = new Label("Responder Dashboard");

        TableView<String[]> table = new TableView<>();

        TableColumn<String[], String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[0]));

        TableColumn<String[], String> zoneCol = new TableColumn<>("Zone");
        zoneCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[1]));

        TableColumn<String[], String> taskCol = new TableColumn<>("Task");
        taskCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[3]));

        TableColumn<String[], String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue()[4]));

        table.getColumns().addAll(idCol, zoneCol, taskCol, statusCol);

        // 🔥 Load tasks
        loadTable(table);

        // ✅ BUTTONS
        Button startBtn = new Button("Start Task");
        Button completeBtn = new Button("Complete Task");
        Button viewMapBtn = new Button("View Location on Map");

        // ✅ REPORT AREA
        TextArea reportArea = new TextArea();
        reportArea.setPromptText("Enter incident report...");

        Button submitReportBtn = new Button("Submit Report");

        // 🔥 START TASK
        startBtn.setOnAction(e -> {

            String[] selected = table.getSelectionModel().getSelectedItem();

            if(selected == null){
                new Alert(Alert.AlertType.ERROR,"Select a task").show();
                return;
            }

            int id = Integer.parseInt(selected[0]);

            RescueTaskDAO.updateStatus(id,"IN_PROGRESS");

            loadTable(table);
        });

        // 🔥 COMPLETE TASK
        completeBtn.setOnAction(e -> {

            String[] selected = table.getSelectionModel().getSelectedItem();

            if(selected == null){
                new Alert(Alert.AlertType.ERROR,"Select a task").show();
                return;
            }

            int id = Integer.parseInt(selected[0]);

            RescueTaskDAO.updateStatus(id,"COMPLETED");

            loadTable(table);
        });

        // 🔥 VIEW MAP
        viewMapBtn.setOnAction(e -> {

            String[] selected = table.getSelectionModel().getSelectedItem();

            if(selected == null){
                new Alert(Alert.AlertType.ERROR,"Select a task").show();
                return;
            }

            int id = Integer.parseInt(selected[0]);

            showMap(id);
        });

        // 🔥 SUBMIT REPORT
        submitReportBtn.setOnAction(e -> {

            String[] selected = table.getSelectionModel().getSelectedItem();

            if(selected == null){
                new Alert(Alert.AlertType.ERROR,"Select a task").show();
                return;
            }

            String report = reportArea.getText();

            if(report.isEmpty()){
                new Alert(Alert.AlertType.ERROR,"Enter report").show();
                return;
            }

            int id = Integer.parseInt(selected[0]);

            RescueTaskDAO.submitReport(id, report);

            reportArea.clear();
            loadTable(table);
        });

        // ✅ IMPORTANT: Added viewMapBtn here
        VBox root = new VBox(15, title, table, startBtn, completeBtn, viewMapBtn, reportArea, submitReportBtn);
        root.setStyle("-fx-padding:20; -fx-alignment:center;");

        Scene scene = new Scene(root, 700, 550);

        stage.setTitle("Responder Dashboard");
        stage.setScene(scene);
        stage.show();
    }

    // ✅ LOAD TABLE
    private void loadTable(TableView<String[]> table) {

        java.util.List<String[]> tasks = RescueTaskDAO.getTasks();
        table.setItems(FXCollections.observableArrayList(tasks));
    }

    // ✅ MAP FUNCTION (VERY IMPORTANT)
    private void showMap(int taskId) {

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT latitude, longitude FROM rescue_tasks WHERE id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, taskId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                double lat = rs.getDouble("latitude");
                double lng = rs.getDouble("longitude");

                WebView webView = new WebView();
                WebEngine engine = webView.getEngine();

                String url = "https://www.google.com/maps?q=" + lat + "," + lng;
                engine.load(url);

                Stage mapStage = new Stage();
                mapStage.setTitle("Task Location");

                mapStage.setScene(new Scene(webView, 800, 600));
                mapStage.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}