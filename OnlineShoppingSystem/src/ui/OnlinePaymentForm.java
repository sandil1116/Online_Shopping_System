package ui;

import dao.OrderDAO;

import javax.swing.*;
import java.awt.*;

public class OnlinePaymentForm extends JFrame {

    private final int userId;
    private final String username;
    private final ShopForm shopParent;
    private final CartSummaryForm cartParent;
    private final PaymentForm paymentParent;

    private final JTextField txtCard = new JTextField(16);
    private final JTextField txtName = new JTextField(16);
    private final JTextField txtCVV = new JTextField(4);
    private final JButton btnPay = new JButton("Pay Now");

    private final OrderDAO orderDAO = new OrderDAO();

    public OnlinePaymentForm(int userId,
                             String username,
                             ShopForm shopParent,
                             CartSummaryForm cartParent,
                             PaymentForm paymentParent) {

        this.userId = userId;
        this.username = username;
        this.shopParent = shopParent;
        this.cartParent = cartParent;
        this.paymentParent = paymentParent;

        setTitle("Online Payment");
        setSize(420, 260);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Card Number:"), c);
        c.gridx = 1;
        p.add(txtCard, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Name on Card:"), c);
        c.gridx = 1;
        p.add(txtName, c);

        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("CVV:"), c);
        c.gridx = 1;
        p.add(txtCVV, c);

        c.gridx = 1; c.gridy = 3;
        p.add(btnPay, c);

        add(p);

        btnPay.addActionListener(e -> payOnline());
    }

    private void payOnline() {
        if (txtCard.getText().trim().length() < 12 ||
            txtName.getText().trim().isEmpty() ||
            txtCVV.getText().trim().length() < 3) {

            JOptionPane.showMessageDialog(this, "Enter valid payment details.");
            return;
        }

        try {
            int orderId = orderDAO.checkout(userId, "Online");
            if (orderId == -1) {
                JOptionPane.showMessageDialog(this, "Cart is empty!");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Online payment successful!\nOrder ID: " + orderId);

            if (shopParent != null) shopParent.reloadAll();

            if (cartParent != null) cartParent.dispose();
            if (paymentParent != null) paymentParent.dispose();

            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Payment failed.");
        }
    }
}
