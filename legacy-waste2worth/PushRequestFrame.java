import javax.swing.*;
import java.awt.*;

public class PushRequestFrame extends JFrame {

    private PickupService pickupService;
    private User currentUser;
    private String username;
    private String phone;
    private JFrame parentFrame;

    public PushRequestFrame(String username, String phone, JFrame parentFrame) {
        this.username = username;
        this.phone = phone;
        this.parentFrame = parentFrame;
        this.pickupService = new PickupService();
        initUI();
    }

    public PushRequestFrame(User user, JFrame parentFrame) {
        this.currentUser = user;
        this.username = user.getUsername();
        this.phone = user.getPhone();
        this.parentFrame = parentFrame;
        this.pickupService = new PickupService();
        initUI();
    }

    private void initUI() {
        setTitle("Push Pickup Request");
        setSize(450, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(6, 2, 10, 10));

        JLabel lblMaterial = new JLabel("Material Category:");
        JTextField txtMaterial = new JTextField();
        JLabel lblLocation = new JLabel("Location:");
        JTextField txtLocation = new JTextField();
        JLabel lblValue = new JLabel("Estimated Value is (₹):");
        JTextField txtValue = new JTextField();

        JButton submitBtn = new JButton("Submit Request");
        JButton cancelBtn = new JButton("Cancel");

        add(lblMaterial);
        add(txtMaterial);
        add(lblLocation);
        add(txtLocation);
        add(lblValue);
        add(txtValue);
        add(submitBtn);
        add(cancelBtn);

        submitBtn.addActionListener(e -> {
            try {
                double value = Double.parseDouble(txtValue.getText());
                pickupService.add(new PickupRequest(username, txtMaterial.getText(), txtLocation.getText(), value, phone));
                JOptionPane.showMessageDialog(this, "Pickup Request Submitted Successfully!");

                parentFrame.setVisible(true);
                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid value");
            }
        });

        cancelBtn.addActionListener(e -> {
            parentFrame.setVisible(true);
            dispose();
        });
    }
}
