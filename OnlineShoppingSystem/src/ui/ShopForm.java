package ui;

import dao.CartDAO;
import dao.ProductDAO;
import model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ShopForm extends JFrame {

    private final int userId;
    private final String username;

    private final ProductDAO productDAO = new ProductDAO();
    private final CartDAO cartDAO = new CartDAO();

    private final JLabel lblTotal = new JLabel("Cart Total: 0.00");

    private final JSpinner spQty =
            new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

    private JTable tblGrocery;
    private JTable tblElectronic;
    private JTable tblClothes;

    public ShopForm(int userId, String username) {
        this.userId = userId;
        this.username = username;

        setTitle("Online Shopping System - Welcome " + username);
        setSize(1000, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== TOP BAR =====
        JPanel top = new JPanel(new BorderLayout());
        JLabel lblWelcome = new JLabel("Welcome, " + username);
        lblWelcome.setFont(new Font("Arial", Font.BOLD, 16));
        JButton btnLogout = new JButton("Logout");

        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        top.add(lblWelcome, BorderLayout.WEST);
        top.add(btnLogout, BorderLayout.EAST);

        // ===== TABS =====
        JTabbedPane tabs = new JTabbedPane();

        tblGrocery = createProductTable();
        tblElectronic = createProductTable();
        tblClothes = createProductTable();

        tabs.addTab("🥦 Grocery", new JScrollPane(tblGrocery));
        tabs.addTab("🔌 Electronic", new JScrollPane(tblElectronic));
        tabs.addTab("👕 Clothes", new JScrollPane(tblClothes));

        // ===== RIGHT CART PANEL =====
        JPanel cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartPanel.setBorder(BorderFactory.createTitledBorder("Cart"));

        JButton btnAdd = new JButton("Add to Cart");
        JButton btnViewCart = new JButton("View Cart");

        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));

        cartPanel.add(new JLabel("Quantity:"));
        cartPanel.add(spQty);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(btnAdd);
        cartPanel.add(Box.createVerticalStrut(10));
        cartPanel.add(btnViewCart);
        cartPanel.add(Box.createVerticalStrut(20));
        cartPanel.add(lblTotal);

        // ===== CENTER LAYOUT =====
        JSplitPane split =
                new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tabs, cartPanel);
        split.setDividerLocation(720);

        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        // ===== EVENTS =====
        btnLogout.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        btnAdd.addActionListener(e -> addSelectedProduct(tabs.getSelectedIndex()));
        btnViewCart.addActionListener(e ->
                new CartSummaryForm(userId, username, this).setVisible(true)
        );

        // ===== LOAD DATA =====
        loadCategory(tblGrocery, "Grocery");
        loadCategory(tblElectronic, "Electronic");
        loadCategory(tblClothes, "Clothes");
        refreshTotal();
    }

    // ================= HELPER METHODS =================

    private JTable createProductTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Name", "Price", "Stock"}, 0
        ) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(22);
        return table;
    }

    private void loadCategory(JTable table, String category) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<Product> products = productDAO.getProductsByCategory(category);
        for (Product p : products) {
            model.addRow(new Object[]{
                    p.getId(), p.getName(), p.getPrice(), p.getStock()
            });
        }
    }

    private void addSelectedProduct(int tabIndex) {

        JTable table = switch (tabIndex) {
            case 0 -> tblGrocery;
            case 1 -> tblElectronic;
            default -> tblClothes;
        };

        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product.");
            return;
        }

        int productId = (int) table.getValueAt(row, 0);
        int stock = (int) table.getValueAt(row, 3);
        int qty = (int) spQty.getValue();

        if (qty > stock) {
            JOptionPane.showMessageDialog(this, "Not enough stock available.");
            return;
        }

        boolean stockOk = productDAO.reduceStock(productId, qty);
        if (!stockOk) {
            JOptionPane.showMessageDialog(this, "Stock update failed.");
            return;
        }

        boolean cartOk = cartDAO.addToCart(userId, productId, qty);
        if (!cartOk) {
            productDAO.increaseStock(productId, qty);
            JOptionPane.showMessageDialog(this, "Failed to add to cart.");
            return;
        }

        JOptionPane.showMessageDialog(this, "Added to cart!");
        reloadAll();
    }

    public void reloadAll() {
        loadCategory(tblGrocery, "Grocery");
        loadCategory(tblElectronic, "Electronic");
        loadCategory(tblClothes, "Clothes");
        refreshTotal();
    }

    private void refreshTotal() {
        double total = cartDAO.getCartTotal(userId);
        lblTotal.setText("Cart Total: " + String.format("%.2f", total));
    }
}
