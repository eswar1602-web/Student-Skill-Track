package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;
import service.RoadmapService;
import service.SkillGapService;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private final StudentSkillDAO studentSkills = new StudentSkillDAO(); private final CareerRoleDAO roles = new CareerRoleDAO(); private final SkillGapService gaps = new SkillGapService(); private final RoadmapService roadmap = new RoadmapService(); private final StudentTaskDAO tasks = new StudentTaskDAO(); private final ProjectEvidenceDAO evidence = new ProjectEvidenceDAO(); private final ReadinessHistoryDAO readiness = new ReadinessHistoryDAO();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Student student = ServletSupport.student(req); req.setAttribute("skills", studentSkills.findByStudentId(student.getId()));
            Integer roleId = ServletSupport.targetRoleId(req);
            if (roleId != null) { Optional<CareerRole> role=roles.findById(roleId); if (role.isPresent()) { List<SkillGap> analysis=gaps.analyze(student.getId(), roleId);int readinessPercent=gaps.matchPercentage(analysis);readiness.recordIfChanged(student.getId(),roleId,readinessPercent);req.setAttribute("readinessHistory",readiness.findByStudentRole(student.getId(),roleId));req.setAttribute("targetRole", role.get()); req.setAttribute("matchPercentage", readinessPercent); req.setAttribute("majorGaps", analysis.stream().filter(g -> g.getGap()>0).limit(3).toList());
                List<RoadmapItem> steps = roadmap.forStudent(student.getId(), roleId); req.setAttribute("milestoneTotal", steps.size()); req.setAttribute("milestonesDone", RoadmapService.completedCount(steps));
                List<StudentTask> studentTasks=tasks.findByStudentRole(student.getId(),roleId);req.setAttribute("taskTotal",studentTasks.size());req.setAttribute("taskDone",studentTasks.stream().filter(StudentTask::isCompleted).count());
                List<ProjectEvidence> reviews=evidence.findByStudent(student.getId());req.setAttribute("evidencePending",reviews.stream().filter(e->"pending".equals(e.getStatus())).count());req.setAttribute("evidenceVerified",reviews.stream().filter(e->"verified".equals(e.getStatus())).count()); } }
            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
        } catch (SQLException e) { throw new ServletException("Unable to load dashboard.", e); }
    }
}
