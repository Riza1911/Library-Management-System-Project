package UI;

import model.Book;
import model.Student;

// LibrarianDashboard.java
import model.Librarian;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;

public class LibrarianDashboard extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextArea infoArea;
    private JPanel left;
    private JButton btnAdd, btnRemove, btnList, btnRegisterUser, btnManageUsers, btnLogout;

    public LibrarianDashboard(Librarian librarian) {
        setTitle("Librarian Dashboard - " + librarian.getName());
        setSize(950, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Librarian: " + librarian.getName(), SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        left = new JPanel(new GridLayout(0, 1, 8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnAdd = new JButton("Add Book");
        btnRemove = new JButton("Remove Book");
        btnList = new JButton("List All Books");
        btnRegisterUser = new JButton("Register Student");
        btnManageUsers = new JButton("Manage Users");
        btnLogout = new JButton("Logout");
        left.add(btnAdd);
        left.add(btnRemove);
        left.add(btnList);
        left.add(btnRegisterUser);
        left.add(btnManageUsers);
        left.add(btnLogout);

        String[] cols = { "Book ID", "Title", "Author", "Status" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(table);

        infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane infoScroll = new JScrollPane(infoArea);
        infoScroll.setPreferredSize(new Dimension(280, 0));

        add(title, BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(tableScroll, BorderLayout.CENTER);
        add(infoScroll, BorderLayout.EAST);

        btnList.addActionListener(_ -> loadBooks(Library.getInstance().getBooks()));
        btnAdd.addActionListener(_ -> {
            JTextField fid = new JTextField(), ftitle = new JTextField(), fauthor = new JTextField();
            Object[] fields = { "Book ID:", fid, "Title:", ftitle, "Author:", fauthor };
            int res = JOptionPane.showConfirmDialog(this, fields, "Add Book", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                String id = fid.getText().trim(), titleS = ftitle.getText().trim(), author = fauthor.getText().trim();
                if (id.isEmpty() || titleS.isEmpty() || author.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "All fields required.");
                    return;
                }
                boolean ok = Library.getInstance().addBook(new Book(id, titleS, author));
                JOptionPane.showMessageDialog(this, ok ? "Book added." : "Add failed (duplicate ID).");
                loadBooks(Library.getInstance().getBooks());
            }
        });
        btnRemove.addActionListener(_ -> {
            String id = JOptionPane.showInputDialog(this, "Enter Book ID to remove:");
            if (id != null && !id.trim().isEmpty()) {
                boolean ok = Library.getInstance().removeBook(id.trim());
                JOptionPane.showMessageDialog(this, ok ? "Book removed." : "Cannot remove (issued or not exists).");
                loadBooks(Library.getInstance().getBooks());
            }
        });
        btnRegisterUser.addActionListener(_ -> {
            JTextField tid = new JTextField(), tname = new JTextField();
            JPasswordField tpw = new JPasswordField();
            Object[] fields = { "User ID:", tid, "Name:", tname, "Password:", tpw };
            int res = JOptionPane.showConfirmDialog(this, fields, "Register Student", JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                String id = tid.getText().trim(), name = tname.getText().trim(),
                        pw = new String(tpw.getPassword()).trim();
                try {
                    CredentialValidator.validate(id, pw);
                    if (name.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Enter name.");
                        return;
                    }
                    boolean ok = Library.getInstance().registerUser(new Student(id, name, pw));
                    JOptionPane.showMessageDialog(this, ok ? "Student registered." : "UserID exists.");
                    loadBooks(Library.getInstance().getBooks());
                } catch (InvalidCharacterException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnLogout.addActionListener(_ -> {
            dispose();
            SwingUtilities.invokeLater(() -> new RoleSelectionUI());
        });

        btnManageUsers.addActionListener(_ -> {
            JDialog dialog = new JDialog(this, "All Users", true);
            dialog.setSize(700, 500);
            dialog.setLocationRelativeTo(this);
            String[] userCols = { "User ID", "Name", "Delete" };
            DefaultTableModel userModel = new DefaultTableModel(userCols, 0) {
                public boolean isCellEditable(int r, int c) {
                    return c == 2;
                }
            };
            JTable userTable = new JTable(userModel);
            for (model.User u : Library.getInstance().getUsers()) {
                if (u instanceof model.Student) {
                    userModel.addRow(new Object[] { u.getUserId(), u.getName(), "Delete" });
                }
            }
            userTable.getColumn("Delete").setCellRenderer(new ButtonRenderer());
            userTable.getColumn("Delete").setCellEditor(new ButtonEditor(new JCheckBox(), userModel, userTable));

            // Panel for borrowed books list
            DefaultListModel<String> borrowedModel = new DefaultListModel<>();
            JList<String> borrowedList = new JList<>(borrowedModel);
            borrowedList.setBorder(BorderFactory.createTitledBorder("Borrowed Books"));
            JScrollPane borrowedScroll = new JScrollPane(borrowedList);
            borrowedScroll.setPreferredSize(new Dimension(650, 120));

            // Listen for clicks on the name column
            userTable.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    int row = userTable.rowAtPoint(evt.getPoint());
                    int col = userTable.columnAtPoint(evt.getPoint());
                    if (col == 1 && row >= 0) { // Name column
                        String userId = (String) userModel.getValueAt(row, 0);
                        model.User u = Library.getInstance().findUserById(userId);
                        borrowedModel.clear();
                        if (u instanceof model.Student) {
                            java.util.List<model.Book> borrowed = ((model.Student) u).getBorrowedBooks();
                            if (borrowed.isEmpty()) {
                                borrowedModel.addElement("No books borrowed.");
                            } else {
                                for (model.Book b : borrowed) {
                                    borrowedModel.addElement(b.getTitle() + " (" + b.getBookId() + ")");
                                }
                            }
                        }
                    }
                }
            });

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);
            mainPanel.add(borrowedScroll, BorderLayout.SOUTH);

            dialog.add(mainPanel);
            dialog.setVisible(true);
        });

        loadBooks(Library.getInstance().getBooks());
        setVisible(true);
    }

    // ...existing code...

    // ButtonRenderer and ButtonEditor for delete button in table
    static class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setText("Delete");
        }

        public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r,
                int c) {
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private DefaultTableModel model;
        private JTable table;

        public ButtonEditor(JCheckBox checkBox, DefaultTableModel model, JTable table) {
            super(checkBox);
            this.model = model;
            this.table = table;
        }

        public java.awt.Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            int row = table.getSelectedRow();
            String userId = (String) model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(table, "Delete user " + userId + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Library.getInstance().deleteUser(userId);
                model.removeRow(row);
            }
            return super.getTableCellEditorComponent(t, v, s, r, c);
        }

    }

    private void loadBooks(List<Book> list) {
        tableModel.setRowCount(0);
        for (Book b : list)
            tableModel.addRow(new Object[] { b.getBookId(), b.getTitle(), b.getAuthor(),
                    b.isAvailable() ? "Available" : "Issued" });
        StringBuilder sb = new StringBuilder();
        sb.append("Total books: ").append(list.size()).append("\nTotal users: ")
                .append(Library.getInstance().getUsers().size()).append("\n");
        infoArea.setText(sb.toString());
    }
}
