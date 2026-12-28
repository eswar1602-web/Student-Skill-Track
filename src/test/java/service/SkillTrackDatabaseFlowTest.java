package service;

import dao.*;
import model.*;
import org.junit.jupiter.api.Test;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Opt-in database flow test. Set SKILLTRACK_INTEGRATION_TESTS=1 to use a configured test database. */
class SkillTrackDatabaseFlowTest {
    @Test void studentCareerAssessmentProjectAndAdminCrudFlow() throws Exception {
        assumeTrue("1".equals(System.getProperty("skilltrack.integration"))
                        && (System.getenv("SKILLTRACK_DB_URL") != null
                        || SkillTrackDatabaseFlowTest.class.getClassLoader().getResource("db.properties") != null),
                "set SKILLTRACK_INTEGRATION_TESTS=1 and SKILLTRACK_DB_URL/USER/PASSWORD to run against MySQL");
        String marker="codex-"+UUID.randomUUID();
        int skillId=0,roleId=0,studentId=0;
        try {
            SkillDAO skills=new SkillDAO(); CareerRoleDAO roles=new CareerRoleDAO(); ResourceDAO resources=new ResourceDAO();
            QuestionDAO questions=new QuestionDAO(); SkillProjectDAO projects=new SkillProjectDAO();
            Skill skill=new Skill(0,marker+" skill");skill.setDescription("temporary integration skill");skillId=skills.save(skill);
            skill.setId(skillId);skill.setName(marker+" renamed skill");skills.save(skill);
            assertEquals(skill.getName(),skills.findById(skillId).orElseThrow().getName());

            CareerRole role=new CareerRole(0,marker+" role","temporary integration role");roleId=roles.save(role);
            roles.saveRequirement(roleId,skillId,4,2.0);
            assertEquals(2.0,roles.findSkillsForRole(roleId).get(0).getWeight());

            int resourceId=resources.save(0,skillId,"Temporary guide","https://example.org/skilltrack-test","guide");
            assertTrue(resources.findBySkillIds(List.of(skillId)).get(skillId).stream().anyMatch(r->r.getId()==resourceId));
            resources.delete(resourceId);
            assertTrue(resources.findBySkillIds(List.of(skillId)).getOrDefault(skillId,List.of()).isEmpty());

            questions.save(0,skillId,"Which option is correct for this test?","A test explanation.","beginner",new String[]{"Alpha","Beta","Gamma","Delta"},2);
            AssessmentQuestion first=questions.findActiveBySkill(skillId).get(0);
            assertEquals(4,first.getOptions().size());
            questions.save(first.getId(),skillId,"Updated question version for this test?","Updated explanation.","intermediate",new String[]{"One","Two","Three","Four"},0);
            List<AssessmentQuestion> activeQuestions=questions.findActiveBySkill(skillId);
            assertEquals(1,activeQuestions.size());assertTrue(activeQuestions.get(0).getPrompt().startsWith("Updated question"));

            int projectId=projects.save(0,skillId,"Temporary assignment","Implement and test one small skill example.",5);
            assertTrue(projects.findBySkillIds(List.of(skillId)).get(skillId).stream().anyMatch(p->p.getId()==projectId));

            String email=marker+"@example.test";String password="SkillTrack-test-Password-7";
            Student student=new AuthenticationService().register("SkillTrack Test",email,password);studentId=student.getId();
            assertEquals("student",student.getRole());
            assertTrue(new AuthenticationService().authenticate(email,password).isPresent());
            StudentDAO students=new StudentDAO();students.updateProfile(studentId,"Updated Test Student","B.Tech Computer Science","data and software","build dependable services");
            Student stored=students.findById(studentId).orElseThrow();assertEquals("B.Tech Computer Science",stored.getEducation());
            new TargetRoleDAO().save(studentId,roleId);assertEquals(roleId,new TargetRoleDAO().findRoleId(studentId).orElseThrow());

            StudentSkillDAO studentSkills=new StudentSkillDAO();studentSkills.save(studentId,skillId,3);
            assertEquals(3,studentSkills.findByStudentId(studentId).get(0).getProficiency());
            List<AssessmentQuestion> quiz=questions.findActiveBySkill(skillId);Map<Integer,Integer> answers=new LinkedHashMap<>();
            for(AssessmentQuestion question:quiz)answers.put(question.getId(),question.getOptions().get(0).getId());
            Assessment result=new AssessmentDAO().submitMcq(studentId,skillId,answers);
            assertEquals(100,result.getScore());assertEquals(5,studentSkills.findByStudentId(studentId).get(0).getDemonstratedLevel());
            assertEquals("mcq",new AssessmentDAO().findByStudentId(studentId).get(0).getType());

            SkillGapService gapService=new SkillGapService();List<SkillGap> gap=gapService.analyze(studentId,roleId);
            assertEquals(100,gapService.matchPercentage(gap));
            ReadinessHistoryDAO readiness=new ReadinessHistoryDAO();readiness.recordIfChanged(studentId,roleId,100);
            assertEquals(1,readiness.findByStudentRole(studentId,roleId).size());
            RoadmapService roadmap=new RoadmapService();assertTrue(roadmap.forStudent(studentId,roleId).isEmpty());

            StudentTaskDAO tasks=new StudentTaskDAO();tasks.add(studentId,roleId,projectId,LocalDate.now().plusDays(5));
            assertEquals(1,tasks.countIncomplete(studentId));long taskId=tasks.findByStudentRole(studentId,roleId).get(0).getId();tasks.complete(studentId,taskId);assertEquals(0,tasks.countIncomplete(studentId));

            ProjectEvidenceDAO evidence=new ProjectEvidenceDAO();evidence.submit(studentId,roleId,skillId,"https://github.com/example/skilltrack-test","Integration evidence");
            try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE students SET role='admin' WHERE student_id=?")){ps.setInt(1,studentId);ps.executeUpdate();}
            ProjectEvidence submitted=evidence.findByStudent(studentId).get(0);evidence.review(submitted.getId(),studentId,"verified","Reviewed integration evidence",4);
            assertEquals("verified",evidence.findByStudent(studentId).get(0).getStatus());
            try(Connection c=DBConnection.getConnection();PreparedStatement ps=c.prepareStatement("UPDATE students SET role='student' WHERE student_id=?")){ps.setInt(1,studentId);ps.executeUpdate();}

            students.setActive(studentId,false);assertTrue(new AuthenticationService().authenticate(email,password).isEmpty());students.setActive(studentId,true);
            questions.delete(activeQuestions.get(0).getId());projects.delete(projectId);roles.delete(roleId);
            assertTrue(roles.findById(roleId).isEmpty());
        } finally {
            cleanup(studentId,roleId,skillId);
        }
    }

    private static void cleanup(int studentId,int roleId,int skillId)throws SQLException{
        if(studentId==0&&roleId==0&&skillId==0)return;
        try(Connection c=DBConnection.getConnection()){
            c.setAutoCommit(false);
            try{
                if(studentId>0){
                    delete(c,"DELETE FROM assessment_answers WHERE assessment_id IN (SELECT assessment_id FROM assessments WHERE student_id=?)",studentId);
                    delete(c,"DELETE FROM project_evidence WHERE student_id=?",studentId);delete(c,"DELETE FROM student_tasks WHERE student_id=?",studentId);
                    delete(c,"DELETE FROM readiness_history WHERE student_id=?",studentId);delete(c,"DELETE FROM student_milestones WHERE student_id=?",studentId);
                    delete(c,"DELETE FROM student_target_role WHERE student_id=?",studentId);delete(c,"DELETE FROM skill_history WHERE student_id=?",studentId);
                    delete(c,"DELETE FROM assessments WHERE student_id=?",studentId);delete(c,"DELETE FROM student_skills WHERE student_id=?",studentId);
                    delete(c,"DELETE FROM students WHERE student_id=?",studentId);
                }
                if(roleId>0){delete(c,"DELETE FROM student_target_role WHERE role_id=?",roleId);delete(c,"DELETE FROM role_skills WHERE role_id=?",roleId);delete(c,"DELETE FROM career_roles WHERE role_id=?",roleId);}
                if(skillId>0){delete(c,"DELETE FROM role_skills WHERE skill_id=?",skillId);delete(c,"DELETE FROM skill_dependencies WHERE skill_id=? OR prerequisite_skill_id=?",skillId,skillId);delete(c,"DELETE FROM resources WHERE skill_id=?",skillId);delete(c,"DELETE FROM assessment_questions WHERE skill_id=?",skillId);delete(c,"DELETE FROM skill_projects WHERE skill_id=?",skillId);delete(c,"DELETE FROM skills WHERE skill_id=?",skillId);}
                c.commit();
            }catch(SQLException|RuntimeException e){c.rollback();throw e;}
        }
    }
    private static void delete(Connection c,String sql,int... values)throws SQLException{try(PreparedStatement ps=c.prepareStatement(sql)){for(int i=0;i<values.length;i++)ps.setInt(i+1,values[i]);ps.executeUpdate();}}
}
