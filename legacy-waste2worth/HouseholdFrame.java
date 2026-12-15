import javax.swing.*;
import java.awt.*;

public class HouseholdFrame extends JFrame {

    private String username;
    private String phone;
    private String role = "household";

    public HouseholdFrame(String username, String phone) {
        this.username = username;
        this.phone = phone;
        initUI();
        setVisible(true);
    }

    public HouseholdFrame(User user) {
        this.username = user.getUsername();
        this.phone = user.getPhone();
        initUI();
        setVisible(true);
    }

    private void initUI() {

        setTitle("Household Dashboard - " + username);
        setSize(330, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15)); // margin

        JButton pushRequestBtn = new JButton("Push Request");
        JButton viewRequestsBtn = new JButton("View Requests");
        JButton addScheduleBtn = new JButton("Add Collection Schedule");
        JButton viewScheduleBtn = new JButton("View My Schedule");
        JButton logoutBtn = new JButton("Logout");

        Dimension smallBtn = new Dimension(180, 28);

        pushRequestBtn.setMaximumSize(smallBtn);
        viewRequestsBtn.setMaximumSize(smallBtn);
        addScheduleBtn.setMaximumSize(smallBtn);
        viewScheduleBtn.setMaximumSize(smallBtn);
        logoutBtn.setMaximumSize(smallBtn);

        panel.add(pushRequestBtn);
        panel.add(Box.createVerticalStrut(6));  // spacing
        panel.add(viewRequestsBtn);
        panel.add(Box.createVerticalStrut(6));
        panel.add(addScheduleBtn);
        panel.add(Box.createVerticalStrut(6));
        panel.add(viewScheduleBtn);
        panel.add(Box.createVerticalStrut(6));
        panel.add(logoutBtn);

        add(panel);

        pushRequestBtn.addActionListener(e -> {
            new PushRequestFrame(username, phone, this).setVisible(true);
            setVisible(false);
        });

        viewRequestsBtn.addActionListener(e -> {
            new ViewRequestFrame(username).setVisible(true);
            dispose();
        });

        addScheduleBtn.addActionListener(e -> {
            new AddScheduleFrame(username, phone).setVisible(true);
            dispose();
        });

        viewScheduleBtn.addActionListener(e -> {
            new ViewScheduleFrame(username, "household").setVisible(true);
            dispose();
        });

        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
    }
}
