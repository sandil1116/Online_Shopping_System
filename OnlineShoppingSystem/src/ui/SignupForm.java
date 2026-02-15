package ui;

import dao.UserDAO;

import javax.swing.*;
import java.awt.*;

public class SignupForm extends JFrame {

    private final JTextField txtUser = new JTextField(15);
    private final JPasswordField txtPass = new JPasswordField(15);
    private final JPasswordField txtConfirm = new JPasswordField(15);

    private final JButton btnSignup = new JButton("Create Account");
    private final JButton btnBack = new JButton("Back to Login");

    private final UserDAO userDAO = new UserDAO();

    public SignupForm() {
        setTitle("Customer Sign Up");
        setSize(420, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        p.add(new JLabel("Username:"), c);
        c.gridx = 1;
        p.add(txtUser, c);

        c.gridx = 0; c.gridy = 1;
        p.add(new JLabel("Password:"), c);
        c.gridx = 1;
        p.add(txtPass, c);

        c.gridx = 0; c.gridy = 2;
        p.add(new JLabel("Confirm Password:"), c);
        c.gridx = 1;
        p.add(txtConfirm, c);

        c.gridx = 1; c.gridy = 3;
        p.add(btnSignup, c);

        c.gridx = 1; c.gridy = 4;
        p.add(btnBack, c);

        add(p);

        btnSignup.addActionListener(e -> signup());
        btnBack.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
    }

    private void signup() {
        String username = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (username.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.");
            return;
        }

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        boolean ok = userDAO.registerCustomer(username, pass);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Account created successfully!");
            new LoginForm().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username already exists.");
        }
    }
}
