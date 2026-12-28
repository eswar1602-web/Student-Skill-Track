package servlet;

import dao.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;

import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final StudentDAO students=new StudentDAO();
    private final CareerRoleDAO roles=new CareerRoleDAO();
    private final SkillDAO skills=new SkillDAO();
    private final ResourceDAO resources=new ResourceDAO();
    private final QuestionDAO questions=new QuestionDAO();
    private final AssessmentDAO assessments=new AssessmentDAO();
    private final ProjectEvidenceDAO evidence=new ProjectEvidenceDAO();
    private final SkillProjectDAO projects=new SkillProjectDAO();

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{load(req);req.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to load admin dashboard.",e);}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{
            String action=clean(req.getParameter("action"));
            switch(action){
                case "student-status" -> students.setActive(positive(req,"studentId"),"true".equals(req.getParameter("active")));
                case "role-save" -> saveRole(req);
                case "role-delete" -> roles.delete(positive(req,"roleId"));
                case "requirement-save" -> saveRequirement(req);
                case "requirement-delete" -> roles.deleteRequirement(positive(req,"roleId"),positive(req,"skillId"));
                case "skill-save" -> saveSkill(req);
                case "skill-delete" -> skills.delete(positive(req,"skillId"));
                case "resource-save" -> saveResource(req);
                case "resource-delete" -> resources.delete(positive(req,"resourceId"));
                case "question-save" -> saveQuestion(req);
                case "question-delete" -> questions.delete(positive(req,"questionId"));
                case "evidence-review" -> reviewEvidence(req);
                case "project-save" -> saveProject(req);
                case "project-delete" -> projects.delete(positive(req,"projectId"));
                default -> throw new IllegalArgumentException("Choose a valid admin action.");
            }
            ServletSupport.alert(req,"Admin changes saved.");ServletSupport.redirect(req,resp,"/admin");
        }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to save admin changes.",e);}
    }

    private void load(HttpServletRequest req)throws SQLException{
        req.setAttribute("students",students.findAllForAdmin());req.setAttribute("roles",roles.findAllForAdmin());req.setAttribute("skills",skills.findAllForAdmin());
        req.setAttribute("resources",resources.findAllForAdmin());req.setAttribute("questions",questions.findAllForAdmin());req.setAttribute("assessments",assessments.findAllForAdmin());
        req.setAttribute("evidence",evidence.findAllForAdmin());req.setAttribute("projects",projects.findAll());
        List<CareerRole> all=roles.findAllForAdmin();int roleId=all.isEmpty()?0:all.get(0).getId();
        try{if(req.getParameter("roleId")!=null)roleId=ServletSupport.wholeNumber(req.getParameter("roleId"));}catch(IllegalArgumentException ignored){}
        if(roleId>0){req.setAttribute("selectedRoleId",roleId);req.setAttribute("requirements",roles.findSkillsForRole(roleId));}
    }

    private void saveRole(HttpServletRequest req)throws SQLException{
        int id=optionalId(req.getParameter("roleId"));String name=clean(req.getParameter("roleName")),description=clean(req.getParameter("roleDescription"));
        if(name.isBlank()||name.length()>100||description.length()>1000)throw new IllegalArgumentException("Enter a role name and keep the description under 1,000 characters.");
        roles.save(new CareerRole(id,name,description));
    }
    private void saveRequirement(HttpServletRequest req)throws SQLException{
        int roleId=positive(req,"roleId"),skillId=positive(req,"skillId"),level=positive(req,"requiredLevel");double weight;
        try{weight=Double.parseDouble(req.getParameter("weight"));}catch(Exception e){throw new IllegalArgumentException("Enter a valid skill weight.");}
        if(roles.findById(roleId).isEmpty()||skills.findById(skillId).isEmpty()||level<1||level>5||weight<0.1||weight>10)throw new IllegalArgumentException("Choose an active role and skill, level 1 to 5, and weight 0.1 to 10.");
        roles.saveRequirement(roleId,skillId,level,weight);
    }
    private void saveSkill(HttpServletRequest req)throws SQLException{
        int id=optionalId(req.getParameter("skillId"));String name=clean(req.getParameter("skillName")),description=clean(req.getParameter("skillDescription"));
        if(name.isBlank()||name.length()>100||description.length()>500)throw new IllegalArgumentException("Enter a skill name and keep its description under 500 characters.");
        Skill skill=new Skill(id,name);skill.setDescription(description);skills.save(skill);
    }
    private void saveResource(HttpServletRequest req)throws SQLException{
        int id=optionalId(req.getParameter("resourceId")),skillId=positive(req,"resourceSkillId");String title=clean(req.getParameter("resourceTitle")),url=clean(req.getParameter("resourceUrl")),type=clean(req.getParameter("resourceType"));
        if(skills.findById(skillId).isEmpty()||title.isBlank()||title.length()>200||type.isBlank()||type.length()>30||!httpsUrl(url)||url.length()>500)throw new IllegalArgumentException("Enter an active skill, resource title, type and a valid HTTPS URL.");
        resources.save(id,skillId,title,url,type);
    }
    private void saveQuestion(HttpServletRequest req)throws SQLException{
        int id=optionalId(req.getParameter("questionId")),skillId=positive(req,"questionSkillId"),correct=positive(req,"correctOption")-1;
        String prompt=clean(req.getParameter("prompt")),explanation=clean(req.getParameter("explanation")),difficulty=clean(req.getParameter("difficulty"));
        String[] options={clean(req.getParameter("option1")),clean(req.getParameter("option2")),clean(req.getParameter("option3")),clean(req.getParameter("option4"))};
        if(skills.findById(skillId).isEmpty()||prompt.length()<10||prompt.length()>1000||explanation.length()>1000||!Set.of("beginner","intermediate","advanced").contains(difficulty)||correct<0||correct>3||Arrays.stream(options).anyMatch(s->s.isBlank()||s.length()>500))throw new IllegalArgumentException("Fill in the question, four options, one correct answer and a valid difficulty.");
        questions.save(id,skillId,prompt,explanation,difficulty,options,correct);
    }
    private void saveProject(HttpServletRequest req)throws SQLException{
        int id=optionalId(req.getParameter("projectId")),skillId=positive(req,"projectSkillId"),days=positive(req,"suggestedDays");String title=clean(req.getParameter("projectTitle")),description=clean(req.getParameter("projectDescription"));
        if(skills.findById(skillId).isEmpty()||title.isBlank()||title.length()>200||description.isBlank()||description.length()>2000||days>365)throw new IllegalArgumentException("Enter an active skill, project title and description, and duration from 1 to 365 days.");
        projects.save(id,skillId,title,description,days);
    }
    private void reviewEvidence(HttpServletRequest req)throws SQLException{
        long id=Long.parseLong(req.getParameter("evidenceId"));String status=clean(req.getParameter("status")),note=clean(req.getParameter("reviewerNote"));Integer level=null;
        if("verified".equals(status)){level=positive(req,"demonstratedLevel");if(level<1||level>5)throw new IllegalArgumentException("Choose a demonstrated level from 1 to 5.");}
        if(note.length()>1000)throw new IllegalArgumentException("Reviewer note must be under 1,000 characters.");
        evidence.review(id,ServletSupport.student(req).getId(),status,note,level);
    }
    private static boolean httpsUrl(String value){try{URI uri=URI.create(value);return "https".equalsIgnoreCase(uri.getScheme())&&uri.getHost()!=null&&uri.getUserInfo()==null;}catch(Exception e){return false;}}
    private static String clean(String value){return value==null?"":value.trim();}
    private static int positive(HttpServletRequest req,String key){int n=ServletSupport.wholeNumber(req.getParameter(key));if(n<1)throw new IllegalArgumentException("Choose a valid item.");return n;}
    private static int optionalId(String value){if(value==null||value.isBlank())return 0;int id=ServletSupport.wholeNumber(value);if(id<0)throw new IllegalArgumentException("Choose a valid item.");return id;}
}
