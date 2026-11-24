package dao;

import model.*;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class CareerRoleDAO {
    public List<CareerRole> findAll() throws SQLException {
        List<CareerRole> roles = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT role_id, role_name FROM career_roles ORDER BY role_name"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) roles.add(new CareerRole(rs.getInt("role_id"), rs.getString("role_name")));
        }
        return roles;
    }
    public Optional<CareerRole> findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT role_id, role_name FROM career_roles WHERE role_id = ?")) {
            ps.setInt(1, id); try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(new CareerRole(rs.getInt("role_id"), rs.getString("role_name"))) : Optional.empty(); }
        }
    }
    public List<RoleSkill> findSkillsForRole(int roleId) throws SQLException {
        String sql = "SELECT s.skill_id, s.skill_name, rs.required_level FROM role_skills rs JOIN skills s ON s.skill_id = rs.skill_id WHERE rs.role_id = ? ORDER BY rs.required_level DESC, s.skill_name";
        List<RoleSkill> roleSkills = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, roleId); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) roleSkills.add(new RoleSkill(new Skill(rs.getInt("skill_id"), rs.getString("skill_name")), rs.getInt("required_level")));
            }
        }
        return roleSkills;
    }
}
