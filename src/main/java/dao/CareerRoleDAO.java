package dao;

import model.CareerRole;
import model.RoleSkill;
import model.Skill;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CareerRoleDAO {
    public List<CareerRole> findAll() throws SQLException {
        List<CareerRole> roles = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT role_id,role_name,description FROM career_roles WHERE is_active=1 ORDER BY role_name"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) roles.add(mapRole(rs));
        }
        return roles;
    }

    public List<CareerRole> findAllForAdmin() throws SQLException {
        List<CareerRole> roles = new ArrayList<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT role_id,role_name,description FROM career_roles ORDER BY is_active DESC,role_name");ResultSet rs=ps.executeQuery()){while(rs.next())roles.add(mapRole(rs));}
        return roles;
    }

    public Optional<CareerRole> findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT role_id,role_name,description FROM career_roles WHERE role_id=? AND is_active=1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapRole(rs)) : Optional.empty(); }
        }
    }

    public List<RoleSkill> findSkillsForRole(int roleId) throws SQLException {
        String sql = "SELECT s.skill_id,s.skill_name,rs.required_level,rs.weight FROM role_skills rs JOIN skills s ON s.skill_id=rs.skill_id AND s.is_active=1 JOIN career_roles r ON r.role_id=rs.role_id AND r.is_active=1 WHERE rs.role_id=? ORDER BY rs.weight DESC,rs.required_level DESC,s.skill_name";
        List<RoleSkill> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roleId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) result.add(new RoleSkill(new Skill(rs.getInt("skill_id"),rs.getString("skill_name")),rs.getInt("required_level"),rs.getDouble("weight"))); }
        }
        return result;
    }

    public int save(CareerRole role) throws SQLException {
        if (role.getId() > 0) {
            try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE career_roles SET role_name=?,description=? WHERE role_id=?")) {
                ps.setString(1, role.getName()); ps.setString(2, role.getDescription()); ps.setInt(3, role.getId()); ps.executeUpdate();
                try(PreparedStatement active=c.prepareStatement("UPDATE career_roles SET is_active=1 WHERE role_id=?")){active.setInt(1,role.getId());active.executeUpdate();}return role.getId();
            }
        }
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO career_roles(role_name,description) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, role.getName()); ps.setString(2, role.getDescription()); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) return rs.getInt(1); }
        }
        throw new SQLException("Role creation did not return an ID.");
    }

    public void delete(int roleId) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE career_roles SET is_active=0 WHERE role_id=?")) { ps.setInt(1, roleId); ps.executeUpdate(); }
    }

    public void saveRequirement(int roleId, int skillId, int requiredLevel, double weight) throws SQLException {
        String sql = "INSERT INTO role_skills(role_id,skill_id,required_level,weight) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE required_level=VALUES(required_level),weight=VALUES(weight)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roleId); ps.setInt(2, skillId); ps.setInt(3, requiredLevel); ps.setDouble(4, weight); ps.executeUpdate();
        }
    }

    public void deleteRequirement(int roleId, int skillId) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM role_skills WHERE role_id=? AND skill_id=?")) { ps.setInt(1, roleId); ps.setInt(2, skillId); ps.executeUpdate(); }
    }

    private static CareerRole mapRole(ResultSet rs) throws SQLException { return new CareerRole(rs.getInt("role_id"),rs.getString("role_name"),rs.getString("description")); }
}
