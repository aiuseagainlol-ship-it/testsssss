package ui;

import dao.BorrowRecordDAO;
import models.BorrowRecord;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RecordsPanel extends JPanel {
    private BorrowRecordDAO dao;
    private DefaultTableModel model;
    private JTable table;
    private JLabel lblCount;

    public RecordsPanel() {
        dao = new BorrowRecordDAO();
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 245));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel lblTitle = new JLabel("BORROW RECORDS");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 51, 102));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        lblCount = new JLabel("Loading...");
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCount.setForeground(new Color(0, 102, 0));
        headerPanel.add(lblCount, BorderLayout.EAST);

        String[] columns = {"ID", "Borrower", "Custodian", "Activity", "Type", "Borrow Date", "Return Date", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnAll = createFilterButton("All", "ALL");
        JButton btnActive = createFilterButton("Active", "ACTIVE");
        JButton btnReturned = createFilterButton("Returned", "RETURNED");

        btnPanel.add(btnAll);
        btnPanel.add(btnActive);
        btnPanel.add(btnReturned);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadRecords("ALL");
    }

    private JButton createFilterButton(String text, String filter) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(new Color(0, 102, 204));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.addActionListener(e -> loadRecords(filter));
        return btn;
    }

    private void loadRecords(String filter) {
        model.setRowCount(0);
        List<BorrowRecord> list = "ALL".equals(filter) ?
                dao.getAllBorrowRecords() : dao.getBorrowRecordsByStatus(filter);

        for (BorrowRecord r : list) {
            model.addRow(new Object[]{
                    r.getBorrowId(), r.getBorrowerName(), r.getCustodianName(),
                    r.getClassName() != null ? r.getClassName() : "N/A",
                    r.getBorrowType(), r.getBorrowDate().toLocalDate(),
                    r.getExpectedReturnDate(), r.getReturnStatus()
            });
        }
        lblCount.setText("Total Records: " + list.size());
    }
}