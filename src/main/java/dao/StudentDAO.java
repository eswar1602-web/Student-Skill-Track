package dao;

import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAO {
    private static final String SELECT = "SELECT student_id,name,email,password,role,education,interests,career_goals,is_active FROM students";

    public Optional<Student> findByEmail(String email) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    public Optional<Student> findById(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " WHERE student_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    public List<Student> findAllForAdmin() throws SQLException {
        List<Student> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(SELECT + " ORDER BY created_at DESC, student_id DESC"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) result.add(map(rs));
        }
        return result;
    }

    public int create(Student student) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO students (name,email,password) VALUES (?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName()); ps.setString(2, student.getEmail()); ps.setString(3, student.getPassword());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        }
        throw new SQLException("Student creation did not return an ID.");
    }

    public void updatePassword(int studentId, String passwordHash) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE students SET password=? WHERE student_id=?")) {
            ps.setString(1, passwordHash); ps.setInt(2, studentId); ps.executeUpdate();
        }
    }

    public void updateProfile(int studentId, String name, String education, String interests, String careerGoals) throws SQLException {
        String sql = "UPDATE students SET name=?, education=?, interests=?, career_goals=? WHERE student_id=? AND role='student'";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, education); ps.setString(3, interests); ps.setString(4, careerGoals); ps.setInt(5, studentId); ps.executeUpdate();
        }
    }

    public void setActive(int studentId, boolean active) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE students SET is_active=? WHERE student_id=? AND role='student'")) {
            ps.setBoolean(1, active); ps.setInt(2, studentId); ps.executeUpdate();
        }
    }

    private static Student map(ResultSet rs) throws SQLException {
        Student s = new Student(rs.getInt("student_id"), rs.getString("name"), rs.getString("email"), rs.getString("password"));
        s.setRole(rs.getString("role")); s.setEducation(rs.getString("education")); s.setInterests(rs.getString("interests"));
        s.setCareerGoals(rs.getString("career_goals")); s.setActive(rs.getBoolean("is_active"));
        return s;
    }
}
