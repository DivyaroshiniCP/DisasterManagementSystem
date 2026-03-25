import java.sql.Connection;
import java.sql.PreparedStatement;

import java.sql.*;
import java.util.*;

public class RescueTaskDAO {

    // ✅ ASSIGN TASK (with default status)
	public static void assignTask(String zone, String responder, String task, double lat, double lng) {

	    try(Connection conn = DBConnection.getConnection()) {

	        String sql = "INSERT INTO rescue_tasks(zone,responder,task_description,status,latitude,longitude) VALUES(?,?,?,?,?,?)";

	        PreparedStatement ps = conn.prepareStatement(sql);

	        ps.setString(1, zone);
	        ps.setString(2, responder);
	        ps.setString(3, task);
	        ps.setString(4, "ASSIGNED");
	        ps.setDouble(5, lat);
	        ps.setDouble(6, lng);

	        ps.executeUpdate();

	        System.out.println("Task with location added");

	    } catch(Exception e) {
	        e.printStackTrace();
	    }
	}
    // ✅ UPDATE STATUS (with timestamp)
    public static void updateStatus(int id, String status){

        try(Connection conn = DBConnection.getConnection()){

            String sql = "UPDATE rescue_tasks SET status=?, updated_at=NOW() WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, status);
            ps.setInt(2, id);

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // ✅ GET TASKS (no change)
    public static List<String[]> getTasks(){

        List<String[]> list = new ArrayList<>();

        try(Connection conn = DBConnection.getConnection()){

            String sql = "SELECT id, zone, responder, task_description, status FROM rescue_tasks";

            PreparedStatement ps = conn.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){

                list.add(new String[]{
                    rs.getString("id"),
                    rs.getString("zone"),
                    rs.getString("responder"),
                    rs.getString("task_description"),
                    rs.getString("status")
                });

            }

        }catch(Exception e){
            e.printStackTrace();
        }

        return list;
    }

    // ✅ NEW: SUBMIT INCIDENT REPORT
    public static void submitReport(int id, String report){

        try(Connection conn = DBConnection.getConnection()){

            String sql = "UPDATE rescue_tasks SET report=?, updated_at=NOW() WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, report);
            ps.setInt(2, id);

            ps.executeUpdate();

            System.out.println("Report submitted");

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // ✅ OPTIONAL: UPDATE GEO-LOCATION
    public static void updateLocation(int id, double lat, double lng){

        try(Connection conn = DBConnection.getConnection()){

            String sql = "UPDATE rescue_tasks SET latitude=?, longitude=? WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setDouble(1, lat);
            ps.setDouble(2, lng);
            ps.setInt(3, id);

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }

    // ✅ OPTIONAL: SAVE IMAGE PATH
    public static void updateImage(int id, String imagePath){

        try(Connection conn = DBConnection.getConnection()){

            String sql = "UPDATE rescue_tasks SET image_path=?, updated_at=NOW() WHERE id=?";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, imagePath);
            ps.setInt(2, id);

            ps.executeUpdate();

        }catch(Exception e){
            e.printStackTrace();
        }
    }
}