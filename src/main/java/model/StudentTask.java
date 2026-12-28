package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudentTask {
    private final long id;
    private final SkillProject project;
    private final LocalDate dueDate;
    private final LocalDateTime completedAt;
    public StudentTask(long id, SkillProject project, LocalDate dueDate, LocalDateTime completedAt) {
        this.id=id; this.project=project; this.dueDate=dueDate; this.completedAt=completedAt;
    }
    public long getId() { return id; }
    public SkillProject getProject() { return project; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public boolean isCompleted() { return completedAt != null; }
}
