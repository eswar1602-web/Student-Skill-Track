package servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    /** A rejected (expired-token) logout is redirected here as a GET; just send the user to sign in. */
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException { ServletSupport.redirect(req, resp, "/login"); }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException { HttpSession session=req.getSession(false); if(session != null) session.invalidate(); ServletSupport.redirect(req, resp, "/login"); }
}
