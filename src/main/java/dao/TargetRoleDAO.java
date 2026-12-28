package dao;

import util.DBConnection;
import java.sql.*;
import java.util.Optional;

/** Reads and writes a student's chosen target career role (student_target_role, one row per student). */
public class TargetRoleDAO {
    public Optional<Integer> findRoleId(int studentId) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT role_id FROM student_target_role WHERE student_id = ?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(rs.getInt("role_id")) : Optional.empty(); }
        }
    }
    public void save(int studentId, int roleId) throws SQLException {
        String sql = "INSERT INTO student_target_role (student_id, role_id) VALUES (?, ?) ON DUPLICATE KEY UPDATE role_id = VALUES(role_id), updated_at = CURRENT_TIMESTAMP";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, roleId); ps.executeUpdate();
        }
    }
}
