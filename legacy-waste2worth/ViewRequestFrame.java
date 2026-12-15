import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ViewRequestFrame extends JFrame {

    private PickupService pickupService;
    private String username;
    private String role;
    private JFrame previousFrame;  // To return back


    public ViewRequestFrame(String username) {
        this.username = username;
        this.role = "household";
        this.pickupService = new PickupService();
        initUI();
    }


    public ViewRequestFrame(String username, String role) {
        this.username = username;
        this.role = role;
        this.pickupService = new PickupService();
        initUI();
    }

    private void initUI() {

        setTitle("View Pickup Requests");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();
        JTextField txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search / Filter");

        topPanel.add(new JLabel("Enter Material: "));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);

        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        JButton backBtn = new JButton("Back");

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(backBtn, BorderLayout.SOUTH);


        btnSearch.addActionListener(e -> {
            String material = txtSearch.getText().trim();
            textArea.setText("");

            List<PickupRequest> list = pickupService.viewRequests(material);

            if (list.isEmpty()) {
                textArea.append("\nNo requests found for: " + material);
                return;
            }

            textArea.append("\n=== Requests Matching '" + material + "' ===\n\n");

            for (PickupRequest p : list) {
                textArea.append(
                        "Request ID: " + p.getId() +
                                "\nUsername: " + p.getUsername() +
                        "\nMaterial: " + p.getCategory() +
                                "\nLocation: " + p.getLocation() +
                                "\nValue: ₹" + p.getEstimatedValue() +
                                "\nPhone: " + p.getPhone() +
                                "\nStatus: " + p.getStatus() +
                                "\n--------------------------------------\n"
                );
            }
        });


        backBtn.addActionListener(e -> {
            dispose();

            if (role.equalsIgnoreCase("collector")) {
                new CollectorFrame(new User(username, "", "", "collector", "")).setVisible(true);
            } else {
                new HouseholdFrame(username, "").setVisible(true);
            }
        });
    }
}
