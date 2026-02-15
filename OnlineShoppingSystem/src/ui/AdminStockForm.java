package ui;

import dao.ProductDAO;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminStockForm extends JFrame {

    private final ProductDAO productDAO = new ProductDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Category", "Price", "Stock"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };

    private final JTable table = new JTable(model);

    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnUpdateStock = new JButton("Set Stock");
    private final JButton btnAddStock = new JButton("Add Stock");

    public AdminStockForm() {
        setTitle("Admin - Stock / Inventory");
        setSize(860, 450);
        setLocationRelativeTo(null);

        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.add(btnRefresh);
        bottom.add(btnAddStock);
        bottom.add(btnUpdateStock);
        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadStock());
        btnAddStock.addActionListener(e -> addStock());
        btnUpdateStock.addActionListener(e -> setStock());

        loadStock();
    }

    private void loadStock() {
        model.setRowCount(0);
        List<Product> products = productDAO.getAllProducts();

        for (Product p : products) {
            model.addRow(new Object[]{
                    p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock()
            });
        }
    }

    private void setStock() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        int currentStock = (int) model.getValueAt(row, 4);

        String input = JOptionPane.showInputDialog(this,
                "Enter NEW stock value:", currentStock);

        if (input == null) return;

        int newStock;
        try {
            newStock = Integer.parseInt(input.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid number.");
            return;
        }

        if (newStock < 0) {
            JOptionPane.showMessageDialog(this, "Stock cannot be negative.");
            return;
        }

        boolean ok = productDAO.setStock(productId, newStock);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Stock updated!");
            loadStock();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update stock.");
        }
    }

    private void addStock() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);

        String input = JOptionPane.showInputDialog(this,
                "Enter amount to ADD to stock:");

        if (input == null) return;

        int addQty;
        try {
            addQty = Integer.parseInt(input.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid number.");
            return;
        }

        if (addQty <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a positive value.");
            return;
        }

        boolean ok = productDAO.addStock(productId, addQty);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Stock increased!");
            loadStock();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add stock.");
        }
    }
}
