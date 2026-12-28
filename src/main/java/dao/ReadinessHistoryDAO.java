package dao;

import model.ReadinessEntry;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReadinessHistoryDAO {
    public void recordIfChanged(int studentId,int roleId,int percentage)throws SQLException{
        try(Connection c=DBConnection.getConnection()){
            Integer latest=null;
            try(PreparedStatement ps=c.prepareStatement("SELECT percentage FROM readiness_history WHERE student_id=? AND role_id=? ORDER BY recorded_at DESC,readiness_id DESC LIMIT 1")){ps.setInt(1,studentId);ps.setInt(2,roleId);try(ResultSet rs=ps.executeQuery()){if(rs.next())latest=rs.getInt(1);}}
            if(latest==null||latest!=percentage)try(PreparedStatement ps=c.prepareStatement("INSERT INTO readiness_history(student_id,role_id,percentage) VALUES(?,?,?)")){ps.setInt(1,studentId);ps.setInt(2,roleId);ps.setInt(3,percentage);ps.executeUpdate();}
        }
    }
    public List<ReadinessEntry> findByStudentRole(int studentId,int roleId)throws SQLException{
        String sql="SELECT h.role_id,r.role_name,h.percentage,h.recorded_at FROM readiness_history h JOIN career_roles r ON r.role_id=h.role_id WHERE h.student_id=? AND h.role_id=? ORDER BY h.recorded_at,h.readiness_id";
        List<ReadinessEntry> result=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){ps.setInt(1,studentId);ps.setInt(2,roleId);try(ResultSet rs=ps.executeQuery()){while(rs.next()){Timestamp t=rs.getTimestamp("recorded_at");result.add(new ReadinessEntry(rs.getInt("role_id"),rs.getString("role_name"),rs.getInt("percentage"),t.toLocalDateTime()));}}}return result;
    }
}
