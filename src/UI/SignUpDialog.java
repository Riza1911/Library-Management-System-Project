package UI;

// SignUpDialog.java
import javax.swing.*;

import java.awt.*;
import model.Student;

public class SignUpDialog extends JDialog {
    private JTextField tfId, tfName;
    private JPasswordField pfPassword;
    private String role;

    public SignUpDialog(JFrame parent, String role) {
        super(parent, role + " Sign Up", true);
        this.role = role;
        setSize(420, 300);
        setLocationRelativeTo(parent);

        JPanel main = new JPanel(new BorderLayout());
        main.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Create " + role + " Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        main.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        form.add(new JLabel("User ID:"));
        tfId = new JTextField();
        form.add(tfId);
        form.add(new JLabel("Name:"));
        tfName = new JTextField();
        form.add(tfName);
        form.add(new JLabel("Password:"));
        pfPassword = new JPasswordField();
        form.add(pfPassword);

        JButton btnCreate = new JButton("Create");
        btnCreate.addActionListener(_ -> doCreate());
        JPanel bottom = new JPanel();
        bottom.add(btnCreate);

        main.add(form, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);
        add(main);
    }

    private void doCreate() {
        String id = tfId.getText().trim(), name = tfName.getText().trim(),
                pw = new String(pfPassword.getPassword()).trim();
        try {
            CredentialValidator.validate(id, pw);
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter name.", "Input required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!"Student".equalsIgnoreCase(role)) {
                JOptionPane.showMessageDialog(this, "Only Student sign-up is available here.", "Not allowed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Student s = new Student(id, name, pw);
            boolean ok = Library.getInstance().registerUser(s);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Student registered! You can login now.");
                dispose();
            } else
                JOptionPane.showMessageDialog(this, "UserID already exists. Choose another.", "Duplicate ID",
                        JOptionPane.ERROR_MESSAGE);
        } catch (InvalidCharacterException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }
}
