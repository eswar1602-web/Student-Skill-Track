package servlet;

import dao.CareerRoleDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;
import service.SkillGapService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/skill-gap")
public class SkillGapServlet extends HttpServlet {
    private final CareerRoleDAO roles=new CareerRoleDAO(); private final SkillGapService gapService=new SkillGapService();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException { try { Integer roleId=ServletSupport.selectedRoleId(req.getSession()); if(roleId==null){ServletSupport.alert(req,"Choose a target career first.");ServletSupport.redirect(req,resp,"/career");return;} Optional<CareerRole> role=roles.findById(roleId); if(role.isEmpty()){ServletSupport.alert(req,"Your selected career is no longer available.");ServletSupport.redirect(req,resp,"/career");return;} List<SkillGap> gaps=gapService.analyze(ServletSupport.student(req).getId(),roleId); req.setAttribute("targetRole",role.get());req.setAttribute("gaps",gaps);req.setAttribute("matchPercentage",gapService.matchPercentage(gaps));req.getRequestDispatcher("/WEB-INF/views/skillgap.jsp").forward(req,resp); }catch(SQLException e){throw new ServletException("Unable to analyze skill gaps.",e);} }
}
