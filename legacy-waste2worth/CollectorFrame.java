import javax.swing.*;
import java.awt.*;

public class CollectorFrame extends JFrame {

    private User currentUser;

    public CollectorFrame(User user) {
        this.currentUser = user;

        setTitle("Collector Dashboard");
        setSize(380, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("WELCOME COLLECTOR: " + user.getUsername(), SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton viewReqBtn = new JButton("View Pickup Requests");
        JButton acceptReqBtn = new JButton("Accept Request");
        JButton addScheduleBtn = new JButton("Add Collection Schedule");
        JButton viewScheduleBtn = new JButton("View Schedules");
        JButton logoutBtn = new JButton("Logout");

        Dimension smallBtn = new Dimension(180, 28);

        viewReqBtn.setMaximumSize(smallBtn);
        acceptReqBtn.setMaximumSize(smallBtn);
        addScheduleBtn.setMaximumSize(smallBtn);
        viewScheduleBtn.setMaximumSize(smallBtn);
        logoutBtn.setMaximumSize(smallBtn);

        // Adding components with spacing
        panel.add(title);
        panel.add(Box.createVerticalStrut(10));
        panel.add(viewReqBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(acceptReqBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(addScheduleBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(viewScheduleBtn);
        panel.add(Box.createVerticalStrut(8));
        panel.add(logoutBtn);

        add(panel);


        viewReqBtn.addActionListener(e -> {
            new ViewRequestFrame(currentUser.getUsername(), "collector").setVisible(true);
            dispose();
        });

        acceptReqBtn.addActionListener(e -> {
            new AcceptRequestFrame(currentUser.getUsername()).setVisible(true);
        });

        addScheduleBtn.addActionListener(e -> {
            new AddScheduleFrame(currentUser.getUsername(), "collector").setVisible(true);
            dispose();
        });

        viewScheduleBtn.addActionListener(e -> {
            new ViewScheduleFrame(currentUser.getUsername(), "collector").setVisible(true);
            dispose();
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }
}
