import java.sql.*;
import java.util.*;

public class AnalyticsDAO {

    // 📊 Tasks per Month
    public static Map<String, Integer> getTasksPerMonth() {

        Map<String, Integer> data = new LinkedHashMap<>();

        try(Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT DATE_FORMAT(created_at,'%Y-%m') AS month, COUNT(*) AS total FROM rescue_tasks GROUP BY month";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                data.put(rs.getString("month"), rs.getInt("total"));
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return data;
    }

    // 📊 Tasks by Zone (High-risk areas)
    public static Map<String, Integer> getTasksByZone() {

        Map<String, Integer> data = new HashMap<>();

        try(Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT zone, COUNT(*) AS total FROM rescue_tasks GROUP BY zone";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                data.put(rs.getString("zone"), rs.getInt("total"));
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return data;
    }

    // 📊 Responder Performance
    public static Map<String, Integer> getCompletedTasksByResponder() {

        Map<String, Integer> data = new HashMap<>();

        try(Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT responder, COUNT(*) AS total FROM rescue_tasks WHERE status='COMPLETED' GROUP BY responder";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                data.put(rs.getString("responder"), rs.getInt("total"));
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return data;
    }
    
 // 🔥 High-risk areas count (zones with more than 2 tasks)
    public static int getHighRiskAreaCount() {

        int count = 0;

        try(Connection conn = DBConnection.getConnection()) {

            String sql = "SELECT COUNT(*) FROM (SELECT zone FROM rescue_tasks GROUP BY zone HAVING COUNT(*) > 2) AS risky";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                count = rs.getInt(1);
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return count;
    }


    // 🔥 Notification Engagement %
    public static double getEngagementRate() {

        double rate = 0;

        try(Connection conn = DBConnection.getConnection()) {

            String totalSql = "SELECT COUNT(*) FROM alerts";
            String ackSql = "SELECT COUNT(*) FROM alerts WHERE status='ACKNOWLEDGED'";

            Statement st = conn.createStatement();

            ResultSet totalRs = st.executeQuery(totalSql);
            totalRs.next();
            int total = totalRs.getInt(1);

            ResultSet ackRs = st.executeQuery(ackSql);
            ackRs.next();
            int acknowledged = ackRs.getInt(1);

            if(total > 0){
                rate = (acknowledged * 100.0) / total;
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return rate;
    }
}