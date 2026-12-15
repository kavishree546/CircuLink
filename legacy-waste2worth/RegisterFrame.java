import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private AuthService authService = new AuthService();

    public RegisterFrame() {
        setTitle("Waste2Worth - Register");
        setSize(400, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(8, 2, 10, 10));

        JLabel lblUser = new JLabel("Username:");
        JTextField txtUser = new JTextField();

        JLabel lblEmail = new JLabel("Email:");
        JTextField txtEmail = new JTextField();

        JLabel lblPhone = new JLabel("Phone Number:");
        JTextField txtPhone = new JTextField();

        JLabel lblPass = new JLabel("Password:");
        JPasswordField txtPass = new JPasswordField();

        JLabel lblRole = new JLabel("Select Role:");
        String[] roles = {"household", "collector"};
        JComboBox<String> cbRole = new JComboBox<>(roles);

        JButton btnRegister = new JButton("Register");
        JButton btnBack = new JButton("Back to Login");

        add(lblUser); add(txtUser);
        add(lblEmail); add(txtEmail);
        add(lblPhone); add(txtPhone);
        add(lblPass); add(txtPass);
        add(lblRole); add(cbRole);
        add(btnRegister); add(btnBack);

        btnRegister.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();
            String password = new String(txtPass.getPassword());
            String role = cbRole.getSelectedItem().toString();

            if (username.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }


            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "Phone number must be exactly 10 digits!");
                return;
            }

            if (!isValidPassword(password)) {
                JOptionPane.showMessageDialog(this, "Password must be 6+ chars, include letters + numbers!");
                return;
            }

            if (authService.userExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already taken!");
                return;
            }

            authService.register(new User(username, email, password, role, phone));
            JOptionPane.showMessageDialog(this, "Registered Successfully!");

            new LoginFrame().setVisible(true);
            dispose();
        });

        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        setVisible(true);
    }



    private boolean isValidPassword(String password) {
        if (password.length() < 6) return false;
        boolean letter = false, digit = false;

        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return letter && digit;
    }
}
