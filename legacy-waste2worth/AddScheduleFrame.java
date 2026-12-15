import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddScheduleFrame extends JFrame {

    private JTextField txtMaterial, txtDate, txtLocation;
    private JButton btnAdd, btnBack;
    private String username;
    private String phone;
    private String role;


    public AddScheduleFrame(String username, String role) {
        this.username = username;
        this.role = role;

        initUI();
    }


    public AddScheduleFrame(String username, String phone, String role) {
        this.username = username;
        this.phone = phone;
        this.role = role;

        initUI();
    }

    private void initUI() {

        setTitle("Add Collection Schedule");
        setSize(400, 300);
        setLayout(new GridLayout(6, 2, 10, 10));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel lblMat = new JLabel("Enter Material:");
        txtMaterial = new JTextField();

        JLabel lblDate = new JLabel("Enter Date (YYYY-MM-DD):");
        txtDate = new JTextField();

        JLabel lblLocation = new JLabel("Enter Pickup Location:");
        txtLocation = new JTextField();

        btnAdd = new JButton("Add Schedule");
        btnBack = new JButton("Back");

        add(lblMat); add(txtMaterial);
        add(lblDate); add(txtDate);
        add(lblLocation); add(txtLocation);
        add(btnAdd); add(btnBack);

        btnAdd.addActionListener(e -> saveSchedule());

        btnBack.addActionListener(e -> {
            dispose();

            if (role.equalsIgnoreCase("collector")) {

                new CollectorFrame(new User(username, "", "", "collector", "")).setVisible(true);
            } else {

                new HouseholdFrame(username, phone).setVisible(true);
            }
        });

        setVisible(true);
    }

    private void saveSchedule() {
        String material = txtMaterial.getText().trim();
        String date = txtDate.getText().trim();
        String location = txtLocation.getText().trim();

        if (material.equals("") || date.equals("") || location.equals("")) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        String query = "INSERT INTO schedules(username, schedule_date, location, task) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, date);
            stmt.setString(3, location);
            stmt.setString(4, material);

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Schedule Added Successfully!");

            txtMaterial.setText("");
            txtDate.setText("");
            txtLocation.setText("");

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error adding schedule: " + ex.getMessage());
        }
    }
}