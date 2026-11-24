package model;

public class SkillGap {
    private final Skill skill;
    private final int studentLevel;
    private final int requiredLevel;
    private final int gap;

    public SkillGap(Skill skill, int studentLevel, int requiredLevel) {
        this.skill = skill;
        this.studentLevel = studentLevel;
        this.requiredLevel = requiredLevel;
        this.gap = Math.max(0, requiredLevel - studentLevel);
    }
    public Skill getSkill() { return skill; }
    public int getStudentLevel() { return studentLevel; }
    public int getRequiredLevel() { return requiredLevel; }
    public int getGap() { return gap; }
    public boolean isHighPriority() { return gap >= 3; }
}
