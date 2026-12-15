import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AcceptRequestFrame extends JFrame {

    private PickupService pickupService;
    private String username;

    public AcceptRequestFrame(String username) {
        this.username = username;
        this.pickupService = new PickupService();

        setTitle("Accept Pickup Request");
        setSize(400, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel lblId = new JLabel("Enter Request ID to Accept:", SwingConstants.CENTER);
        JTextField txtId = new JTextField();

        JButton btnAccept = new JButton("Accept Request");
        JButton btnBack = new JButton("Back to Dashboard");

        add(lblId);
        add(txtId);
        add(btnAccept);
        add(btnBack);

        btnAccept.addActionListener(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());


                String query = "SELECT status FROM pickup_requests WHERE id = ?";
                Connection conn = DBConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, id);

                ResultSet rs = stmt.executeQuery();

                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this, " Request ID not found!");
                    return;
                }

                String status = rs.getString("status");

                if ("Accepted".equalsIgnoreCase(status)) {
                    JOptionPane.showMessageDialog(this, "⚠ Request Already Accepted!");
                    return;
                }


                boolean success = pickupService.acceptRequest(id);

                if (success) {
                    JOptionPane.showMessageDialog(this, " Request Accepted Successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, " Failed to Accept Request!");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "⚠ Please enter a valid numeric ID");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnBack.addActionListener(e -> {
            dispose();
            new CollectorFrame(new User(username, "", "", "collector", "")).setVisible(true);
        });

        setVisible(true);
    }
}
