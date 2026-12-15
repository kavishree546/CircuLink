import java.sql.*;
import java.util.Scanner;

public class ScheduleManager {

    Scanner sc = new Scanner(System.in);


    public void addSchedule(String username, String material) {
        System.out.println("\n--- Add New Collection Schedule ---");

        System.out.print("Enter collection date (YYYY-MM-DD): ");
        String date = sc.nextLine();

        System.out.print("Enter collection location: ");
        String location = sc.nextLine();

        String query = "INSERT INTO schedules (username, schedule_date, location, task) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, date);
            stmt.setString(3, location);
            stmt.setString(4, material);
            stmt.executeUpdate();
            System.out.println("Schedule added successfully for material: " + material);

        } catch (SQLException e) {
            System.out.println("Failed to add schedule: " + e.getMessage());
        }
    }



    public void showSchedules(String username) {

        String query = "SELECT id, username, schedule_date, location, task FROM schedules WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n--- Collection Schedules for " + username + " ---");
            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println(
                        " Schedule ID: " + rs.getInt("id") +
                                " |  User: " + rs.getString("username") +
                                " |  Material: " + rs.getString("task") +
                                " |  Location: " + rs.getString("location") +
                                " |  Date: " + rs.getString("schedule_date")
                );
            }

            if (!found)
                System.out.println("⚠ No schedules found for this user.");

        } catch (SQLException e) {
            System.out.println(" Failed to load schedules: " + e.getMessage());
        }
    }
}