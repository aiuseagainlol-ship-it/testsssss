import ui.LoginFrame;
import utils.DatabaseConnection;
import javax.swing.*;
import java.sql.SQLException;

/**
 * Main Application Class - Entry Point
 * Equipment Borrowing System - GUI Version
 */
public class Main {
    public static void main(String[] args) {
        // Set Professional Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                DatabaseConnection.getConnection();
                new LoginFrame().setVisible(true);
            } catch (ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null,
                        "MySQL Driver not found!\nAdd mysql-connector-j.jar to libraries.",
                        "Critical Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Database Connection Failed:\n" + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}