import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Insets;

public class RiskDashboard {

    public void show(Stage stage) {

        int highRisk = AnalyticsDAO.getHighRiskAreaCount();
        double engagement = AnalyticsDAO.getEngagementRate();

        Label title = new Label("Risk Assessment & Notifications");

        Label riskLabel = new Label("High-Risk Areas: " + highRisk);
        Label engagementLabel = new Label("Engagement: " + String.format("%.2f", engagement) + "%");

        VBox root = new VBox(20, title, riskLabel, engagementLabel);
        root.setPadding(new Insets(20));

        stage.setTitle("Risk Dashboard");
        stage.setScene(new Scene(root, 400, 250));
        stage.show();
    }
}