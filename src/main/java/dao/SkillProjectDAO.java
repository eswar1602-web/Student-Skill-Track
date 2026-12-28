package dao;

import model.Skill;
import model.SkillProject;
import util.DBConnection;

import java.sql.*;
import java.util.*;

public class SkillProjectDAO {
    public Map<Integer,List<SkillProject>> findBySkillIds(Collection<Integer> skillIds)throws SQLException{
        Map<Integer,List<SkillProject>> result=new HashMap<>(); if(skillIds.isEmpty())return result;
        List<Integer> ids=List.copyOf(skillIds);String marks=String.join(",",Collections.nCopies(ids.size(),"?"));
        String sql="SELECT p.project_id,p.title,p.description,p.suggested_days,s.skill_id,s.skill_name FROM skill_projects p JOIN skills s ON s.skill_id=p.skill_id WHERE p.is_active=1 AND p.skill_id IN ("+marks+") ORDER BY p.skill_id,p.title";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){for(int i=0;i<ids.size();i++)ps.setInt(i+1,ids.get(i));try(ResultSet rs=ps.executeQuery()){while(rs.next()){int sid=rs.getInt("skill_id");SkillProject p=new SkillProject(rs.getInt("project_id"),new Skill(sid,rs.getString("skill_name")),rs.getString("title"),rs.getString("description"),rs.getInt("suggested_days"));result.computeIfAbsent(sid,k->new ArrayList<>()).add(p);}}}
        return result;
    }
    public List<SkillProject> findAll()throws SQLException{return findBySkillIds(allSkillIds()).values().stream().flatMap(List::stream).toList();}
    private List<Integer> allSkillIds()throws SQLException{List<Integer> ids=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("SELECT skill_id FROM skills");ResultSet rs=ps.executeQuery()){while(rs.next())ids.add(rs.getInt(1));}return ids;}
    public Optional<SkillProject> findById(int id)throws SQLException{String sql="SELECT p.project_id,p.title,p.description,p.suggested_days,s.skill_id,s.skill_name FROM skill_projects p JOIN skills s ON s.skill_id=p.skill_id WHERE p.project_id=? AND p.is_active=1";try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,id);try(ResultSet rs=ps.executeQuery()){return rs.next()?Optional.of(new SkillProject(rs.getInt(1),new Skill(rs.getInt(5),rs.getString(6)),rs.getString(2),rs.getString(3),rs.getInt(4))):Optional.empty();}}}
    public int save(int id,int skillId,String title,String description,int days)throws SQLException{if(id>0){try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE skill_projects SET skill_id=?,title=?,description=?,suggested_days=?,is_active=1 WHERE project_id=?")){ps.setInt(1,skillId);ps.setString(2,title);ps.setString(3,description);ps.setInt(4,days);ps.setInt(5,id);ps.executeUpdate();return id;}}try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO skill_projects(skill_id,title,description,suggested_days) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setInt(1,skillId);ps.setString(2,title);ps.setString(3,description);ps.setInt(4,days);ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())return rs.getInt(1);}}throw new SQLException("Project creation did not return an ID.");}
    public void delete(int id)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE skill_projects SET is_active=0 WHERE project_id=?")){ps.setInt(1,id);ps.executeUpdate();}}
}
