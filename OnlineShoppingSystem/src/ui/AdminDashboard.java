package ui;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private final int adminId;
    private final String adminUsername;

    private final JButton btnStock = new JButton("View Stock");
    private final JButton btnOrders = new JButton("View Bills / Orders");
    private final JButton btnLogout = new JButton("Logout");

    public AdminDashboard(int adminId, String adminUsername) {
        this.adminId = adminId;
        this.adminUsername = adminUsername;

        setTitle("Admin Dashboard - " + adminUsername);
        setSize(420, 220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Admin Panel", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel center = new JPanel(new GridLayout(3, 1, 10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        center.add(btnStock);
        center.add(btnOrders);
        center.add(btnLogout);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        btnStock.addActionListener(e -> new AdminStockForm().setVisible(true));
        btnOrders.addActionListener(e -> new AdminOrdersForm().setVisible(true));
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
    }
}
