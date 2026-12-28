package dao;

import model.*;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/** Reads skill_history. Rows are written by StudentSkillDAO.save, inside its transaction. */
public class SkillHistoryDAO {
    static final String INSERT_SQL = "INSERT INTO skill_history (student_id, skill_id, level) VALUES (?, ?, ?)";

    /**
     * A student's recorded levels, oldest first.
     *
     * @param skillId only this skill, or null for every skill
     * @param from    only entries recorded at or after this time, or null for no lower bound
     * @param to      only entries recorded before this time (exclusive), or null for no upper bound
     */
    public List<SkillHistoryEntry> findByStudentId(int studentId, Integer skillId, LocalDateTime from, LocalDateTime to) throws SQLException {
        // Only fixed SQL fragments are appended; every value is bound as a parameter.
        StringBuilder sql = new StringBuilder("SELECT h.level, h.recorded_at, s.skill_id, s.skill_name FROM skill_history h JOIN skills s ON s.skill_id = h.skill_id WHERE h.student_id = ?");
        if (skillId != null) sql.append(" AND h.skill_id = ?");
        if (from != null) sql.append(" AND h.recorded_at >= ?");
        if (to != null) sql.append(" AND h.recorded_at < ?");
        sql.append(" ORDER BY h.recorded_at, h.id");

        List<SkillHistoryEntry> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setInt(i++, studentId);
            if (skillId != null) ps.setInt(i++, skillId);
            if (from != null) ps.setTimestamp(i++, Timestamp.valueOf(from));
            if (to != null) ps.setTimestamp(i++, Timestamp.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(new SkillHistoryEntry(new Skill(rs.getInt("skill_id"), rs.getString("skill_name")), rs.getInt("level"), rs.getTimestamp("recorded_at").toLocalDateTime()));
            }
        }
        return result;
    }

    /** All of a student's history, oldest first. */
    public List<SkillHistoryEntry> findByStudentId(int studentId) throws SQLException { return findByStudentId(studentId, null, null, null); }
}
