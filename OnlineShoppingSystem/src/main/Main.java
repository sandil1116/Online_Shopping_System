package main;

import ui.LoginForm;
import ui.Theme;

public class Main {
    public static void main(String[] args) {
        Theme.applyNimbusLook();
        javax.swing.SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
