package dao;

import model.Student;
import util.DBConnection;
import java.sql.*;
import java.util.Optional;

public class StudentDAO {
    public Optional<Student> findByEmail(String email) throws SQLException {
        String sql = "SELECT student_id, name, email, password FROM students WHERE email = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }
    public Optional<Student> findById(int id) throws SQLException {
        String sql = "SELECT student_id, name, email, password FROM students WHERE student_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }
    public int create(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, password) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName()); ps.setString(2, student.getEmail()); ps.setString(3, student.getPassword());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) { if (keys.next()) return keys.getInt(1); }
        }
        throw new SQLException("Student creation did not return an ID.");
    }
    public void updatePassword(int studentId, String passwordHash) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE students SET password = ? WHERE student_id = ?")) {
            ps.setString(1, passwordHash); ps.setInt(2, studentId); ps.executeUpdate();
        }
    }
    private Student map(ResultSet rs) throws SQLException { return new Student(rs.getInt("student_id"), rs.getString("name"), rs.getString("email"), rs.getString("password")); }
}
