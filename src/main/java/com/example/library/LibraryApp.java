package com.example.library;

import com.example.library.dao.BookDao;
import com.example.library.dao.IssueDao;
import com.example.library.dao.UserDao;
import com.example.library.model.Book;
import com.example.library.model.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryApp {
    private JFrame frame;
    private User currentUser;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().start());
    }

    public void start() {
        frame = new JFrame("Library");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ensureDefaultAdmin();
        showLogin();
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void ensureDefaultAdmin() {
        try {
            com.example.library.dao.UserDao ud = new com.example.library.dao.UserDao();
            com.example.library.model.User u = ud.findByUsername("admin");
            if (u == null) {
                ud.create(new com.example.library.model.User(0, "admin", "admin", "ADMIN"));
            }
        } catch (Exception ignored) {}
    }

    private void showLogin() {
        JPanel p = new JPanel(new GridLayout(3, 2));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        p.add(new JLabel("Username")); p.add(userField);
        p.add(new JLabel("Password")); p.add(passField);
        JButton login = new JButton("Login");
        p.add(login);

        login.addActionListener((ActionEvent e) -> {
            try {
                UserDao ud = new UserDao();
                User u = ud.findByUsername(userField.getText().trim());
                if (u != null && new String(passField.getPassword()).equals(u.password)) {
                    currentUser = u;
                    showMain();
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid credentials");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        frame.getContentPane().removeAll();
        frame.getContentPane().add(p);
        frame.revalidate();
        frame.repaint();
    }

    private void showMain() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel role = new JLabel("Logged in: " + currentUser.username + " (" + currentUser.role + ")");
        p.add(role, BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        JScrollPane sp = new JScrollPane(area);
        p.add(sp, BorderLayout.CENTER);

        JPanel controls = new JPanel();
        JButton refresh = new JButton("Refresh Books");
        controls.add(refresh);

        if ("ADMIN".equalsIgnoreCase(currentUser.role)) {
            JButton add = new JButton("Add Book");
            controls.add(add);
            add.addActionListener(ev -> doAddBook());
        }
        JButton issue = new JButton("Issue Book by ID");
        controls.add(issue);
        issue.addActionListener(ev -> doIssueBook());

        JButton listIssues = new JButton("List Issues");
        controls.add(listIssues);
        listIssues.addActionListener(ev -> doListIssues(area));

        JButton logout = new JButton("Logout");
        controls.add(logout);
        logout.addActionListener(ev -> { currentUser = null; showLogin(); });

        refresh.addActionListener(ev -> {
            try {
                BookDao bd = new BookDao();
                List<Book> books = bd.all();
                StringBuilder sb = new StringBuilder();
                for (Book b : books) {
                    sb.append(String.format("%d: %s by %s (available %d/%d)\n", b.id, b.title, b.author, b.available, b.total));
                }
                area.setText(sb.toString());
            } catch (Exception ex) {
                ex.printStackTrace();
                area.setText("Error: " + ex.getMessage());
            }
        });

        p.add(controls, BorderLayout.SOUTH);
        frame.getContentPane().removeAll();
        frame.getContentPane().add(p);
        frame.revalidate();
        frame.repaint();
    }

    private void doAddBook() {
        JTextField title = new JTextField();
        JTextField author = new JTextField();
        JTextField total = new JTextField();
        Object[] fields = {"Title", title, "Author", author, "Total copies", total};
        int res = JOptionPane.showConfirmDialog(frame, fields, "Add Book", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                int t = Integer.parseInt(total.getText().trim());
                Book b = new Book(0, title.getText().trim(), author.getText().trim(), t, t);
                new BookDao().create(b);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        }
    }

    private void doIssueBook() {
        String sid = JOptionPane.showInputDialog(frame, "Enter book id to issue:");
        if (sid == null) return;
        try {
            int id = Integer.parseInt(sid.trim());
            BookDao bd = new BookDao();
            Book b = bd.findById(id);
            if (b == null) { JOptionPane.showMessageDialog(frame, "Book not found"); return; }
            if (b.available <= 0) { JOptionPane.showMessageDialog(frame, "No copies available"); return; }
            com.example.library.dao.IssueDao idao = new com.example.library.dao.IssueDao();
            idao.issueBook(currentUser.id, id, LocalDate.now().toString());
            bd.updateAvailability(id, -1);
            JOptionPane.showMessageDialog(frame, "Issued");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
        }
    }

    private void doListIssues(JTextArea area) {
        StringBuilder sb = new StringBuilder();
        for (Object o : DB.getStore().issues.values()) {
            com.example.library.model.Issue is = (com.example.library.model.Issue) o;
            sb.append(String.format("Issue %d: user %d book %d issued %s returned %s\n", is.id, is.userId, is.bookId, is.issueDate, is.returnDate));
        }
        area.setText(sb.toString());
    }
}
