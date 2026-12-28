package servlet;

import dao.SkillHistoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.SkillHistoryEntry;
import util.Json;
import java.io.IOException;
import java.sql.SQLException;
import java.time.ZoneId;
import java.util.*;

/**
 * JSON feed for the dashboard chart: the signed-in student's skill_history grouped by skill.
 * {"skills":[{"id":1,"name":"Java","points":[{"t":1732500000000,"level":3}, ...]}, ...]}
 * "t" is epoch milliseconds; points are oldest first. Every string goes through Json.string.
 */
@WebServlet("/dashboard/data")
public class DashboardDataServlet extends HttpServlet {
    private final SkillHistoryDAO history = new SkillHistoryDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<SkillHistoryEntry> entries;
        try { entries = history.findByStudentId(ServletSupport.student(req).getId()); }
        catch (SQLException e) { throw new ServletException("Unable to load skill history.", e); }

        Map<Integer, List<SkillHistoryEntry>> bySkill = new LinkedHashMap<>();
        for (SkillHistoryEntry e : entries) bySkill.computeIfAbsent(e.getSkill().getId(), k -> new ArrayList<>()).add(e);

        ZoneId zone = ZoneId.systemDefault(); // timestamps come back from JDBC in the JVM's zone
        StringBuilder json = new StringBuilder("{\"skills\":[");
        boolean firstSkill = true;
        for (List<SkillHistoryEntry> points : bySkill.values()) {
            if (!firstSkill) json.append(',');
            firstSkill = false;
            json.append("{\"id\":").append(points.get(0).getSkill().getId())
                .append(",\"name\":").append(Json.string(points.get(0).getSkill().getName()))
                .append(",\"points\":[");
            for (int i = 0; i < points.size(); i++) {
                if (i > 0) json.append(',');
                SkillHistoryEntry p = points.get(i);
                json.append("{\"t\":").append(p.getRecordedAt().atZone(zone).toInstant().toEpochMilli())
                    .append(",\"level\":").append(p.getLevel()).append('}');
            }
            json.append("]}");
        }
        json.append("],\"readiness\":[");
        Integer roleId;
        try{roleId=ServletSupport.targetRoleId(req);}catch(SQLException e){throw new ServletException("Unable to load target career.",e);}
        if(roleId!=null){
            List<model.ReadinessEntry> snapshots;
            try{snapshots=new dao.ReadinessHistoryDAO().findByStudentRole(ServletSupport.student(req).getId(),roleId);}catch(SQLException e){throw new ServletException("Unable to load readiness history.",e);}
            for(int i=0;i<snapshots.size();i++){if(i>0)json.append(',');model.ReadinessEntry point=snapshots.get(i);json.append("{\"t\":").append(point.getRecordedAt().atZone(zone).toInstant().toEpochMilli()).append(",\"percentage\":").append(point.getPercentage()).append('}');}
        }
        json.append("]}");

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.getWriter().write(json.toString());
    }
}
