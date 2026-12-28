package model;

public class RoleSkill {
    private Skill skill;
    private int requiredLevel;
    private double weight = 1.0;
    public RoleSkill() { }
    public RoleSkill(Skill skill, int requiredLevel) { this.skill=skill; this.requiredLevel=requiredLevel; }
    public RoleSkill(Skill skill, int requiredLevel, double weight) { this.skill=skill; this.requiredLevel=requiredLevel; this.weight=weight; }
    public Skill getSkill() { return skill; } public void setSkill(Skill skill) { this.skill=skill; }
    public int getRequiredLevel() { return requiredLevel; } public void setRequiredLevel(int requiredLevel) { this.requiredLevel=requiredLevel; }
    public double getWeight() { return weight; } public void setWeight(double weight) { this.weight=weight; }
}
