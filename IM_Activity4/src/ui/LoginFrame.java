package ui;

import dao.UserDAO;
import models.User;
import utils.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        initializeComponents();
    }

    private void initializeComponents() {
        setTitle("SLU CIS - Equipment Borrowing System");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Gradient Background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(0, 51, 102),
                        0, getHeight(), new Color(0, 102, 153));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        // Title
        JLabel lblTitle = new JLabel("EQUIPMENT BORROWING SYSTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(60, 30, 330, 30);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(lblTitle);

        // Login Form
        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new GridLayout(4, 2, 10, 15));
        loginPanel.setOpaque(false);
        loginPanel.setBounds(50, 110, 330, 160);

        loginPanel.add(new JLabel("  Username:"));
        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        loginPanel.add(txtUsername);

        loginPanel.add(new JLabel("  Password:"));
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        loginPanel.add(txtPassword);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        btnPanel.setOpaque(false);

        JButton btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setBackground(new Color(0, 153, 0));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(100, 35));
        btnLogin.addActionListener(e -> attemptLogin());

        JButton btnExit = new JButton("Exit");
        btnExit.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExit.setBackground(new Color(204, 0, 0));
        btnExit.setForeground(Color.WHITE);
        btnExit.setFocusPainted(false);
        btnExit.setPreferredSize(new Dimension(100, 35));
        btnExit.addActionListener(e -> System.exit(0));

        btnPanel.add(btnLogin);
        btnPanel.add(btnExit);

        mainPanel.add(loginPanel);
        mainPanel.add(btnPanel);
        btnPanel.setBounds(50, 280, 330, 40);

        add(mainPanel);
    }

    private void attemptLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter credentials",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = userDAO.getUserByUsername(username);

        if (user == null || !user.getPassword().equals(password) || !"ACTIVE".equals(user.getStatus())) {
            JOptionPane.showMessageDialog(this, "Invalid username or password",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Structural Constraint: Borrowers MUST be in STUDENTS table
        if ("BORROWER".equals(user.getRole()) && !userDAO.isRegisteredStudent(user.getUserId())) {
            JOptionPane.showMessageDialog(this, "User not registered as Student",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Welcome, " + user.getFirstName() + "!",
                "Success", JOptionPane.INFORMATION_MESSAGE);

        dispose();
        openDashboard(user);
    }

    private void openDashboard(User user) {
        try {
            DatabaseConnection.getConnection();
            switch (user.getRole()) {
                case "CUSTODIAN":
                    new CustodianDashboard(user).setVisible(true);
                    break;
                case "ADMIN":
                    new AdminDashboard(user).setVisible(true);
                    break;
                case "BORROWER":
                    new BorrowerDashboard(user).setVisible(true);
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Role not supported: " + user.getRole());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }
}