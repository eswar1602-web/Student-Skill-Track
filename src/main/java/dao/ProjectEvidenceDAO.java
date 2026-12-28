package dao;

import model.ProjectEvidence;
import model.Skill;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProjectEvidenceDAO {
    public void submit(int studentId,int roleId,int skillId,String url,String note)throws SQLException{
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("INSERT INTO project_evidence(student_id,role_id,skill_id,repository_url,note) VALUES(?,?,?,?,?)")){ps.setInt(1,studentId);ps.setInt(2,roleId);ps.setInt(3,skillId);ps.setString(4,url);ps.setString(5,note);ps.executeUpdate();}
    }
    public List<ProjectEvidence> findByStudent(int studentId)throws SQLException{return query("WHERE e.student_id=?",studentId);}
    public List<ProjectEvidence> findAllForAdmin()throws SQLException{return query("",null);}
    private List<ProjectEvidence> query(String where,Integer studentId)throws SQLException{
        String sql="SELECT e.evidence_id,e.repository_url,e.note,e.status,e.reviewer_note,e.submitted_at,st.name student_name,r.role_name,s.skill_id,s.skill_name FROM project_evidence e JOIN students st ON st.student_id=e.student_id JOIN career_roles r ON r.role_id=e.role_id JOIN skills s ON s.skill_id=e.skill_id "+where+" ORDER BY FIELD(e.status,'pending','verified','rejected'),e.submitted_at DESC";
        List<ProjectEvidence> result=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){if(studentId!=null)ps.setInt(1,studentId);try(ResultSet rs=ps.executeQuery()){while(rs.next()){Timestamp t=rs.getTimestamp("submitted_at");result.add(new ProjectEvidence(rs.getLong("evidence_id"),rs.getString("student_name"),rs.getString("role_name"),new Skill(rs.getInt("skill_id"),rs.getString("skill_name")),rs.getString("repository_url"),rs.getString("note"),rs.getString("status"),rs.getString("reviewer_note"),t.toLocalDateTime()));}}}return result;
    }
    public void review(long id,int reviewerId,String status,String note,Integer demonstratedLevel)throws SQLException{
        if(!List.of("verified","rejected").contains(status))throw new IllegalArgumentException("Choose verified or rejected.");
        if(demonstratedLevel!=null&&(demonstratedLevel<1||demonstratedLevel>5))throw new IllegalArgumentException("Demonstrated level must be from 1 to 5.");
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                int studentId,skillId;
                try(PreparedStatement ps=c.prepareStatement("SELECT student_id,skill_id FROM project_evidence WHERE evidence_id=? FOR UPDATE")){ps.setLong(1,id);try(ResultSet rs=ps.executeQuery()){if(!rs.next())throw new IllegalArgumentException("Evidence was not found.");studentId=rs.getInt(1);skillId=rs.getInt(2);}}
                try(PreparedStatement ps=c.prepareStatement("UPDATE project_evidence SET status=?,reviewer_note=?,reviewed_by=?,reviewed_at=CURRENT_TIMESTAMP WHERE evidence_id=?")){ps.setString(1,status);ps.setString(2,note);ps.setInt(3,reviewerId);ps.setLong(4,id);ps.executeUpdate();}
                if("verified".equals(status)&&demonstratedLevel!=null){
                    try(PreparedStatement ps=c.prepareStatement("INSERT INTO student_skills(student_id,skill_id,proficiency,demonstrated_level) VALUES(?,?,1,?) ON DUPLICATE KEY UPDATE demonstrated_level=GREATEST(COALESCE(demonstrated_level,0),VALUES(demonstrated_level))")){ps.setInt(1,studentId);ps.setInt(2,skillId);ps.setInt(3,demonstratedLevel);ps.executeUpdate();}
                    try(PreparedStatement ps=c.prepareStatement("INSERT INTO skill_history(student_id,skill_id,level,source) VALUES(?,?,?,'assessment')")){ps.setInt(1,studentId);ps.setInt(2,skillId);ps.setInt(3,demonstratedLevel);ps.executeUpdate();}
                }
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
}
