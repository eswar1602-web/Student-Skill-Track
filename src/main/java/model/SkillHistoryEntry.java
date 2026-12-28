package model;

import java.time.LocalDateTime;

/** One recorded skill level at a point in time (a row of skill_history). */
public class SkillHistoryEntry {
    private final Skill skill;
    private final int level;
    private final LocalDateTime recordedAt;

    public SkillHistoryEntry(Skill skill, int level, LocalDateTime recordedAt) { this.skill = skill; this.level = level; this.recordedAt = recordedAt; }
    public Skill getSkill() { return skill; }
    public int getLevel() { return level; }
    public LocalDateTime getRecordedAt() { return recordedAt; }
}
