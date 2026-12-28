package dao;

import model.Skill;
import model.SkillProject;
import model.StudentTask;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentTaskDAO {
    public List<StudentTask> findByStudentRole(int studentId,int roleId)throws SQLException{
        String sql="SELECT t.task_id,t.due_date,t.completed_at,p.project_id,p.title,p.description,p.suggested_days,s.skill_id,s.skill_name FROM student_tasks t JOIN skill_projects p ON p.project_id=t.project_id JOIN skills s ON s.skill_id=p.skill_id WHERE t.student_id=? AND t.role_id=? ORDER BY t.completed_at IS NOT NULL,t.due_date,t.task_id";
        List<StudentTask> result=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,studentId);ps.setInt(2,roleId);try(ResultSet rs=ps.executeQuery()){while(rs.next()){Date due=rs.getDate("due_date");Timestamp done=rs.getTimestamp("completed_at");Skill skill=new Skill(rs.getInt("skill_id"),rs.getString("skill_name"));SkillProject project=new SkillProject(rs.getInt("project_id"),skill,rs.getString("title"),rs.getString("description"),rs.getInt("suggested_days"));result.add(new StudentTask(rs.getLong("task_id"),project,due==null?null:due.toLocalDate(),done==null?null:done.toLocalDateTime()));}}}return result;
    }
    public void add(int studentId,int roleId,int projectId,LocalDate dueDate)throws SQLException{
        String sql="INSERT INTO student_tasks(student_id,role_id,project_id,due_date) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE due_date=VALUES(due_date)";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,studentId);ps.setInt(2,roleId);ps.setInt(3,projectId);if(dueDate==null)ps.setNull(4,Types.DATE);else ps.setDate(4,Date.valueOf(dueDate));ps.executeUpdate();}
    }
    public void complete(int studentId,long taskId)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE student_tasks SET completed_at=COALESCE(completed_at,CURRENT_TIMESTAMP) WHERE task_id=? AND student_id=?")){ps.setLong(1,taskId);ps.setInt(2,studentId);if(ps.executeUpdate()!=1)throw new IllegalArgumentException("That task is not part of your plan.");}}
    public long countIncomplete(int studentId)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM student_tasks WHERE student_id=? AND completed_at IS NULL")){ps.setInt(1,studentId);try(ResultSet rs=ps.executeQuery()){rs.next();return rs.getLong(1);}}}
}
