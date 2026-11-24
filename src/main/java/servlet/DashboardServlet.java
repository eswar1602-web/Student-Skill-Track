package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;
import service.SkillGapService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final StudentSkillDAO studentSkills = new StudentSkillDAO(); private final CareerRoleDAO roles = new CareerRoleDAO(); private final SkillGapService gaps = new SkillGapService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Student student = ServletSupport.student(req); req.setAttribute("skills", studentSkills.findByStudentId(student.getId()));
            Integer roleId = ServletSupport.selectedRoleId(req.getSession());
            if (roleId != null) { Optional<CareerRole> role=roles.findById(roleId); if (role.isPresent()) { List<SkillGap> analysis=gaps.analyze(student.getId(), roleId); req.setAttribute("targetRole", role.get()); req.setAttribute("matchPercentage", gaps.matchPercentage(analysis)); req.setAttribute("majorGaps", analysis.stream().filter(g -> g.getGap()>0).limit(3).toList()); } }
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException("Unable to load dashboard.", e); }
    }
}
