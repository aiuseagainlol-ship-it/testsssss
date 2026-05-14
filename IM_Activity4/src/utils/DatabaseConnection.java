package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Match your WAMP settings exactly
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/equipments?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // WAMP default is empty

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("✓ Database connection established: equipments (InnoDB)");
            }
            return connection;
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL Driver not found. Add mysql-connector-j to project libraries.");
            throw new SQLException("Driver loading failed", e);
        } catch (SQLException e) {
            System.err.println("✗ Connection failed: " + e.getMessage());
            System.err.println("  - Check WAMP MySQL is running (green icon)");
            System.err.println("  - Verify database 'equipments' exists");
            System.err.println("  - Confirm credentials in DatabaseConnection.java");
            throw e;
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("✓ Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}