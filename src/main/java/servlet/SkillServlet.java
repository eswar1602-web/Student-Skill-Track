package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Student;
import websocket.LiveEndpoint;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/skills")
public class SkillServlet extends HttpServlet {
    private final SkillDAO skills = new SkillDAO(); private final StudentSkillDAO studentSkills = new StudentSkillDAO();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException { try { Student s=ServletSupport.student(req); req.setAttribute("allSkills",skills.findAll()); req.setAttribute("studentSkills",studentSkills.findByStudentId(s.getId())); req.getRequestDispatcher("/WEB-INF/views/skills.jsp").forward(req,resp); } catch(SQLException e){throw new ServletException("Unable to load skills.",e);} }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try { int skillId=ServletSupport.wholeNumber(req.getParameter("skillId")); Student student=ServletSupport.student(req); if(skills.findById(skillId).isEmpty()) throw new IllegalArgumentException("Unknown skill."); String action=req.getParameter("action"); if("remove".equals(action)) studentSkills.delete(student.getId(),skillId); else { int level=ServletSupport.wholeNumber(req.getParameter("proficiency")); if(level<1||level>5) throw new IllegalArgumentException("Proficiency must be from 1 to 5."); studentSkills.save(student.getId(),skillId,level); } LiveEndpoint.announce(student,"updated their skills."); ServletSupport.alert(req,"Skills updated."); ServletSupport.redirect(req,resp,"/skills"); }
        catch (IllegalArgumentException e) { req.setAttribute("error",e.getMessage()); doGet(req,resp); } catch(SQLException e){throw new ServletException("Unable to update skill.",e);}
    }
}
