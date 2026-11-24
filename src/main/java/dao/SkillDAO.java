package dao;

import model.Skill;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class SkillDAO {
    public List<Skill> findAll() throws SQLException {
        List<Skill> skills = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id, skill_name FROM skills ORDER BY skill_name"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) skills.add(map(rs));
        }
        return skills;
    }
    public Optional<Skill> findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id, skill_name FROM skills WHERE skill_id = ?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }
    private Skill map(ResultSet rs) throws SQLException { return new Skill(rs.getInt("skill_id"), rs.getString("skill_name")); }
}
