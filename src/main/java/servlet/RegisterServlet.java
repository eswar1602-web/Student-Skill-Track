package servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Student;
import service.AuthenticationService;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final AuthenticationService auth = new AuthenticationService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            Student student = auth.register(req.getParameter("name"), req.getParameter("email"), req.getParameter("password"));
            ServletSupport.signIn(req, student); ServletSupport.redirect(req, resp, "/dashboard");
        } catch (IllegalArgumentException e) { req.setAttribute("error", e.getMessage()); doGet(req, resp); }
        catch (SQLException e) { throw new ServletException("Unable to create account.", e); }
    }
}
