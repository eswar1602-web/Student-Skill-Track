package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;
import service.RoadmapService;
import websocket.LiveEndpoint;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/roadmap")
public class RoadmapServlet extends HttpServlet {
    private final CareerRoleDAO roles = new CareerRoleDAO();
    private final MilestoneDAO milestones = new MilestoneDAO();
    private final RoadmapService roadmap = new RoadmapService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Optional<CareerRole> role = targetRole(req, resp);
            if (role.isEmpty()) return;
            List<RoadmapItem> items = roadmap.forStudent(ServletSupport.student(req).getId(), role.get().getId());
            req.setAttribute("targetRole", role.get());
            req.setAttribute("items", items);
            req.setAttribute("completedCount", RoadmapService.completedCount(items));
            req.getRequestDispatcher("/WEB-INF/views/roadmap.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException("Unable to load roadmap.", e); }
    }

    /** "Mark complete" for one roadmap step. CsrfFilter has already checked the token. */
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Optional<CareerRole> role = targetRole(req, resp);
            if (role.isEmpty()) return;
            Student student = ServletSupport.student(req);
            int skillId = ServletSupport.wholeNumber(req.getParameter("skillId"));
            // Only skills that are actually on this student's roadmap can be completed.
            RoadmapItem item = roadmap.forStudent(student.getId(), role.get().getId()).stream()
                    .filter(i -> i.getSkill().getId() == skillId).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("That skill is not on your roadmap."));
            if (item.isCompleted()) {
                ServletSupport.alert(req, item.getSkill().getName() + " is already marked complete.");
            } else {
                milestones.markComplete(student.getId(), skillId);
                LiveEndpoint.announce(student, "completed their " + item.getSkill().getName() + " milestone.");
                ServletSupport.alert(req, item.getSkill().getName() + " milestone marked complete.");
            }
            ServletSupport.redirect(req, resp, "/roadmap");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage()); doGet(req, resp);
        } catch (SQLException e) { throw new ServletException("Unable to update milestone.", e); }
    }

    /** The student's target role, or empty after redirecting them to choose one. */
    private Optional<CareerRole> targetRole(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        Integer roleId = ServletSupport.targetRoleId(req);
        if (roleId == null) { ServletSupport.alert(req, "Choose a target career first."); ServletSupport.redirect(req, resp, "/career"); return Optional.empty(); }
        Optional<CareerRole> role = roles.findById(roleId);
        if (role.isEmpty()) { ServletSupport.alert(req, "Your selected career is no longer available."); ServletSupport.redirect(req, resp, "/career"); }
        return role;
    }
}
