package model;

import java.time.LocalDateTime;
import java.util.List;

/** One step on a student's learning roadmap: a skill gap, what to study, and whether it is marked done. */
public class RoadmapItem {
    private final SkillGap gap;
    private final List<Resource> resources;
    private final LocalDateTime completedAt;

    public RoadmapItem(SkillGap gap, List<Resource> resources, LocalDateTime completedAt) {
        this.gap = gap;
        this.resources = List.copyOf(resources);
        this.completedAt = completedAt;
    }
    public Skill getSkill() { return gap.getSkill(); }
    public int getCurrentLevel() { return gap.getStudentLevel(); }
    public int getRequiredLevel() { return gap.getRequiredLevel(); }
    public int getGap() { return gap.getGap(); }
    public boolean isHighPriority() { return gap.isHighPriority(); }
    public List<Resource> getResources() { return resources; }
    public boolean isCompleted() { return completedAt != null; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
