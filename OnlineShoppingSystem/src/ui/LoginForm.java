package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginForm extends JFrame {

    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);

    private final JButton btnLogin = new JButton("Login");
    private final JButton btnSignup = new JButton("Create Account");

    private final UserDAO userDAO = new UserDAO();

    public LoginForm() {
        Theme.applyFrame(this, "Online Shopping System - Login");
        setSize(460, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);

        root.add(Theme.title("Devs Online Shopping System"), BorderLayout.NORTH);

        JPanel card = Theme.card();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        Theme.styleField(txtUser);
        Theme.styleField(txtPass);

        Theme.primaryButton(btnLogin);
        Theme.secondaryButton(btnSignup);

        c.gridx = 0; c.gridy = 0;
        card.add(new JLabel("Username"), c);
        c.gridx = 1;
        card.add(txtUser, c);

        c.gridx = 0; c.gridy = 1;
        card.add(new JLabel("Password"), c);
        c.gridx = 1;
        card.add(txtPass, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        card.add(btnLogin, c);

        c.gridy = 3;
        card.add(btnSignup, c);

        root.add(card, BorderLayout.CENTER);

        JLabel hint = new JLabel("Online Shopping System\n | " +
    " Devs Online Cart Portal\n | " +
    " © 2026 All Rights Reserved.", SwingConstants.CENTER);
        hint.setForeground(Theme.MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(hint, BorderLayout.SOUTH);

        add(root);

        btnLogin.addActionListener(e -> doLogin());
        btnSignup.addActionListener(e -> { new SignupForm().setVisible(true); dispose(); });

        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }

        User user = userDAO.login(u, p);
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login successful!");

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminDashboard(user.getId(), user.getUsername()).setVisible(true);
            } else {
                new ShopForm(user.getId(), user.getUsername()).setVisible(true);
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid login!");
        }
    }
}
