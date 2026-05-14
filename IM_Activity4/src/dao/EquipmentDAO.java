package dao;

import models.Equipment;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Equipment DAO - Data Access Object for Equipment operations
 * Demonstrates: Statement, PreparedStatement, CallableStatement
 */
public class EquipmentDAO {

    // ==================== STATEMENT USAGE ====================
    /**
     * Get all equipment - Uses Statement for static query
     * @return List of all Equipment objects
     */
    public List<Equipment> getAllEquipment() {
        List<Equipment> equipment = new ArrayList<>();
        String query = "SELECT e.equipment_id, e.barcode, e.equipment_name, c.category_name, " +
                "e.status, e.location FROM EQUIPMENT e " +
                "JOIN CATEGORIES c ON e.category_id = c.category_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();  // ← STATEMENT
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Equipment eq = new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("barcode"),
                        rs.getString("equipment_name"),
                        rs.getString("category_name"),
                        rs.getString("status"),
                        rs.getString("location")
                );
                equipment.add(eq);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all equipment: " + e.getMessage());
        }
        return equipment;
    }

    // ==================== PREPAREDSTATEMENT USAGE ====================
    /**
     * Get equipment by status - Uses PreparedStatement for parameterized query
     * @param status The status to filter by
     * @return List of Equipment objects with the specified status
     */
    public List<Equipment> getEquipmentByStatus(String status) {
        List<Equipment> equipment = new ArrayList<>();
        String query = "SELECT e.equipment_id, e.barcode, e.equipment_name, c.category_name, " +
                "e.status, e.location FROM EQUIPMENT e " +
                "JOIN CATEGORIES c ON e.category_id = c.category_id " +
                "WHERE e.status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {  // ← PREPAREDSTATEMENT

            pstmt.setString(1, status);  // ← Parameter binding (prevents SQL injection)
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Equipment eq = new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("barcode"),
                        rs.getString("equipment_name"),
                        rs.getString("category_name"),
                        rs.getString("status"),
                        rs.getString("location")
                );
                equipment.add(eq);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving equipment by status: " + e.getMessage());
        }
        return equipment;
    }

    /**
     * Get equipment by barcode - Uses PreparedStatement
     */
    public Equipment getEquipmentByBarcode(String barcode) {
        String query = "SELECT e.equipment_id, e.barcode, e.equipment_name, c.category_name, " +
                "e.description, e.status, e.purchase_date, e.value, e.location " +
                "FROM EQUIPMENT e JOIN CATEGORIES c ON e.category_id = c.category_id " +
                "WHERE e.barcode = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, barcode);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Equipment eq = new Equipment(
                        rs.getInt("equipment_id"),
                        rs.getString("barcode"),
                        rs.getString("equipment_name"),
                        rs.getString("category_name"),
                        rs.getString("status"),
                        rs.getString("location")
                );
                eq.setDescription(rs.getString("description"));
                eq.setPurchaseDate(rs.getString("purchase_date"));
                eq.setValue(rs.getDouble("value"));
                return eq;
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving equipment by barcode: " + e.getMessage());
        }
        return null;
    }

    // ==================== CALLABLESTATEMENT USAGE (Stored Function) ====================
    /**
     * Get count of equipment by status using Stored Function
     * Demonstrates CallableStatement for invoking fn_equipment_status_count
     * @param status The status to count (AVAILABLE, CHECKED_OUT, etc.)
     * @return The count of equipment items
     */
    public int getEquipmentCountByStatus(String status) {
        String query = "{? = CALL fn_equipment_status_count(?)}";  // ← CallableStatement syntax for function
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(query)) {  // ← CALLABLESTATEMENT

            // Register output parameter (RETURN value) - position 1
            cs.registerOutParameter(1, Types.INTEGER);

            // Set input parameter - position 2
            cs.setString(2, status);

            // Execute the function
            cs.execute();

            // Retrieve the return value
            return cs.getInt(1);

        } catch (SQLException e) {
            System.err.println("Error calling stored function: " + e.getMessage());
            return 0;
        }
    }

    // ==================== HELPER METHODS ====================
    public List<Equipment> getAvailableEquipment() {
        return getEquipmentByStatus("AVAILABLE");
    }

    public List<Equipment> getCheckedOutEquipment() {
        return getEquipmentByStatus("CHECKED_OUT");
    }
}