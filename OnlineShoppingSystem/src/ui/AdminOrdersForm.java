package ui;

import dao.OrderDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminOrdersForm extends JFrame {

    private final OrderDAO orderDAO = new OrderDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Order ID", "User", "Total", "Payment Method", "Created At"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable table = new JTable(model);
    private final JButton btnRefresh = new JButton("Refresh");

    public AdminOrdersForm() {
        setTitle("Admin - Bills / Orders");
        setSize(820, 420);
        setLocationRelativeTo(null);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnRefresh);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadOrders());
        loadOrders();
    }

    private void loadOrders() {
        model.setRowCount(0);

        // This method must exist in OrderDAO (I’m including it below)
        List<Object[]> orders = orderDAO.getAllOrders();
        for (Object[] row : orders) {
            model.addRow(row);
        }
    }
}
