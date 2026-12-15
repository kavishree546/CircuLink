import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewScheduleFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    private String username;
    private String phone;
    private String role;


    public ViewScheduleFrame(String username, String role) {
        this.username = username;

        this.role = role;

        setTitle("View Collection Schedule");
        setSize(600, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        table = new JTable(model);

        model.addColumn("Schedule ID");
        model.addColumn("Date");
        model.addColumn("Location");
        model.addColumn("Material");

        loadScheduleFromDB();

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton backBtn = new JButton("Back");
        bottomPanel.add(backBtn);
        add(bottomPanel, BorderLayout.SOUTH);


        backBtn.addActionListener(e -> {
            dispose();

            if (role.equalsIgnoreCase("collector")) {
                new CollectorFrame(new User(username, "", "", "collector", "")).setVisible(true);
            } else {
                new HouseholdFrame(username, "").setVisible(true);
            }
        });

        setVisible(true);
    }

    private void loadScheduleFromDB() {
        String query = "SELECT id, schedule_date, location, task FROM schedules WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            model.setRowCount(0); // clear table before updating

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("schedule_date"),
                        rs.getString("location"),
                        rs.getString("task")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading schedule: " + e.getMessage());
        }
    }
}
