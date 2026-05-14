package ui;

import models.User;
import dao.BorrowRecordDAO;
import models.BorrowRecord;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BorrowerDashboard extends JFrame {
    private User currentUser;
    private BorrowRecordDAO borrowRecordDAO;

    public BorrowerDashboard(User user) {
        this.currentUser = user;
        this.borrowRecordDAO = new BorrowRecordDAO();
        initializeDashboard();
    }

    private void initializeDashboard() {
        setTitle("Borrower Dashboard - My Borrow History");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(0, 51, 102));
        header.setPreferredSize(new Dimension(1000, 100));
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel lblName = new JLabel("Welcome, " + currentUser.getFirstName() + " " + currentUser.getLastName());
        lblName.setForeground(Color.WHITE);
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblStudent = new JLabel("Borrower Account");
        lblStudent.setForeground(Color.LIGHT_GRAY);
        lblStudent.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblStudent.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(Box.createVerticalGlue());
        header.add(lblName);
        header.add(Box.createVerticalStrut(5));
        header.add(lblStudent);
        header.add(Box.createVerticalGlue());

        // Content - Borrow History Table
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] columns = {"ID", "Activity", "Borrow Date", "Expected Return", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Load Borrow History
        List<BorrowRecord> records = borrowRecordDAO.getBorrowRecordsByBorrower(currentUser.getUserId());
        for (BorrowRecord r : records) {
            model.addRow(new Object[]{
                    r.getBorrowId(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getBorrowDate().toLocalDate(),
                    r.getExpectedReturnDate(),
                    r.getReturnStatus()
            });
        }

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnRefresh.setBackground(new Color(0, 102, 204));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> {
            model.setRowCount(0);
            List<BorrowRecord> updated = borrowRecordDAO.getBorrowRecordsByBorrower(currentUser.getUserId());
            for (BorrowRecord r : updated) {
                model.addRow(new Object[]{
                        r.getBorrowId(),
                        r.getClassName() != null ? r.getClassName() : "N/A",
                        r.getBorrowDate().toLocalDate(),
                        r.getExpectedReturnDate(),
                        r.getReturnStatus()
                });
            }
        });

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLogout.setBackground(new Color(204, 0, 0));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.add(btnRefresh);
        btnPanel.add(btnLogout);

        contentPanel.add(scrollPane, BorderLayout.CENTER);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
    }
}