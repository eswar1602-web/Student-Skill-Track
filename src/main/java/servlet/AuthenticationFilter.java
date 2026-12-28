package servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns = {"/dashboard", "/skills", "/career", "/skill-gap", "/assessments", "/roadmap", "/dashboard/data", "/profile", "/projects", "/admin"})
public class AuthenticationFilter implements Filter {
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        if (req.getSession(false) == null || req.getSession(false).getAttribute("student") == null) {
            ((HttpServletResponse) response).sendRedirect(req.getContextPath() + "/login"); return;
        }
        chain.doFilter(request, response);
    }
}
