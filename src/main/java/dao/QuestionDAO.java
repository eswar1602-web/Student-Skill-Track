package dao;

import model.AssessmentOption;
import model.AssessmentQuestion;
import model.Skill;
import util.DBConnection;

import java.sql.*;
import java.util.*;

public class QuestionDAO {
    public List<AssessmentQuestion> findActiveBySkill(int skillId) throws SQLException { return find("WHERE q.skill_id=? AND q.is_active=1",skillId,false); }
    public List<AssessmentQuestion> findAllForAdmin() throws SQLException { return find("",null,true); }

    private List<AssessmentQuestion> find(String clause,Integer skillId,boolean showCorrect) throws SQLException {
        String sql="SELECT q.question_id,q.prompt,q.explanation,q.difficulty,q.is_active,s.skill_id,s.skill_name,o.option_id,o.option_text,"+(showCorrect?"o.is_correct":"FALSE AS is_correct")+" FROM assessment_questions q JOIN skills s ON s.skill_id=q.skill_id LEFT JOIN assessment_options o ON o.question_id=q.question_id "+clause+" ORDER BY s.skill_name,q.question_id,o.option_id";
        Map<Integer,AssessmentQuestion> rows=new LinkedHashMap<>(); Map<Integer,List<AssessmentOption>> options=new HashMap<>();
        try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql)){
            if(skillId!=null)ps.setInt(1,skillId);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    int id=rs.getInt("question_id");
                    rows.putIfAbsent(id,new AssessmentQuestion(id,new Skill(rs.getInt("skill_id"),rs.getString("skill_name")),rs.getString("prompt"),rs.getString("explanation"),rs.getString("difficulty"),rs.getBoolean("is_active"),List.of()));
                    int optionId=rs.getInt("option_id");
                    if(!rs.wasNull())options.computeIfAbsent(id,k->new ArrayList<>()).add(new AssessmentOption(optionId,rs.getString("option_text"),rs.getBoolean("is_correct")));
                }
            }
        }
        List<AssessmentQuestion> result=new ArrayList<>();
        for(AssessmentQuestion q:rows.values())result.add(new AssessmentQuestion(q.getId(),q.getSkill(),q.getPrompt(),q.getExplanation(),q.getDifficulty(),q.isActive(),options.getOrDefault(q.getId(),List.of())));
        return result;
    }

    public void save(int id,int skillId,String prompt,String explanation,String difficulty,String[] optionTexts,int correctIndex)throws SQLException{
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                int questionId;
                if(id>0){
                    try(PreparedStatement ps=c.prepareStatement("UPDATE assessment_questions SET is_active=0 WHERE question_id=?")){ps.setInt(1,id);if(ps.executeUpdate()==0)throw new IllegalArgumentException("Question no longer exists.");}
                }
                // Questions are versioned so old assessment answers keep their original options.
                try(PreparedStatement ps=c.prepareStatement("INSERT INTO assessment_questions(skill_id,prompt,explanation,difficulty) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){ps.setInt(1,skillId);ps.setString(2,prompt);ps.setString(3,explanation);ps.setString(4,difficulty);ps.executeUpdate();try(ResultSet rs=ps.getGeneratedKeys()){if(!rs.next())throw new SQLException("Question ID was not returned.");questionId=rs.getInt(1);}}
                try(PreparedStatement ps=c.prepareStatement("INSERT INTO assessment_options(question_id,option_text,is_correct) VALUES(?,?,?)")){
                    for(int i=0;i<optionTexts.length;i++){ps.setInt(1,questionId);ps.setString(2,optionTexts[i]);ps.setBoolean(3,i==correctIndex);ps.addBatch();}ps.executeBatch();
                }
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }

    public void delete(int id)throws SQLException{try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE assessment_questions SET is_active=0 WHERE question_id=?")){ps.setInt(1,id);ps.executeUpdate();}}
}
