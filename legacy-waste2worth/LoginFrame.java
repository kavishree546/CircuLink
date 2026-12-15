import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private AuthService auth = new AuthService();

    public LoginFrame() {
        setTitle("Waste2Worth - Login");
        setSize(380, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lbl = new JLabel("Login", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        lbl.setBounds(120, 10, 140, 30);
        add(lbl);

        JLabel l1 = new JLabel("Username:");
        l1.setBounds(40, 60, 80, 25);
        add(l1);

        txtUser = new JTextField();
        txtUser.setBounds(130, 60, 200, 25);
        add(txtUser);

        JLabel l2 = new JLabel("Password:");
        l2.setBounds(40, 100, 80, 25);
        add(l2);

        txtPass = new JPasswordField();
        txtPass.setBounds(130, 100, 200, 25);
        add(txtPass);

        JButton btnLogin = new JButton("Login");
        btnLogin.setBounds(80, 150, 90, 30);
        add(btnLogin);

        JButton btnRegister = new JButton("Register");
        btnRegister.setBounds(200, 150, 90, 30);
        add(btnRegister);

        btnLogin.addActionListener(e -> doLogin());
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        setVisible(true);
    }

    private void doLogin() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password");
            return;
        }

        User user = auth.login(u, p);

        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid credentials");
            return;
        }

        JOptionPane.showMessageDialog(this, "Welcome " + user.getUsername());

        if ("household".equalsIgnoreCase(user.getRole())) {
            new HouseholdFrame(user).setVisible(true);
        } else {
            new CollectorFrame(user).setVisible(true);
        }

        dispose();
    }

}
