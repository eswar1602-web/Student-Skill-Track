package dao;

import util.DBConnection;
import java.sql.*;
import java.util.*;

public class SkillDependencyDAO {
    public Map<Integer,Set<Integer>> findForSkills(Collection<Integer> skillIds)throws SQLException{
        Map<Integer,Set<Integer>> result=new HashMap<>();if(skillIds.isEmpty())return result;
        List<Integer> ids=List.copyOf(skillIds);String marks=String.join(",",Collections.nCopies(ids.size(),"?"));
        String sql="SELECT skill_id,prerequisite_skill_id FROM skill_dependencies WHERE skill_id IN ("+marks+")";
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){for(int i=0;i<ids.size();i++)ps.setInt(i+1,ids.get(i));try(ResultSet rs=ps.executeQuery()){while(rs.next())result.computeIfAbsent(rs.getInt(1),k->new LinkedHashSet<>()).add(rs.getInt(2));}}
        return result;
    }
}
