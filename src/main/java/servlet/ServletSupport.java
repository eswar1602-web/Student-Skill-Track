package servlet;

import dao.TargetRoleDAO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Student;
import java.io.IOException;
import java.sql.SQLException;

final class ServletSupport {
    private ServletSupport() { }
    static Student student(HttpServletRequest request) { return (Student) request.getSession(false).getAttribute("student"); }
    static void alert(HttpServletRequest request, String message) { request.getSession().setAttribute("flash", message); }
    static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException { response.sendRedirect(request.getContextPath() + path); }

    private static final String TARGET_ROLE_KEY = "targetRoleId";
    private static final String TARGET_ROLE_LOADED_KEY = "targetRoleLoaded";
    private static final TargetRoleDAO TARGET_ROLES = new TargetRoleDAO();

    /**
     * The signed-in student's target role id, or null if none is chosen. The database
     * (student_target_role) is the source of truth; the session only caches the answer,
     * so the first call after login loads it and later calls skip the query.
     */
    static Integer targetRoleId(HttpServletRequest request) throws SQLException {
        HttpSession session = request.getSession();
        if (session.getAttribute(TARGET_ROLE_LOADED_KEY) == null) {
            session.setAttribute(TARGET_ROLE_KEY, TARGET_ROLES.findRoleId(student(request).getId()).orElse(null));
            session.setAttribute(TARGET_ROLE_LOADED_KEY, Boolean.TRUE);
        }
        return (Integer) session.getAttribute(TARGET_ROLE_KEY);
    }

    /** Saves the target role to the database first, then refreshes the session cache. */
    static void saveTargetRoleId(HttpServletRequest request, int roleId) throws SQLException {
        TARGET_ROLES.save(student(request).getId(), roleId);
        HttpSession session = request.getSession();
        session.setAttribute(TARGET_ROLE_KEY, roleId);
        session.setAttribute(TARGET_ROLE_LOADED_KEY, Boolean.TRUE);
    }

    /** Parses a form number; a missing or malformed value becomes a message the user can act on. */
    static int wholeNumber(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please fill in every field with a valid choice.");
        }
    }

    /** Replaces any existing session (prevents session fixation) and signs the student in. */
    static void signIn(HttpServletRequest request, Student student) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        request.getSession(true).setAttribute("student", student);
    }
}
