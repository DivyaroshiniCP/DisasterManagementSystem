import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class HelpRequestDAO {

    public static void createRequest(String email, String description, String zone) {

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "INSERT INTO help_requests (citizen_email, description, zone) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, email);
            ps.setString(2, description);
            ps.setString(3, zone);

            ps.executeUpdate();

            System.out.println("Help request submitted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static List<String[]> getHelpRequests() {

        List<String[]> requests = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT id, citizen_email, description, zone, status FROM help_requests";

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {

                requests.add(new String[]{
                        rs.getString("id"),
                        rs.getString("citizen_email"),
                        rs.getString("description"),
                        rs.getString("zone"),
                        rs.getString("status")
                });

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return requests;
    }
}