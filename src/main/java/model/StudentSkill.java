package model;

public class StudentSkill {
    private Skill skill;
    private int proficiency;
    private Integer demonstratedLevel;
    public StudentSkill() { }
    public StudentSkill(Skill skill, int proficiency) { this.skill=skill; this.proficiency=proficiency; }
    public StudentSkill(Skill skill, int proficiency, Integer demonstratedLevel) { this.skill=skill; this.proficiency=proficiency; this.demonstratedLevel=demonstratedLevel; }
    public Skill getSkill() { return skill; } public void setSkill(Skill skill) { this.skill=skill; }
    public int getProficiency() { return proficiency; } public void setProficiency(int proficiency) { this.proficiency=proficiency; }
    public Integer getDemonstratedLevel() { return demonstratedLevel; } public void setDemonstratedLevel(Integer demonstratedLevel) { this.demonstratedLevel=demonstratedLevel; }
    public int getEffectiveProficiency() { return demonstratedLevel == null ? proficiency : demonstratedLevel; }
}
