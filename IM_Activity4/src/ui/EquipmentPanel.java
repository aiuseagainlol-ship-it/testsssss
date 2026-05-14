package ui;

import dao.EquipmentDAO;
import models.Equipment;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EquipmentPanel extends JPanel {
    private EquipmentDAO equipmentDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblStats;

    public EquipmentPanel() {
        equipmentDAO = new EquipmentDAO();
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(245, 245, 245));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        JLabel lblTitle = new JLabel("EQUIPMENT INVENTORY");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(0, 51, 102));
        headerPanel.add(lblTitle, BorderLayout.WEST);

        lblStats = new JLabel("Loading statistics...");
        lblStats.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStats.setForeground(new Color(0, 102, 0));
        headerPanel.add(lblStats, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Barcode", "Equipment Name", "Category", "Status", "Location"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(200, 230, 255));
        table.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnRefresh.setBackground(new Color(0, 102, 204));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.addActionListener(e -> loadEquipment());

        JButton btnAvailable = new JButton("Available");
        btnAvailable.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAvailable.setBackground(new Color(0, 153, 0));
        btnAvailable.setForeground(Color.WHITE);
        btnAvailable.setFocusPainted(false);
        btnAvailable.addActionListener(e -> filterByStatus("AVAILABLE"));

        JButton btnCheckedOut = new JButton("Checked Out");
        btnCheckedOut.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnCheckedOut.setBackground(new Color(204, 102, 0));
        btnCheckedOut.setForeground(Color.WHITE);
        btnCheckedOut.setFocusPainted(false);
        btnCheckedOut.addActionListener(e -> filterByStatus("CHECKED_OUT"));

        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnAvailable);
        buttonPanel.add(btnCheckedOut);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadEquipment();
    }

    private void loadEquipment() {
        tableModel.setRowCount(0);
        List<Equipment> list = equipmentDAO.getAllEquipment();

        int available = 0, checkedOut = 0;
        for (Equipment eq : list) {
            tableModel.addRow(new Object[]{
                    eq.getEquipmentId(), eq.getBarcode(), eq.getEquipmentName(),
                    eq.getCategoryName(), eq.getStatus(), eq.getLocation()
            });
            if ("AVAILABLE".equals(eq.getStatus())) available++;
            else if ("CHECKED_OUT".equals(eq.getStatus())) checkedOut++;
        }

        // Call Stored Function via DAO
        int dbAvailable = equipmentDAO.getEquipmentCountByStatus("AVAILABLE");
        lblStats.setText(String.format("Total: %d | Available: %d (DB: %d) | Checked Out: %d",
                list.size(), available, dbAvailable, checkedOut));
    }

    private void filterByStatus(String status) {
        tableModel.setRowCount(0);
        List<Equipment> list = equipmentDAO.getEquipmentByStatus(status);
        for (Equipment eq : list) {
            tableModel.addRow(new Object[]{
                    eq.getEquipmentId(), eq.getBarcode(), eq.getEquipmentName(),
                    eq.getCategoryName(), eq.getStatus(), eq.getLocation()
            });
        }
        lblStats.setText("Showing: " + status + " (" + list.size() + " items)");
    }
}