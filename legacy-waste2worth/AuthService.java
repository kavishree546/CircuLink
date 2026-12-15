import java.sql.*;

public class AuthService {


    public boolean register(User user) {
        String query = "INSERT INTO users (username, email, password, role, phone) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getRole());
            stmt.setString(5, user.getPhone());

            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("User registered successfully!");
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }

        return false;
    }


     public boolean userExists(String username) {
        String query = "SELECT username FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            return rs.next(); // true if found

        } catch (SQLException e) {
            System.out.println("Failed to check username: " + e.getMessage());
        }

        return false;
    }



    public User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Login successful! Welcome, " + username);

                return new User(
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("phone")
                );
            } else {
                System.out.println("Invalid credentials. Try again.");
            }

        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
        }

        return null;
    }
}
