import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Map;

public class AnalyticsDashboard {

    public void show(Stage stage) {

        // 📈 Line Chart - Tasks per Month
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Disasters Handled Per Month");

        XYChart.Series<String, Number> series = new XYChart.Series<>();

        Map<String, Integer> monthData = AnalyticsDAO.getTasksPerMonth();

        for(String month : monthData.keySet()) {
            series.getData().add(new XYChart.Data<>(month, monthData.get(month)));
        }

        lineChart.getData().add(series);

        // 📊 Bar Chart - Zone Analysis
        CategoryAxis zoneX = new CategoryAxis();
        NumberAxis zoneY = new NumberAxis();

        BarChart<String, Number> barChart = new BarChart<>(zoneX, zoneY);
        barChart.setTitle("High Risk Areas (Zone Analysis)");

        XYChart.Series<String, Number> zoneSeries = new XYChart.Series<>();

        Map<String, Integer> zoneData = AnalyticsDAO.getTasksByZone();

        for(String zone : zoneData.keySet()) {
            zoneSeries.getData().add(new XYChart.Data<>(zone, zoneData.get(zone)));
        }

        barChart.getData().add(zoneSeries);

        VBox root = new VBox(20, lineChart, barChart);

        stage.setTitle("Analytics Dashboard");
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }
}