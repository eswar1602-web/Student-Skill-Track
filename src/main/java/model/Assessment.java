package model;

import java.time.LocalDateTime;

public class Assessment {
    private int id;
    private Skill skill;
    private int score;
    private LocalDateTime assessmentDate;
    private int totalQuestions;
    private String type = "manual";
    private String studentName = "";
    public Assessment() { }
    public Assessment(int id, Skill skill, int score, LocalDateTime assessmentDate) { this.id=id; this.skill=skill; this.score=score; this.assessmentDate=assessmentDate; }
    public Assessment(int id, Skill skill, int score, LocalDateTime assessmentDate, int totalQuestions, String type) { this(id, skill, score, assessmentDate); this.totalQuestions=totalQuestions; this.type=type; }
    public int getId() { return id; } public void setId(int id) { this.id=id; }
    public Skill getSkill() { return skill; } public void setSkill(Skill skill) { this.skill=skill; }
    public int getScore() { return score; } public void setScore(int score) { this.score=score; }
    public LocalDateTime getAssessmentDate() { return assessmentDate; } public void setAssessmentDate(LocalDateTime assessmentDate) { this.assessmentDate=assessmentDate; }
    public int getTotalQuestions() { return totalQuestions; } public void setTotalQuestions(int totalQuestions) { this.totalQuestions=totalQuestions; }
    public String getType() { return type; } public void setType(String type) { this.type=type; }
    public String getStudentName() { return studentName; } public void setStudentName(String studentName) { this.studentName=studentName; }
}
