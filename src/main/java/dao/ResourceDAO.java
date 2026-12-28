package dao;

import model.Resource;
import util.DBConnection;
import java.sql.*;
import java.util.*;

public class ResourceDAO {
    public List<Resource> findAll() throws SQLException {
        List<Resource> result=new ArrayList<>();
        String sql="SELECT id,skill_id,title,url,type FROM resources WHERE is_active=1 ORDER BY skill_id,title";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){
            while(rs.next())result.add(new Resource(rs.getInt("id"),rs.getInt("skill_id"),rs.getString("title"),rs.getString("url"),rs.getString("type")));
        }
        return result;
    }
    public List<Resource> findAllForAdmin()throws SQLException{
        List<Resource> result=new ArrayList<>();String sql="SELECT id,skill_id,title,url,type FROM resources ORDER BY is_active DESC,skill_id,title";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){while(rs.next())result.add(new Resource(rs.getInt("id"),rs.getInt("skill_id"),rs.getString("title"),rs.getString("url"),rs.getString("type")));}return result;
    }

    public int save(int id,int skillId,String title,String url,String type)throws SQLException{
        if(id>0){try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE resources SET skill_id=?,title=?,url=?,type=?,is_active=1 WHERE id=?")){ps.setInt(1,skillId);ps.setString(2,title);ps.setString(3,url);ps.setString(4,type);ps.setInt(5,id);ps.executeUpdate();return id;}}
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO resources(skill_id,title,url,type) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setInt(1,skillId);ps.setString(2,title);ps.setString(3,url);ps.setString(4,type);ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(rs.next())return rs.getInt(1);}}
        throw new SQLException("Resource creation did not return an ID.");
    }

    public void delete(int id)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE resources SET is_active=0 WHERE id=?")){ps.setInt(1,id);ps.executeUpdate();}}
    /** Resources for the given skills, grouped by skill id. Skills without resources are absent from the map. */
    public Map<Integer, List<Resource>> findBySkillIds(Collection<Integer> skillIds) throws SQLException {
        Map<Integer, List<Resource>> bySkill = new HashMap<>();
        if (skillIds.isEmpty()) return bySkill;
        List<Integer> ids = List.copyOf(skillIds);
        // One "?" per id; the values themselves are bound below.
        String placeholders = String.join(", ", Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT id, skill_id, title, url, type FROM resources WHERE is_active=1 AND skill_id IN (" + placeholders + ") ORDER BY skill_id, id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) ps.setInt(i + 1, ids.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resource r = new Resource(rs.getInt("id"), rs.getInt("skill_id"), rs.getString("title"), rs.getString("url"), rs.getString("type"));
                    bySkill.computeIfAbsent(r.getSkillId(), k -> new ArrayList<>()).add(r);
                }
            }
        }
        return bySkill;
    }
}
