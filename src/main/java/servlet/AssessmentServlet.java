package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Skill;
import model.Student;
import websocket.LiveEndpoint;
import java.io.IOException;
import java.util.Optional;
import java.sql.SQLException;

@WebServlet("/assessments")
public class AssessmentServlet extends HttpServlet {
    private final SkillDAO skills=new SkillDAO(); private final AssessmentDAO assessments=new AssessmentDAO();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException { try { Student s=ServletSupport.student(req);req.setAttribute("skills",skills.findAll());req.setAttribute("assessments",assessments.findByStudentId(s.getId()));req.getRequestDispatcher("/WEB-INF/views/assessment.jsp").forward(req,resp); }catch(SQLException e){throw new ServletException("Unable to load assessments.",e);} }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException,ServletException { try { int skillId=ServletSupport.wholeNumber(req.getParameter("skillId"));int score=ServletSupport.wholeNumber(req.getParameter("score"));Optional<Skill> skill=skills.findById(skillId);if(skill.isEmpty()||score<0||score>100)throw new IllegalArgumentException("Choose a valid skill and score from 0 to 100."); Student student=ServletSupport.student(req);assessments.create(student.getId(),skillId,score);LiveEndpoint.announce(student,"completed a "+skill.get().getName()+" assessment.");ServletSupport.alert(req,"Assessment saved.");ServletSupport.redirect(req,resp,"/assessments"); }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}catch(SQLException e){throw new ServletException("Unable to save assessment.",e);} }
}
