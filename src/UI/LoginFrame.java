package UI;

// LoginFrame.java
import javax.swing.*;

import java.awt.*;
import model.User;
import model.Librarian;
import model.Student;

public class LoginFrame extends JFrame {
    private JTextField tfUserId;
    private JPasswordField pfPassword;
    private String role;

    public LoginFrame(String role) {
        this.role = role;
        setTitle(role + " - Login");
        setSize(460, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel(role + " Login", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(14, 60, 14, 60));
        form.add(new JLabel("User ID:"));
        tfUserId = new JTextField();
        form.add(tfUserId);
        form.add(new JLabel("Password:"));
        pfPassword = new JPasswordField();
        form.add(pfPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnSignUp = new JButton("Sign Up");
        btnLogin.addActionListener(_ -> doLogin());
        btnSignUp.addActionListener(_ -> {
            if ("Librarian".equalsIgnoreCase(role)) {
                JOptionPane.showMessageDialog(this, "Contact admin to create a Librarian account.", "Info",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new SignUpDialog(this, role).setVisible(true);
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 6));
        bottom.add(btnLogin);
        bottom.add(btnSignUp);

        main.add(form, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);
        add(main);
        setVisible(true);
    }

    private void doLogin() {
        String userId = tfUserId.getText().trim();
        String password = new String(pfPassword.getPassword()).trim();
        try {
            CredentialValidator.validate(userId, password);
            User user = Library.getInstance().authenticate(userId, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials or wrong role.", "Login Failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("Librarian".equalsIgnoreCase(role) && !(user instanceof Librarian)) {
                JOptionPane.showMessageDialog(this, "This account is not a Librarian.", "Role mismatch",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("Student".equalsIgnoreCase(role) && !(user instanceof Student)) {
                JOptionPane.showMessageDialog(this, "This account is not a Student.", "Role mismatch",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "Welcome, " + user.getName() + "!");
            dispose();
            // Open the correct dashboard based on user type
            if (user instanceof model.Librarian) {
                SwingUtilities.invokeLater(() -> new LibrarianDashboard((model.Librarian) user));
            } else if (user instanceof model.Student) {
                SwingUtilities.invokeLater(() -> new StudentDashboard((model.Student) user));
            }
        } catch (InvalidCharacterException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
