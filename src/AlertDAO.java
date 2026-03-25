import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class AlertDAO {
	
	public static List<String[]> getVerifiedAlerts() {

	    List<String[]> list = new ArrayList<>();

	    try (Connection conn = DBConnection.getConnection()) {

	        String sql = "SELECT type, severity, location FROM alerts WHERE status = 'VERIFIED'";
	        PreparedStatement ps = conn.prepareStatement(sql);

	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {

	            String[] row = new String[3];
	            row[0] = rs.getString("type");
	            row[1] = rs.getString("severity");
	            row[2] = rs.getString("location");

	            list.add(row);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}
	
	public static List<String[]> getPendingAlerts() {

        List<String[]> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT id, type, severity, location, description FROM alerts WHERE status = 'PENDING'";
            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                String[] row = new String[5];
                row[0] = rs.getString("id");
                row[1] = rs.getString("type");
                row[2] = rs.getString("severity");
                row[3] = rs.getString("location");
                row[4] = rs.getString("description");

                list.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
	
	public static void approveAlert(int id) {

	    try (Connection conn = DBConnection.getConnection()) {

	        String sql = "UPDATE alerts SET status = 'VERIFIED' WHERE id = ?";
	        PreparedStatement ps = conn.prepareStatement(sql);

	        ps.setInt(1, id);
	        ps.executeUpdate();

	        System.out.println("Alert Approved!");

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

    public static void insertAlert(String type, String severity,
                                   String location, String description) {

        try {
            Connection conn = DBConnection.getConnection();

            String sql = "INSERT INTO alerts (type, severity, location, description, event_time, status) "
                       + "VALUES (?, ?, ?, ?, NOW(), 'PENDING')";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, type);
            ps.setString(2, severity);
            ps.setString(3, location);
            ps.setString(4, description);

            ps.executeUpdate();

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
   
    
}