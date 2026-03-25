import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BroadcastDAO {

    public static void broadcastAlert(String title, String description, String zone) {

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "INSERT INTO broadcasts (title, description, zone) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, title);
            ps.setString(2, description);
            ps.setString(3, zone);

            ps.executeUpdate();

            System.out.println("Alert Broadcasted Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static List<String[]> getBroadcastAlerts() {

        List<String[]> alerts = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT title, description, zone FROM broadcasts ORDER BY created_at DESC";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                String title = rs.getString("title");
                String description = rs.getString("description");
                String zone = rs.getString("zone");

                alerts.add(new String[]{title, description, zone});
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return alerts;
    }
}