package ui;

import models.User;
import dao.BorrowRecordDAO;
import javax.swing.*;
import java.awt.*;

public class ReturnPanel extends JPanel {
    private User currentUser;
    private BorrowRecordDAO borrowRecordDAO;
    private JTextField txtBorrowId, txtEquipmentId;
    private JComboBox<String> cmbCondition;
    private JTextArea txtDamageNotes;

    public ReturnPanel(User user) {
        this.currentUser = user;
        this.borrowRecordDAO = new BorrowRecordDAO();
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel lblTitle = new JLabel("EQUIPMENT RETURN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(0, 51, 102));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("Borrow Record ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtBorrowId = createTextField();
        formPanel.add(txtBorrowId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(createLabel("Equipment ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtEquipmentId = createTextField();
        formPanel.add(txtEquipmentId, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(createLabel("Condition on Return:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbCondition = new JComboBox<>(new String[]{"GOOD", "FAIR", "DAMAGED"});
        cmbCondition.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(cmbCondition, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(createLabel("Damage Notes:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtDamageNotes = new JTextArea(3, 20);
        txtDamageNotes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDamageNotes.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        formPanel.add(new JScrollPane(txtDamageNotes), gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setOpaque(false);

        JButton btnReturn = new JButton("PROCESS RETURN");
        btnReturn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnReturn.setBackground(new Color(0, 102, 0));
        btnReturn.setForeground(Color.WHITE);
        btnReturn.setFocusPainted(false);
        btnReturn.setPreferredSize(new Dimension(200, 45));
        btnReturn.addActionListener(e -> processReturn());

        btnPanel.add(btnReturn);

        add(lblTitle, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return field;
    }

    private void processReturn() {
        try {
            int borrowId = Integer.parseInt(txtBorrowId.getText().trim());
            int equipmentId = Integer.parseInt(txtEquipmentId.getText().trim());
            String condition = cmbCondition.getSelectedItem().toString();
            String damageNotes = txtDamageNotes.getText().trim();

            boolean success = borrowRecordDAO.processReturn(borrowId, equipmentId, condition, damageNotes);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "✓ Return Processed Successfully!\nBorrow ID: " + borrowId,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                txtBorrowId.setText("");
                txtEquipmentId.setText("");
                txtDamageNotes.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Return Failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid ID format", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}