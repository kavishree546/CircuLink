import javax.swing.*;

public class MainSwing {
    public static void main(String[] args) {
        // Start with Login Screen
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}
