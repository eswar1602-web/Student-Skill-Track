package model;

public class AssessmentOption {
    private final int id;
    private final String text;
    private final boolean correct;
    public AssessmentOption(int id, String text, boolean correct) { this.id=id; this.text=text; this.correct=correct; }
    public int getId() { return id; }
    public String getText() { return text; }
    public boolean isCorrect() { return correct; }
}
