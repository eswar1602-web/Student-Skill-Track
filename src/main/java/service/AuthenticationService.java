package service;

import dao.StudentDAO;
import model.Student;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Optional;

public class AuthenticationService {
    private static final String DUPLICATE_EMAIL = "An account already exists for this email.";
    private final StudentDAO studentDAO = new StudentDAO();

    public Student register(String name, String email, String password) throws SQLException {
        name = name == null ? "" : name.trim(); email = email == null ? "" : email.trim().toLowerCase();
        if (name.isBlank() || name.length() > 100 || email.length() > 100 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || password == null || password.length() < 8 || password.length() > 128) throw new IllegalArgumentException("Enter a name, valid email, and a password from 8 to 128 characters.");
        if (studentDAO.findByEmail(email).isPresent()) throw new IllegalArgumentException(DUPLICATE_EMAIL);
        Student student = new Student(0, name, email, PasswordHasher.hash(password));
        try {
            student.setId(studentDAO.create(student));
        } catch (SQLIntegrityConstraintViolationException e) {
            // Another request registered the same email between the check above and the insert.
            throw new IllegalArgumentException(DUPLICATE_EMAIL);
        }
        return student;
    }

    public Optional<Student> authenticate(String email, String password) throws SQLException {
        if (email == null || password == null) return Optional.empty();
        Optional<Student> result = studentDAO.findByEmail(email.trim().toLowerCase());
        if (result.isEmpty()) return Optional.empty();
        Student student = result.get();
        if (!student.isActive()) return Optional.empty();
        String stored = student.getPassword();
        if (stored == null) return Optional.empty();
        if (PasswordHasher.isHash(stored)) return PasswordHasher.matches(password, stored) ? result : Optional.empty();
        // Legacy plaintext row: compare in constant time, then upgrade it to a hash.
        if (MessageDigest.isEqual(stored.getBytes(StandardCharsets.UTF_8), password.getBytes(StandardCharsets.UTF_8))) {
            student.setPassword(PasswordHasher.hash(password));
            studentDAO.updatePassword(student.getId(), student.getPassword());
            return result;
        }
        return Optional.empty();
    }
}
