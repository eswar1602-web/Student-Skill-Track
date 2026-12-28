package model;

import java.time.LocalDateTime;

public class ProjectEvidence {
    private final long id;
    private final String studentName;
    private final String roleName;
    private final Skill skill;
    private final String repositoryUrl;
    private final String note;
    private final String status;
    private final String reviewerNote;
    private final LocalDateTime submittedAt;
    public ProjectEvidence(long id, String studentName, String roleName, Skill skill, String repositoryUrl, String note, String status, String reviewerNote, LocalDateTime submittedAt) {
        this.id=id; this.studentName=studentName; this.roleName=roleName; this.skill=skill; this.repositoryUrl=repositoryUrl; this.note=note; this.status=status; this.reviewerNote=reviewerNote; this.submittedAt=submittedAt;
    }
    public long getId() { return id; }
    public String getStudentName() { return studentName; }
    public String getRoleName() { return roleName; }
    public Skill getSkill() { return skill; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getNote() { return note; }
    public String getStatus() { return status; }
    public String getReviewerNote() { return reviewerNote; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
}
