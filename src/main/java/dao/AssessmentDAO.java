package dao;

import model.Assessment;
import model.Skill;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AssessmentDAO {
    public void create(int studentId, int skillId, int score) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO assessments(student_id,skill_id,score,assessment_type) VALUES(?,?,?,'manual')")) {
            ps.setInt(1,studentId); ps.setInt(2,skillId); ps.setInt(3,score); ps.executeUpdate();
        }
    }

    public List<Assessment> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT a.assessment_id,a.score,a.assessment_date,a.total_questions,a.assessment_type,s.skill_id,s.skill_name FROM assessments a JOIN skills s ON s.skill_id=a.skill_id WHERE a.student_id=? ORDER BY a.assessment_date DESC,a.assessment_id DESC";
        List<Assessment> result = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,studentId); try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
        }
        return result;
    }

    public List<Assessment> findAllForAdmin()throws SQLException{
        String sql="SELECT a.assessment_id,a.score,a.assessment_date,a.total_questions,a.assessment_type,s.skill_id,s.skill_name,st.name student_name FROM assessments a JOIN skills s ON s.skill_id=a.skill_id JOIN students st ON st.student_id=a.student_id ORDER BY a.assessment_date DESC,a.assessment_id DESC LIMIT 200";
        List<Assessment> result=new ArrayList<>();try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){while(rs.next()){Assessment a=map(rs);a.setStudentName(rs.getString("student_name"));result.add(a);}}return result;
    }

    public Assessment submitMcq(int studentId, int skillId, Map<Integer,Integer> answers) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                Map<Integer,Integer> correctOptions = new LinkedHashMap<>();
                try (PreparedStatement ps = c.prepareStatement("SELECT q.question_id,o.option_id FROM assessment_questions q JOIN assessment_options o ON o.question_id=q.question_id AND o.is_correct=1 WHERE q.skill_id=? AND q.is_active=1 ORDER BY q.question_id")) {
                    ps.setInt(1,skillId); try (ResultSet rs = ps.executeQuery()) { while (rs.next()) correctOptions.put(rs.getInt(1),rs.getInt(2)); }
                }
                if (correctOptions.isEmpty()) throw new IllegalArgumentException("There is no active quiz for this skill yet.");
                if (answers.size() != correctOptions.size() || !answers.keySet().equals(correctOptions.keySet())) throw new IllegalArgumentException("Answer every question in the quiz.");
                int correct = 0;
                for (Map.Entry<Integer,Integer> answer : answers.entrySet()) {
                    int qid=answer.getKey(), oid=answer.getValue();
                    try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM assessment_options WHERE option_id=? AND question_id=?")) {
                        ps.setInt(1,oid); ps.setInt(2,qid); try (ResultSet rs=ps.executeQuery()) { if (!rs.next()) throw new IllegalArgumentException("One of the selected answers is invalid."); }
                    }
                    if (correctOptions.get(qid) == oid) correct++;
                }
                int score = service.AssessmentService.scorePercent(correct,correctOptions.size());
                int demonstrated = service.AssessmentService.demonstratedLevel(score);
                long assessmentId;
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO assessments(student_id,skill_id,score,total_questions,assessment_type) VALUES(?,?,?,?,'mcq')",Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1,studentId); ps.setInt(2,skillId); ps.setInt(3,score); ps.setInt(4,correctOptions.size()); ps.executeUpdate();
                    try (ResultSet keys=ps.getGeneratedKeys()) { if (!keys.next()) throw new SQLException("Assessment ID was not returned."); assessmentId=keys.getLong(1); }
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO assessment_answers(assessment_id,question_id,selected_option_id,is_correct) VALUES(?,?,?,?)")) {
                    for (Map.Entry<Integer,Integer> answer : answers.entrySet()) {
                        ps.setLong(1,assessmentId); ps.setInt(2,answer.getKey()); ps.setInt(3,answer.getValue()); ps.setBoolean(4,correctOptions.get(answer.getKey()) == answer.getValue()); ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO student_skills(student_id,skill_id,proficiency,demonstrated_level) VALUES(?,?,1,?) ON DUPLICATE KEY UPDATE demonstrated_level=VALUES(demonstrated_level)")) {
                    ps.setInt(1,studentId); ps.setInt(2,skillId); ps.setInt(3,demonstrated); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO skill_history(student_id,skill_id,level,source) VALUES(?,?,?,'assessment')")) {
                    ps.setInt(1,studentId); ps.setInt(2,skillId); ps.setInt(3,demonstrated); ps.executeUpdate();
                }
                c.commit();
                return new Assessment((int)assessmentId,new Skill(skillId,""),score,java.time.LocalDateTime.now(),correctOptions.size(),"mcq");
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }

    private static Assessment map(ResultSet rs) throws SQLException {
        Timestamp t=rs.getTimestamp("assessment_date");
        return new Assessment(rs.getInt("assessment_id"),new Skill(rs.getInt("skill_id"),rs.getString("skill_name")),rs.getInt("score"),t==null?null:t.toLocalDateTime(),rs.getInt("total_questions"),rs.getString("assessment_type"));
    }
}
