package model;

public class StudentSkill {
    private Skill skill;
    private int proficiency;
    public StudentSkill() { }
    public StudentSkill(Skill skill, int proficiency) { this.skill=skill; this.proficiency=proficiency; }
    public Skill getSkill() { return skill; } public void setSkill(Skill skill) { this.skill=skill; }
    public int getProficiency() { return proficiency; } public void setProficiency(int proficiency) { this.proficiency=proficiency; }
}
