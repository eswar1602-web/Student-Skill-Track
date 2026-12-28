package servlet;

import dao.AssessmentDAO;
import dao.QuestionDAO;
import dao.SkillDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.AssessmentQuestion;
import model.Skill;
import model.Student;
import websocket.LiveEndpoint;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/assessments")
public class AssessmentServlet extends HttpServlet {
    private final SkillDAO skills=new SkillDAO();
    private final AssessmentDAO assessments=new AssessmentDAO();
    private final QuestionDAO questions=new QuestionDAO();

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{
            Student student=ServletSupport.student(req);List<Skill> all=skills.findAll();req.setAttribute("skills",all);req.setAttribute("assessments",assessments.findByStudentId(student.getId()));
            String selected=req.getParameter("skillId");
            if(selected!=null&&!selected.isBlank()){
                int skillId=ServletSupport.wholeNumber(selected);Optional<Skill> skill=skills.findById(skillId);
                if(skill.isEmpty())throw new IllegalArgumentException("Choose a valid skill.");
                List<AssessmentQuestion> quiz=questions.findActiveBySkill(skillId);req.setAttribute("quizSkill",skill.get());req.setAttribute("questions",quiz);
            }
            req.getRequestDispatcher("/WEB-INF/views/assessment.jsp").forward(req,resp);
        }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());req.setAttribute("skills",safeSkills());req.setAttribute("assessments",List.of());req.getRequestDispatcher("/WEB-INF/views/assessment.jsp").forward(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to load assessments.",e);}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws IOException,ServletException{
        Student student=ServletSupport.student(req);
        try{
            int skillId=ServletSupport.wholeNumber(req.getParameter("skillId"));Optional<Skill> skill=skills.findById(skillId);
            if(skill.isEmpty())throw new IllegalArgumentException("Choose a valid skill.");
            if("mcq".equals(req.getParameter("action"))){
                List<AssessmentQuestion> quiz=questions.findActiveBySkill(skillId);Map<Integer,Integer> answers=new LinkedHashMap<>();
                for(AssessmentQuestion question:quiz){String raw=req.getParameter("answer_"+question.getId());if(raw==null)throw new IllegalArgumentException("Answer every question before submitting.");answers.put(question.getId(),ServletSupport.wholeNumber(raw));}
                var result=assessments.submitMcq(student.getId(),skillId,answers);
                LiveEndpoint.announce(student,"completed a "+skill.get().getName()+" skills assessment.");
                ServletSupport.alert(req,"Quiz submitted. Score: "+result.getScore()+"%. Demonstrated level: "+service.AssessmentService.demonstratedLevel(result.getScore())+" of 5.");
            }else{
                int score=ServletSupport.wholeNumber(req.getParameter("score"));if(score<0||score>100)throw new IllegalArgumentException("Score must be from 0 to 100.");
                assessments.create(student.getId(),skillId,score);ServletSupport.alert(req,"Assessment record saved.");
            }
            ServletSupport.redirect(req,resp,"/assessments");
        }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to save assessment.",e);}
    }
    private List<Skill> safeSkills()throws ServletException{try{return skills.findAll();}catch(SQLException e){throw new ServletException(e);}}
}
