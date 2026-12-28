package model;

public class SkillGap {
    private final Skill skill;
    private final int studentLevel;
    private final int requiredLevel;
    private final int gap;
    private final int selfReportedLevel;
    private final Integer demonstratedLevel;
    private final double weight;

    public SkillGap(Skill skill, int studentLevel, int requiredLevel) {
        this(skill, studentLevel, null, requiredLevel, 1.0);
    }
    public SkillGap(Skill skill, int studentLevel, int requiredLevel, double weight) {
        this(skill,studentLevel,null,requiredLevel,weight);
    }
    public SkillGap(Skill skill, int selfReportedLevel, Integer demonstratedLevel, int requiredLevel, double weight) {
        this.skill = skill;
        this.selfReportedLevel = selfReportedLevel;
        this.demonstratedLevel = demonstratedLevel;
        this.studentLevel = demonstratedLevel == null ? selfReportedLevel : demonstratedLevel;
        this.requiredLevel = requiredLevel;
        this.gap = Math.max(0, requiredLevel - this.studentLevel);
        this.weight = weight;
    }
    public Skill getSkill() { return skill; }
    public int getStudentLevel() { return studentLevel; }
    public int getRequiredLevel() { return requiredLevel; }
    public int getGap() { return gap; }
    public boolean isHighPriority() { return gap > 0 && getPriorityScore() >= 3.0; }
    public int getSelfReportedLevel() { return selfReportedLevel; }
    public Integer getDemonstratedLevel() { return demonstratedLevel; }
    public double getWeight() { return weight; }
    public double getPriorityScore() { return gap * weight; }
}
