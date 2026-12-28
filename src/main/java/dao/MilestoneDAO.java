package dao;

import util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/** Reads and writes student_milestones (one row per student and skill). */
public class MilestoneDAO {
    /** Completed milestones for a student: skill id to completion time. */
    public Map<Integer, LocalDateTime> findCompleted(int studentId) throws SQLException {
        Map<Integer, LocalDateTime> completed = new HashMap<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id, completed_at FROM student_milestones WHERE student_id = ? AND completed = 1")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp at = rs.getTimestamp("completed_at");
                    completed.put(rs.getInt("skill_id"), at == null ? LocalDateTime.MIN : at.toLocalDateTime());
                }
            }
        }
        return completed;
    }

    /** Marks a milestone complete. Re-marking an already completed milestone keeps its original time. */
    public void markComplete(int studentId, int skillId) throws SQLException {
        // completed_at is assigned before completed, so the IF still sees the old flag.
        String sql = "INSERT INTO student_milestones (student_id, skill_id, completed, completed_at) VALUES (?, ?, 1, CURRENT_TIMESTAMP) "
                + "ON DUPLICATE KEY UPDATE completed_at = IF(completed = 1, completed_at, CURRENT_TIMESTAMP), completed = 1";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, skillId); ps.executeUpdate();
        }
    }
}
