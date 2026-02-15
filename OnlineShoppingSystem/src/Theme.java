package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class Theme {

    // Palette
    public static final Color BG = new Color(245, 247, 250);         // #F5F7FA
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(33, 37, 41);          // #212529
    public static final Color MUTED = new Color(108, 117, 125);       // #6C757D
    public static final Color PRIMARY = new Color(44, 123, 229);      // #2C7BE5
    public static final Color SUCCESS = new Color(25, 135, 84);       // #198754
    public static final Color BORDER = new Color(220, 224, 230);

    public static final Font H1 = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font H2 = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BTN = new Font("Segoe UI", Font.BOLD, 13);

    public static void applyNimbusLook() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    public static void applyFrame(JFrame f, String title) {
        f.setTitle(title);
        f.getContentPane().setBackground(BG);
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(H1);
        l.setForeground(TEXT);
        return l;
    }

    public static JPanel card() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        Border pad = BorderFactory.createEmptyBorder(18, 18, 18, 18);
        Border line = BorderFactory.createLineBorder(BORDER);
        card.setBorder(BorderFactory.createCompoundBorder(line, pad));
        return card;
    }

    public static void primaryButton(JButton b) {
        b.setFont(BTN);
        b.setBackground(PRIMARY);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    public static void secondaryButton(JButton b) {
        b.setFont(BTN);
        b.setBackground(MUTED);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    public static void successButton(JButton b) {
        b.setFont(BTN);
        b.setBackground(SUCCESS);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    public static void styleField(JTextField t) {
        t.setFont(BODY);
        t.setPreferredSize(new Dimension(180, 30));
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(28);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setBackground(new Color(240, 242, 245));
        h.setForeground(TEXT);
    }
}
