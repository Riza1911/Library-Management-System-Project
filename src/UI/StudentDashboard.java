package UI;

// StudentDashboard.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import model.Student;
import model.Book;

public class StudentDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextArea profileArea;

    public StudentDashboard(Student student) {
        setTitle("Student Dashboard - " + student.getName());
        setSize(1000, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Welcome, " + student.getName(), SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel left = new JPanel(new GridLayout(0, 1, 8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton btnList = createButton("List All Books"), btnSearch = createButton("Search Books"),
                btnBorrow = createButton("Borrow Book"), btnReturn = createButton("Return Book"),
                btnProfile = createButton("View Profile"), btnLogout = createButton("Logout");
        left.add(btnList);
        left.add(btnSearch);
        left.add(btnBorrow);
        left.add(btnReturn);
        left.add(btnProfile);
        left.add(btnLogout);

        String[] cols = { "Book ID", "Title", "Author", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);

        profileArea = new JTextArea();
        profileArea.setEditable(false);
        profileArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane profileScroll = new JScrollPane(profileArea);
        profileScroll.setPreferredSize(new Dimension(280, 0));

        add(title, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(tableScroll, BorderLayout.CENTER);
        add(profileScroll, BorderLayout.EAST);

        btnList.addActionListener(_ -> loadBooks(Library.getInstance().getBooks()));
        btnSearch.addActionListener(_ -> {
            String q = JOptionPane.showInputDialog(this, "Enter title, author or ID to search:");
            if (q != null)
                loadBooks(Library.getInstance().searchBooks(q));
        });
        btnBorrow.addActionListener(_ -> {
            String id = JOptionPane.showInputDialog(this, "Enter Book ID to borrow:");
            if (id != null) {
                boolean ok = Library.getInstance().issueBook(id.trim(), student.getUserId());
                JOptionPane.showMessageDialog(this, ok ? "Book issued." : "Issue failed (unavailable or wrong ID).");
                loadBooks(Library.getInstance().getBooks());
            }
        });
        btnReturn.addActionListener(_ -> {
            String id = JOptionPane.showInputDialog(this, "Enter Book ID to return:");
            if (id != null) {
                boolean ok = Library.getInstance().returnBook(id.trim(), student.getUserId());
                JOptionPane.showMessageDialog(this,
                        ok ? "Book returned." : "Return failed (check ID / borrowed by you).");
                loadBooks(Library.getInstance().getBooks());
            }
        });
        btnProfile.addActionListener(_ -> {
            StringBuilder sb = new StringBuilder();
            sb.append(student.viewProfile()).append("\n\nBorrowed books:\n");
            for (Book b : student.getBorrowedBooks())
                sb.append("- ").append(b.getInfo()).append("\n");
            profileArea.setText(sb.toString());
        });
        btnLogout.addActionListener(_ -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionUI());
        });

        loadBooks(Library.getInstance().getBooks());
        setVisible(true);
    }

    private void loadBooks(java.util.List<Book> list) {
        tableModel.setRowCount(0);
        for (Book b : list) {
            tableModel.addRow(new Object[] { b.getBookId(), b.getTitle(), b.getAuthor(),
                    b.isAvailable() ? "Available" : "Issued" });
        }
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(60, 179, 113));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }
}
