package ui;

import dao.OrderDAO;

import javax.swing.*;
import java.awt.*;

public class PaymentForm extends JFrame {

    private final int userId;
    private final String username;
    private final ShopForm shopParent;
    private final CartSummaryForm cartParent;

    private final JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"Cash", "Card", "Online"});
    private final JButton btnPay = new JButton("Confirm Payment");

    private final OrderDAO orderDAO = new OrderDAO();

    public PaymentForm(int userId, String username, ShopForm shopParent, CartSummaryForm cartParent) {
        this.userId = userId;
        this.username = username;
        this.shopParent = shopParent;
        this.cartParent = cartParent;

        setTitle("Payment");
        setSize(420, 200);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridLayout(3, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.add(new JLabel("Select Payment Method:"));
        p.add(cmbMethod);
        p.add(btnPay);

        add(p);

        btnPay.addActionListener(e -> pay());
    }

    private void pay() {
        String method = (String) cmbMethod.getSelectedItem();

        if ("Online".equalsIgnoreCase(method)) {
            // Open online payment screen (dummy)
            new OnlinePaymentForm(userId, username, shopParent, cartParent, this).setVisible(true);
            return;
        }

        try {
            int orderId = orderDAO.checkout(userId, method);
            if (orderId == -1) {
                JOptionPane.showMessageDialog(this, "Cart is empty!");
                return;
            }
            JOptionPane.showMessageDialog(this, "Order placed successfully! Order ID: " + orderId);

            if (shopParent != null) shopParent.reloadAll();
            if (cartParent != null) cartParent.dispose();
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Payment failed: " + ex.getMessage());
        }
    }
}
