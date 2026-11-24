package servlet;

import dao.CareerRoleDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/career")
public class CareerServlet extends HttpServlet {
    private final CareerRoleDAO roles = new CareerRoleDAO();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException { try { req.setAttribute("roles",roles.findAll()); req.setAttribute("targetRoleId",ServletSupport.selectedRoleId(req.getSession())); req.getRequestDispatcher("/WEB-INF/views/career.jsp").forward(req,resp); }catch(SQLException e){throw new ServletException("Unable to load careers.",e);} }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException,ServletException { try { int roleId=ServletSupport.wholeNumber(req.getParameter("roleId")); if(roles.findById(roleId).isEmpty()) throw new IllegalArgumentException("Unknown career role."); req.getSession().setAttribute("targetRoleId",roleId); ServletSupport.alert(req,"Target career updated."); ServletSupport.redirect(req,resp,"/dashboard"); } catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);} catch(SQLException e){throw new ServletException("Unable to select career.",e);} }
}
