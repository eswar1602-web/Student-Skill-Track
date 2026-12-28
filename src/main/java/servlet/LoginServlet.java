package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Student;
import service.AuthenticationService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthenticationService auth = new AuthenticationService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            Optional<Student> student = auth.authenticate(req.getParameter("email"), req.getParameter("password"));
            if (student.isEmpty()) { req.setAttribute("error", "Invalid email or password."); doGet(req, resp); return; }
            ServletSupport.signIn(req, student.get()); ServletSupport.redirect(req, resp, "admin".equals(student.get().getRole()) ? "/admin" : "/dashboard");
        } catch (SQLException e) { throw new ServletException("Unable to sign in.", e); }
    }
}
