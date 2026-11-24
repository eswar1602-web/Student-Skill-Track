package servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Student;
import java.io.IOException;

final class ServletSupport {
    private ServletSupport() { }
    static Student student(HttpServletRequest request) { return (Student) request.getSession(false).getAttribute("student"); }
    static void alert(HttpServletRequest request, String message) { request.getSession().setAttribute("flash", message); }
    static void redirect(HttpServletRequest request, HttpServletResponse response, String path) throws IOException { response.sendRedirect(request.getContextPath() + path); }
    static Integer selectedRoleId(HttpSession session) { return (Integer) session.getAttribute("targetRoleId"); }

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
