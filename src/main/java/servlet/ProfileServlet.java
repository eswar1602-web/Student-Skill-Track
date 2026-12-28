package servlet;

import dao.StudentDAO;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.Student;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final StudentDAO students=new StudentDAO();
    @Override protected void doGet(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        req.setAttribute("profile",ServletSupport.student(req));req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req,resp);
    }
    @Override protected void doPost(HttpServletRequest req,HttpServletResponse resp)throws ServletException,IOException{
        Student student=ServletSupport.student(req);
        String name=clean(req.getParameter("name")),education=clean(req.getParameter("education")),interests=clean(req.getParameter("interests")),goals=clean(req.getParameter("careerGoals"));
        try{
            if(name.isBlank()||name.length()>100||education.length()>160||interests.length()>4000||goals.length()>4000)throw new IllegalArgumentException("Enter a name and keep the profile fields within their length limits.");
            students.updateProfile(student.getId(),name,education,interests,goals);
            student.setName(name);student.setEducation(education);student.setInterests(interests);student.setCareerGoals(goals);
            ServletSupport.alert(req,"Profile saved.");ServletSupport.redirect(req,resp,"/profile");
        }catch(IllegalArgumentException e){req.setAttribute("error",e.getMessage());student.setName(name);student.setEducation(education);student.setInterests(interests);student.setCareerGoals(goals);doGet(req,resp);}
        catch(SQLException e){throw new ServletException("Unable to save profile.",e);}
    }
    private static String clean(String value){return value==null?"":value.trim();}
}
