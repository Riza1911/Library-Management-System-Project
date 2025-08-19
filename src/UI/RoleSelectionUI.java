package UI;

// RoleSelectionUI.java
import javax.swing.*;

import java.awt.*;

public class RoleSelectionUI extends JFrame {
    public RoleSelectionUI() {
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 14));

        setTitle("Library Management System - Choose Role");
        setSize(420, 160);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Login as", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(12, 0, 6, 0));

        JButton userBtn = createStyledButton("User");
        JButton librarianBtn = createStyledButton("Librarian");
        JButton exitBtn = createStyledButton("Exit");

        userBtn.addActionListener(_ -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame("Student"));
        });
        librarianBtn.addActionListener(_ -> {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame("Librarian"));
        });
        exitBtn.addActionListener(_ -> System.exit(0));

        JPanel center = new JPanel(new GridLayout(1, 3, 16, 0));
        center.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        center.add(userBtn);
        center.add(librarianBtn);
        center.add(exitBtn);

        add(title, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        setVisible(true);
    }

    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(100, 149, 237));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoleSelectionUI());
    }
}
