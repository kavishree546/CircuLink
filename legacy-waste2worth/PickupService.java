import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class PickupService {

    private PriorityQueue<PickupRequest> requestQueue = new PriorityQueue<>();


    public void add(PickupRequest req) {
        requestQueue.add(req);

        String query = "INSERT INTO pickup_requests (username, category, location, estimated_value, phone, status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, req.getUsername());
            stmt.setString(2, req.getCategory());
            stmt.setString(3, req.getLocation());
            stmt.setDouble(4, req.getEstimatedValue());
            stmt.setString(5, req.getPhone());
            stmt.setString(6, req.getStatus());

            stmt.executeUpdate();
            System.out.println("Request pushed successfully!");

        } catch (SQLException e) {
            System.out.println("Failed to save request: " + e.getMessage());
        }
    }



    public List<PickupRequest> viewRequests(String materialFilter) {

        List<PickupRequest> list = new ArrayList<>();
        String query;

        if (materialFilter.equalsIgnoreCase("all")) {
            query = "SELECT id, username, category, location, estimated_value, phone, status FROM pickup_requests";
        } else {
            query = "SELECT id, username, category, location, estimated_value, phone, status FROM pickup_requests WHERE category LIKE ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            if (!materialFilter.equalsIgnoreCase("all")) {
                stmt.setString(1, "%" + materialFilter.trim() + "%");
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                PickupRequest req = new PickupRequest(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getDouble("estimated_value"),
                        rs.getString("phone"),
                        rs.getString("status")
                );

                list.add(req);
            }

        } catch (SQLException e) {
            System.out.println("Error loading requests: " + e.getMessage());
        }

        return list;
    }



    public boolean acceptRequest(int requestId) {
        String query = "UPDATE pickup_requests SET status='Accepted' WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, requestId);
            int rows = stmt.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Failed to update request: " + e.getMessage());
            return false;
        }
    }

}
