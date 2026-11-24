package dao;

import model.*;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class AssessmentDAO {
    public void create(int studentId, int skillId, int score) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO assessments (student_id, skill_id, score) VALUES (?, ?, ?)")) {
            ps.setInt(1, studentId); ps.setInt(2, skillId); ps.setInt(3, score); ps.executeUpdate();
        }
    }
    public List<Assessment> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT a.assessment_id, a.score, a.assessment_date, s.skill_id, s.skill_name FROM assessments a JOIN skills s ON s.skill_id = a.skill_id WHERE a.student_id = ? ORDER BY a.assessment_date DESC";
        List<Assessment> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new Assessment(rs.getInt("assessment_id"), new Skill(rs.getInt("skill_id"), rs.getString("skill_name")), rs.getInt("score"), toLocalDateTime(rs.getTimestamp("assessment_date"))));
            }
        }
        return result;
    }
    private static java.time.LocalDateTime toLocalDateTime(Timestamp t) { return t == null ? null : t.toLocalDateTime(); }
}
