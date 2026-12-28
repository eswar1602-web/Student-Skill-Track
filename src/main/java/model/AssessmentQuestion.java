package model;

import java.util.List;

public class AssessmentQuestion {
    private final int id;
    private final Skill skill;
    private final String prompt;
    private final String explanation;
    private final String difficulty;
    private final boolean active;
    private final List<AssessmentOption> options;
    public AssessmentQuestion(int id, Skill skill, String prompt, String explanation, String difficulty, List<AssessmentOption> options) {
        this(id,skill,prompt,explanation,difficulty,true,options);
    }
    public AssessmentQuestion(int id, Skill skill, String prompt, String explanation, String difficulty, boolean active, List<AssessmentOption> options) {
        this.id=id; this.skill=skill; this.prompt=prompt; this.explanation=explanation; this.difficulty=difficulty; this.active=active; this.options=List.copyOf(options);
    }
    public int getId() { return id; }
    public Skill getSkill() { return skill; }
    public String getPrompt() { return prompt; }
    public String getExplanation() { return explanation; }
    public String getDifficulty() { return difficulty; }
    public boolean isActive() { return active; }
    public List<AssessmentOption> getOptions() { return options; }
}
