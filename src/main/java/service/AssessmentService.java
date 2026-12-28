package service;

public final class AssessmentService {
    private AssessmentService() { }
    public static int scorePercent(int correct,int total){
        if(total<1||correct<0||correct>total)throw new IllegalArgumentException("Assessment answer counts are invalid.");
        return (int)Math.round(correct*100.0/total);
    }
    public static int demonstratedLevel(int score){
        if(score<0||score>100)throw new IllegalArgumentException("Assessment score must be from 0 to 100.");
        return (int)Math.round(score/20.0);
    }
}
