package dao;

import model.*;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentSkillDAO {
    public List<StudentSkill> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT s.skill_id, s.skill_name, ss.proficiency FROM student_skills ss JOIN skills s ON s.skill_id = ss.skill_id WHERE ss.student_id = ? ORDER BY s.skill_name";
        List<StudentSkill> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new StudentSkill(new Skill(rs.getInt("skill_id"), rs.getString("skill_name")), rs.getInt("proficiency")));
            }
        }
        return result;
    }
    public void save(int studentId, int skillId, int proficiency) throws SQLException {
        String sql = "INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE proficiency = VALUES(proficiency)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setInt(2, skillId); ps.setInt(3, proficiency); ps.executeUpdate();
        }
    }
    public void delete(int studentId, int skillId) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM student_skills WHERE student_id = ? AND skill_id = ?")) {
            ps.setInt(1, studentId); ps.setInt(2, skillId); ps.executeUpdate();
        }
    }
}
