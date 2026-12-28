package servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import model.Student;
import java.io.IOException;

@WebFilter("/admin")
public class AdminFilter implements Filter {
    @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException{
        HttpServletRequest req=(HttpServletRequest)request;HttpServletResponse resp=(HttpServletResponse)response;
        HttpSession session=req.getSession(false);Object value=session==null?null:session.getAttribute("student");
        if(!(value instanceof Student student)){resp.sendRedirect(req.getContextPath()+"/login");return;}
        if(!"admin".equals(student.getRole())){resp.sendError(HttpServletResponse.SC_FORBIDDEN,"Administrator access is required.");return;}
        chain.doFilter(request,response);
    }
}
