package dao;

import model.*;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class StudentSkillDAO {
    public List<StudentSkill> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT s.skill_id,s.skill_name,s.description,ss.proficiency,ss.demonstrated_level FROM student_skills ss JOIN skills s ON s.skill_id=ss.skill_id WHERE ss.student_id=? ORDER BY s.skill_name";
        List<StudentSkill> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Skill skill = new Skill(rs.getInt("skill_id"),rs.getString("skill_name")); skill.setDescription(rs.getString("description"));
                    int demo = rs.getInt("demonstrated_level"); boolean hasDemo = !rs.wasNull();
                    result.add(new StudentSkill(skill,rs.getInt("proficiency"),hasDemo ? demo : null));
                }
            }
        }
        return result;
    }
    public void save(int studentId, int skillId, int proficiency) throws SQLException {
        String sql = "INSERT INTO student_skills (student_id, skill_id, proficiency) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE proficiency = VALUES(proficiency)";
        // The level change and its skill_history row commit together or not at all.
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql); PreparedStatement history = c.prepareStatement(SkillHistoryDAO.INSERT_SQL)) {
                ps.setInt(1, studentId); ps.setInt(2, skillId); ps.setInt(3, proficiency); ps.executeUpdate();
                history.setInt(1, studentId); history.setInt(2, skillId); history.setInt(3, proficiency); history.executeUpdate();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
    public void delete(int studentId, int skillId) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM student_skills WHERE student_id = ? AND skill_id = ?")) {
            ps.setInt(1, studentId); ps.setInt(2, skillId); ps.executeUpdate();
        }
    }

    public void recordDemonstrated(int studentId, int skillId, int level) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO student_skills(student_id,skill_id,proficiency,demonstrated_level) VALUES(?,?,1,?) ON DUPLICATE KEY UPDATE demonstrated_level=GREATEST(COALESCE(demonstrated_level,0),VALUES(demonstrated_level))");
                 PreparedStatement history = c.prepareStatement("INSERT INTO skill_history(student_id,skill_id,level,source) VALUES(?,?,?,'assessment')")) {
                ps.setInt(1,studentId); ps.setInt(2,skillId); ps.setInt(3,level); ps.executeUpdate();
                history.setInt(1,studentId); history.setInt(2,skillId); history.setInt(3,level); history.executeUpdate();
                c.commit();
            } catch (SQLException e) { c.rollback(); throw e; }
        }
    }
}
