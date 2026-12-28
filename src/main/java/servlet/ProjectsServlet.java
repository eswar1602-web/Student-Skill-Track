package servlet;

import dao.ProjectEvidenceDAO;
import dao.CareerRoleDAO;
import dao.SkillProjectDAO;
import dao.StudentTaskDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.*;
import service.SkillGapService;
import websocket.LiveEndpoint;

import java.io.IOException;
import java.net.URI;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

@WebServlet("/projects")
public class ProjectsServlet extends HttpServlet {
    private final SkillGapService gaps=new SkillGapService();
    private final CareerRoleDAO roles=new CareerRoleDAO();
    private final SkillProjectDAO projects=new SkillProjectDAO();
    private final StudentTaskDAO tasks=new StudentTaskDAO();
    private final ProjectEvidenceDAO evidence=new ProjectEvidenceDAO();

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        try{
            Student student=ServletSupport.student(req);Integer roleId=ServletSupport.targetRoleId(req);
            if(roleId==null){ServletSupport.alert(req,"Choose a target career first.");ServletSupport.redirect(req,resp,"/career");return;}
            if(roles.findById(roleId).isEmpty()){ServletSupport.alert(req,"Choose an active target career first.");ServletSupport.redirect(req,resp,"/career");return;}
            List<SkillGap> analysis=gaps.analyze(student.getId(),roleId);Set<Integer> missing=new LinkedHashSet<>();for(SkillGap g:analysis)if(g.getGap()>0)missing.add(g.getSkill().getId());
            req.setAttribute("gaps",analysis.stream().filter(g->g.getGap()>0).toList());req.setAttribute("projectOptions",projects.findBySkillIds(missing));
            req.setAttribute("tasks",tasks.findByStudentRole(student.getId(),roleId));req.setAttribute("evidence",evidence.findByStudent(student.getId()));
            req.getRequestDispatcher("/WEB-INF/views/projects.jsp").forward(req,resp);
        }catch(SQLException e){throw new ServletException("Unable to load practical projects.",e);}
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        Student student=ServletSupport.student(req);
        try{
            Integer roleId=ServletSupport.targetRoleId(req);if(roleId==null||roles.findById(roleId).isEmpty()){ServletSupport.redirect(req,resp,"/career");return;}
            String action=req.getParameter("action");
            if("add-task".equals(action)){
                int projectId=ServletSupport.wholeNumber(req.getParameter("projectId"));SkillProject project=projects.findById(projectId).orElseThrow(()->new IllegalArgumentException("Choose an active project."));
                boolean belongs=gaps.analyze(student.getId(),roleId).stream().anyMatch(g->g.getSkill().getId()==project.getSkill().getId()&&g.getGap()>0);
                if(!belongs)throw new IllegalArgumentException("That project is not connected to a current skill gap.");
                String raw=req.getParameter("dueDate");LocalDate due=null;if(raw!=null&&!raw.isBlank()){try{due=LocalDate.parse(raw);}catch(RuntimeException e){throw new IllegalArgumentException("Enter a valid deadline.");}if(due.isBefore(LocalDate.now())||due.isAfter(LocalDate.now().plusYears(1)))throw new IllegalArgumentException("Choose a deadline from today through the next year.");}
                tasks.add(student.getId(),roleId,projectId,due);ServletSupport.alert(req,"Project added to your plan.");
            }else if("complete-task".equals(action)){
                long id=Long.parseLong(req.getParameter("taskId"));tasks.complete(student.getId(),id);ServletSupport.alert(req,"Project marked complete.");
            }else if("submit-evidence".equals(action)){
                int skillId=ServletSupport.wholeNumber(req.getParameter("skillId"));String url=clean(req.getParameter("repositoryUrl"));String note=clean(req.getParameter("note"));
                boolean belongs=gaps.analyze(student.getId(),roleId).stream().anyMatch(g->g.getSkill().getId()==skillId&&g.getGap()>0);
                if(!belongs||!validGitHubRepository(url)||note.length()>1000)throw new IllegalArgumentException("Choose a current skill gap and enter a valid public GitHub repository URL.");
                evidence.submit(student.getId(),roleId,skillId,url,note);LiveEndpoint.announce(student,"submitted project evidence for review.");ServletSupport.alert(req,"Repository submitted for admin review.");
            }else throw new IllegalArgumentException("Choose a valid project action.");
            ServletSupport.redirect(req,resp,"/projects");
        }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());doGet(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to update the project plan.",e);}
    }
    private static String clean(String s){return s==null?"":s.trim();}
    private static boolean validGitHubRepository(String value){
        if(value.length()>500)return false;
        try{URI uri=URI.create(value);String path=uri.getPath();if(!"https".equalsIgnoreCase(uri.getScheme())||!"github.com".equalsIgnoreCase(uri.getHost())||uri.getUserInfo()!=null||uri.getQuery()!=null||uri.getFragment()!=null||path==null)return false;String[] parts=path.split("/");return parts.length>=3&&!parts[1].isBlank()&&!parts[2].isBlank();}catch(IllegalArgumentException e){return false;}
    }
}
