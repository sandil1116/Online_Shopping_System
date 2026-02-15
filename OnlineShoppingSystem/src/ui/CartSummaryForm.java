package ui;

import dao.CartDAO;
import dao.ProductDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CartSummaryForm extends JFrame {

    private final int userId;
    private final String username;
    private final ShopForm shopParent;

    private final CartDAO cartDAO = new CartDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Product ID", "Name", "Category", "Price", "Qty", "Line Total"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };

    private final JTable table = new JTable(model);
    private final JLabel lblTotal = new JLabel("Total: 0.00");

    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnUpdateQty = new JButton("Update Qty");
    private final JButton btnRemove = new JButton("Remove Item");
    private final JButton btnCheckout = new JButton("Checkout");

    public CartSummaryForm(int userId, String username, ShopForm shopParent) {
        this.userId = userId;
        this.username = username;
        this.shopParent = shopParent;

        setTitle("Cart - " + username);
        setSize(820, 460);
        setLocationRelativeTo(null);

        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottom.add(btnRefresh);
        bottom.add(btnUpdateQty);
        bottom.add(btnRemove);
        bottom.add(lblTotal);
        bottom.add(btnCheckout);

        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadCart());
        btnUpdateQty.addActionListener(e -> updateSelectedQty());
        btnRemove.addActionListener(e -> removeSelectedItem());
        btnCheckout.addActionListener(e -> checkout());

        loadCart();
    }

    private void loadCart() {
        model.setRowCount(0);

        List<CartDAO.CartRow> rows = cartDAO.getCartItems(userId);
        for (CartDAO.CartRow r : rows) {
            model.addRow(new Object[]{
                    r.productId, r.name, r.category, r.price, r.qty, r.lineTotal
            });
        }

        double total = cartDAO.getCartTotal(userId);
        lblTotal.setText("Total: " + String.format("%.2f", total));

        if (shopParent != null) shopParent.reloadAll();
    }

    private void updateSelectedQty() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        int currentQty = (int) model.getValueAt(row, 4);

        String input = JOptionPane.showInputDialog(this, "Enter new quantity:", currentQty);
        if (input == null) return;

        int newQty;
        try {
            newQty = Integer.parseInt(input.trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid number.");
            return;
        }

        if (newQty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be at least 1 (or use Remove).");
            return;
        }

        int diff = newQty - currentQty;

        // If increasing qty, we need to reduce stock
        if (diff > 0) {
            boolean okStock = productDAO.reduceStock(productId, diff);
            if (!okStock) {
                JOptionPane.showMessageDialog(this, "Not enough stock to increase quantity.");
                return;
            }
        }

        // If decreasing qty, we return stock back
        if (diff < 0) {
            productDAO.increaseStock(productId, -diff);
        }

        boolean ok = cartDAO.updateQty(userId, productId, newQty);
        if (!ok) {
            // rollback stock change if DB update failed
            if (diff > 0) productDAO.increaseStock(productId, diff);
            if (diff < 0) productDAO.reduceStock(productId, -diff);
            JOptionPane.showMessageDialog(this, "Failed to update quantity.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Quantity updated!");
        loadCart();
    }

    private void removeSelectedItem() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return;
        }

        int productId = (int) model.getValueAt(row, 0);
        int qty = (int) model.getValueAt(row, 4);

        int confirm = JOptionPane.showConfirmDialog(
                this, "Remove selected item from cart?", "Confirm", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = cartDAO.removeItem(userId, productId);
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Failed to remove item.");
            return;
        }

        // Return stock back to products table
        productDAO.increaseStock(productId, qty);

        JOptionPane.showMessageDialog(this, "Item removed!");
        loadCart();
    }

    private void checkout() {
        if (cartDAO.getCartTotal(userId) <= 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }
        new PaymentForm(userId, username, shopParent, this).setVisible(true);
    }
}
