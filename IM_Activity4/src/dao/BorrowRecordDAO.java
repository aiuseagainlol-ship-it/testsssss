package dao;

import models.BorrowRecord;
import utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BorrowRecord DAO - Data Access Object for Borrow Record operations
 * Demonstrates: Statement, PreparedStatement, CallableStatement
 */
public class BorrowRecordDAO {

    // ==================== STATEMENT USAGE ====================
    /**
     * Get all borrow records - Uses Statement for static query
     */
    public List<BorrowRecord> getAllBorrowRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        String query = "SELECT br.borrow_id, CONCAT(u1.first_name, ' ', u1.last_name) as borrower_name, " +
                "CONCAT(u2.first_name, ' ', u2.last_name) as custodian_name, " +
                "COALESCE(lc.class_name, e.event_name) as activity_name, " +
                "br.borrow_type, br.borrow_date, br.expected_return_date, br.return_status " +
                "FROM BORROW_RECORDS br " +
                "JOIN USERS u1 ON br.borrower_id = u1.user_id " +
                "JOIN USERS u2 ON br.custodian_id = u2.user_id " +
                "LEFT JOIN LABORATORY_CLASSES lc ON br.class_id = lc.class_id " +
                "LEFT JOIN EVENTS e ON br.event_id = e.event_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();  // ← STATEMENT
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all borrow records: " + e.getMessage());
        }
        return records;
    }

    /**
     * Get unreturned records - Uses Statement
     */
    public List<BorrowRecord> getUnreturnedRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        String query = "SELECT br.borrow_id, CONCAT(u1.first_name, ' ', u1.last_name) as borrower_name, " +
                "CONCAT(u2.first_name, ' ', u2.last_name) as custodian_name, " +
                "COALESCE(lc.class_name, e.event_name) as activity_name, " +
                "br.borrow_type, br.borrow_date, br.expected_return_date, br.return_status " +
                "FROM BORROW_RECORDS br " +
                "JOIN USERS u1 ON br.borrower_id = u1.user_id " +
                "JOIN USERS u2 ON br.custodian_id = u2.user_id " +
                "LEFT JOIN LABORATORY_CLASSES lc ON br.class_id = lc.class_id " +
                "LEFT JOIN EVENTS e ON br.event_id = e.event_id " +
                "WHERE br.return_status IN ('ACTIVE', 'OVERDUE') " +
                "ORDER BY br.expected_return_date ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving unreturned records: " + e.getMessage());
        }
        return records;
    }

    // ==================== PREPAREDSTATEMENT USAGE ====================
    /**
     * Get borrow records by status - Uses PreparedStatement
     */
    public List<BorrowRecord> getBorrowRecordsByStatus(String status) {
        List<BorrowRecord> records = new ArrayList<>();
        String query = "SELECT br.borrow_id, CONCAT(u1.first_name, ' ', u1.last_name) as borrower_name, " +
                "CONCAT(u2.first_name, ' ', u2.last_name) as custodian_name, " +
                "COALESCE(lc.class_name, e.event_name) as activity_name, " +
                "br.borrow_type, br.borrow_date, br.expected_return_date, br.return_status " +
                "FROM BORROW_RECORDS br " +
                "JOIN USERS u1 ON br.borrower_id = u1.user_id " +
                "JOIN USERS u2 ON br.custodian_id = u2.user_id " +
                "LEFT JOIN LABORATORY_CLASSES lc ON br.class_id = lc.class_id " +
                "LEFT JOIN EVENTS e ON br.event_id = e.event_id " +
                "WHERE br.return_status = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {  // ← PREPAREDSTATEMENT

            pstmt.setString(1, status);  // ← Parameter binding
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving borrow records by status: " + e.getMessage());
        }
        return records;
    }

    /**
     * Get borrow records by borrower - Uses PreparedStatement
     */
    public List<BorrowRecord> getBorrowRecordsByBorrower(int borrowerId) {
        List<BorrowRecord> records = new ArrayList<>();
        String query = "SELECT br.borrow_id, CONCAT(u1.first_name, ' ', u1.last_name) as borrower_name, " +
                "CONCAT(u2.first_name, ' ', u2.last_name) as custodian_name, " +
                "COALESCE(lc.class_name, e.event_name) as activity_name, " +
                "br.borrow_type, br.borrow_date, br.expected_return_date, br.return_status " +
                "FROM BORROW_RECORDS br " +
                "JOIN USERS u1 ON br.borrower_id = u1.user_id " +
                "JOIN USERS u2 ON br.custodian_id = u2.user_id " +
                "LEFT JOIN LABORATORY_CLASSES lc ON br.class_id = lc.class_id " +
                "LEFT JOIN EVENTS e ON br.event_id = e.event_id " +
                "WHERE br.borrower_id = ? ORDER BY br.borrow_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, borrowerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving borrow records by borrower: " + e.getMessage());
        }
        return records;
    }

    // ==================== CALLABLESTATEMENT USAGE (Stored Procedure) ====================
    /**
     * Process equipment checkout using Stored Procedure
     * Demonstrates CallableStatement for invoking sp_checkout_equipment
     * @return The new borrow_id generated by the procedure, or -1 on error
     */
    public int processCheckout(int borrowerId, int custodianId, String borrowType,
                               Integer classId, Integer eventId, String returnDate,
                               String notes, int equipmentId, int quantity, String condition) {

        String query = "{CALL sp_checkout_equipment(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";  // ← CallableStatement syntax for procedure

        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cs = conn.prepareCall(query)) {  // ← CALLABLESTATEMENT

            // Set IN parameters (positions 1-10)
            cs.setInt(1, borrowerId);                    // p_borrower_id
            cs.setInt(2, custodianId);                   // p_custodian_id
            cs.setString(3, borrowType);                 // p_borrow_type
            cs.setObject(4, classId);                    // p_class_id (nullable)
            cs.setObject(5, eventId);                    // p_event_id (nullable)
            cs.setDate(6, java.sql.Date.valueOf(returnDate));  // p_expected_return_date
            cs.setString(7, notes);                      // p_notes
            cs.setInt(8, equipmentId);                   // p_equipment_id
            cs.setInt(9, quantity);                      // p_quantity
            cs.setString(10, condition);                 // p_condition_on_checkout

            // Register OUT parameter (position 11)
            cs.registerOutParameter(11, Types.INTEGER);  // p_borrow_id

            // Execute the stored procedure
            cs.execute();

            // Retrieve the OUT parameter value
            return cs.getInt(11);  // Returns new borrow_id

        } catch (SQLException e) {
            System.err.println("Error calling stored procedure: " + e.getMessage());
            return -1;
        }
    }

    /**
     * Process equipment return - Uses PreparedStatement with transaction
     */
    public boolean processReturn(int borrowId, int equipmentId, String condition, String damageNotes) {
        String q1 = "UPDATE BORROW_RECORDS SET actual_return_date = NOW(), return_status = 'RETURNED' WHERE borrow_id = ?";
        String q2 = "UPDATE BORROW_DETAILS SET condition_on_return = ?, damage_notes = ? WHERE borrow_id = ? AND equipment_id = ?";
        String q3 = "UPDATE EQUIPMENT SET status = 'AVAILABLE' WHERE equipment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);  // Start transaction

            try (PreparedStatement p1 = conn.prepareStatement(q1);
                 PreparedStatement p2 = conn.prepareStatement(q2);
                 PreparedStatement p3 = conn.prepareStatement(q3)) {  // ← PREPAREDSTATEMENT

                // Update BORROW_RECORDS
                p1.setInt(1, borrowId);
                if (p1.executeUpdate() == 0) throw new Exception("Borrow ID not found");

                // Update BORROW_DETAILS
                p2.setString(1, condition);
                p2.setString(2, damageNotes);
                p2.setInt(3, borrowId);
                p2.setInt(4, equipmentId);
                p2.executeUpdate();

                // Update EQUIPMENT status
                p3.setInt(1, equipmentId);
                p3.executeUpdate();

                conn.commit();  // Commit transaction
                return true;

            } catch (Exception ex) {
                conn.rollback();  // Rollback on error
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            System.err.println("Error processing return: " + e.getMessage());
            return false;
        }
    }

    // ==================== HELPER METHOD ====================
    private BorrowRecord mapResultSet(ResultSet rs) throws SQLException {
        return new BorrowRecord(
                rs.getInt("borrow_id"),
                rs.getString("borrower_name"),
                rs.getString("custodian_name"),
                rs.getString("activity_name"),
                rs.getString("borrow_type"),
                rs.getTimestamp("borrow_date").toLocalDateTime(),
                rs.getString("expected_return_date"),
                rs.getString("return_status")
        );
    }
}