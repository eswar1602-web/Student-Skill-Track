package dao;

import model.Skill;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SkillDAO {
    public List<Skill> findAll() throws SQLException {
        List<Skill> skills = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id,skill_name,description FROM skills WHERE is_active=1 ORDER BY skill_name"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) skills.add(map(rs));
        }
        return skills;
    }
    public List<Skill> findAllForAdmin() throws SQLException {
        List<Skill> skills=new ArrayList<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT skill_id,skill_name,description FROM skills ORDER BY is_active DESC,skill_name");ResultSet rs=ps.executeQuery()){while(rs.next())skills.add(map(rs));}
        return skills;
    }
    public Optional<Skill> findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT skill_id,skill_name,description FROM skills WHERE skill_id=? AND is_active=1")) {
            ps.setInt(1,id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }
    public int save(Skill skill) throws SQLException {
        if (skill.getId() > 0) {
            try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE skills SET skill_name=?,description=? WHERE skill_id=?")) {
                ps.setString(1,skill.getName()); ps.setString(2,skill.getDescription()); ps.setInt(3,skill.getId()); ps.executeUpdate();
                try(PreparedStatement active=c.prepareStatement("UPDATE skills SET is_active=1 WHERE skill_id=?")){active.setInt(1,skill.getId());active.executeUpdate();} return skill.getId();
            }
        }
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO skills(skill_name,description) VALUES(?,?)",Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,skill.getName()); ps.setString(2,skill.getDescription()); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Skill creation did not return an ID.");
    }
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE skills SET is_active=0 WHERE skill_id=?")) { ps.setInt(1,id); ps.executeUpdate(); }
    }
    private static Skill map(ResultSet rs) throws SQLException {
        Skill s = new Skill(rs.getInt("skill_id"),rs.getString("skill_name")); s.setDescription(rs.getString("description")); return s;
    }
}
