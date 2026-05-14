package ui;

import models.User;
import javax.swing.*;
import java.awt.*;

public class CustodianDashboard extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private User currentUser;

    public CustodianDashboard(User user) {
        this.currentUser = user;
        initializeDashboard();
    }

    private void initializeDashboard() {
        setTitle("Custodian Dashboard - Equipment Management");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(new EquipmentPanel(), "Equipment");
        mainPanel.add(new CheckoutPanel(currentUser), "Checkout");
        mainPanel.add(new ReturnPanel(currentUser), "Return");
        mainPanel.add(new RecordsPanel(), "Records");

        JPanel navBar = createNavigationBar();

        setLayout(new BorderLayout());
        add(navBar, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

    private JPanel createNavigationBar() {
        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        navBar.setBackground(new Color(30, 30, 30));
        navBar.setPreferredSize(new Dimension(1200, 70));

        JButton btnEquipment = createNavButton("Equipment", "Equipment");
        JButton btnCheckout = createNavButton("Checkout", "Checkout");
        JButton btnReturn = createNavButton("Return", "Return");
        JButton btnRecords = createNavButton("Records", "Records");
        JButton btnLogout = createNavButton("Logout", "Logout");

        navBar.add(btnEquipment);
        navBar.add(btnCheckout);
        navBar.add(btnReturn);
        navBar.add(btnRecords);
        navBar.add(Box.createHorizontalGlue());

        JLabel lblWelcome = new JLabel("Welcome, " + currentUser.getFirstName() + " (Custodian)");
        lblWelcome.setForeground(Color.LIGHT_GRAY);
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        navBar.add(lblWelcome);
        navBar.add(btnLogout);

        return navBar;
    }

    private JButton createNavButton(String text, String action) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(60, 60, 60));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(120, 35));

        if ("Logout".equals(action)) {
            btn.setBackground(new Color(204, 0, 0));
            btn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        } else {
            btn.addActionListener(e -> cardLayout.show(mainPanel, action));
        }
        return btn;
    }
}