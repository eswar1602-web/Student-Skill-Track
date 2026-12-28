package model;

public class SkillProject {
    private final int id;
    private final Skill skill;
    private final String title;
    private final String description;
    private final int suggestedDays;
    public SkillProject(int id, Skill skill, String title, String description, int suggestedDays) {
        this.id=id; this.skill=skill; this.title=title; this.description=description; this.suggestedDays=suggestedDays;
    }
    public int getId() { return id; }
    public Skill getSkill() { return skill; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getSuggestedDays() { return suggestedDays; }
}
