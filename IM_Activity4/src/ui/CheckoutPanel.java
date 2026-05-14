package ui;

import models.User;
import dao.BorrowRecordDAO;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CheckoutPanel extends JPanel {
    private User currentUser;
    private BorrowRecordDAO borrowRecordDAO;
    private JTextField txtBorrowerId, txtEquipmentId, txtQuantity, txtReturnDate;
    private JTextArea txtNotes;

    public CheckoutPanel(User user) {
        this.currentUser = user;
        this.borrowRecordDAO = new BorrowRecordDAO();
        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

        JLabel lblTitle = new JLabel("EQUIPMENT CHECKOUT", SwingConstants.CENTER);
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
        formPanel.add(createLabel("Borrower ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtBorrowerId = createTextField();
        formPanel.add(txtBorrowerId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(createLabel("Equipment ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtEquipmentId = createTextField();
        formPanel.add(txtEquipmentId, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(createLabel("Quantity:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtQuantity = createTextField();
        txtQuantity.setText("1");
        formPanel.add(txtQuantity, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(createLabel("Return Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtReturnDate = createTextField();
        txtReturnDate.setText(LocalDate.now().plusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE));
        formPanel.add(txtReturnDate, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(createLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNotes = new JTextArea(3, 20);
        txtNotes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtNotes.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        formPanel.add(new JScrollPane(txtNotes), gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        btnPanel.setOpaque(false);

        JButton btnCheckout = new JButton("PROCESS CHECKOUT");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCheckout.setBackground(new Color(0, 102, 0));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFocusPainted(false);
        btnCheckout.setPreferredSize(new Dimension(200, 45));
        btnCheckout.addActionListener(e -> processCheckout());

        JButton btnClear = new JButton("CLEAR");
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnClear.setBackground(new Color(102, 102, 102));
        btnClear.setForeground(Color.WHITE);
        btnClear.setFocusPainted(false);
        btnClear.setPreferredSize(new Dimension(150, 45));
        btnClear.addActionListener(e -> clearFields());

        btnPanel.add(btnCheckout);
        btnPanel.add(btnClear);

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

    private void processCheckout() {
        try {
            int borrowerId = Integer.parseInt(txtBorrowerId.getText().trim());
            int equipmentId = Integer.parseInt(txtEquipmentId.getText().trim());
            int quantity = Integer.parseInt(txtQuantity.getText().trim());
            String returnDate = txtReturnDate.getText().trim();
            String notes = txtNotes.getText().trim();

            if (quantity <= 0) {
                showError("Quantity must be greater than 0");
                return;
            }

            LocalDate.parse(returnDate); // Validate date format

            // CALLABLESTATEMENT - Stored Procedure
            int newBorrowId = borrowRecordDAO.processCheckout(
                    borrowerId, currentUser.getUserId(), "CLASS_ACTIVITY",
                    null, null, returnDate, notes, equipmentId, quantity, "GOOD");

            if (newBorrowId > 0) {
                showSuccess("✓ Checkout Successful!\nBorrow ID: " + newBorrowId);
                clearFields();
            } else {
                showError("Checkout Failed - Check equipment availability");
            }

        } catch (NumberFormatException e) {
            showError("Please enter valid numbers for IDs");
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtBorrowerId.setText("");
        txtEquipmentId.setText("");
        txtQuantity.setText("1");
        txtNotes.setText("");
        txtReturnDate.setText(LocalDate.now().plusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
}