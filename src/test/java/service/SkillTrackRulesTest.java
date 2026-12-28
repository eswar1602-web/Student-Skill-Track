package service;

import model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class SkillTrackRulesTest {
    @Test void demonstratedLevelIsKeptSeparateAndUsedForReadiness(){
        Skill python=new Skill(2,"Python");
        StudentSkill current=new StudentSkill(python,5,1);
        List<SkillGap> gaps=SkillGapService.calculate(List.of(current),List.of(new RoleSkill(python,4,2.0)));
        assertEquals(5,gaps.get(0).getSelfReportedLevel());
        assertEquals(1,gaps.get(0).getDemonstratedLevel());
        assertEquals(1,gaps.get(0).getStudentLevel());
        assertEquals(25,new SkillGapService().matchPercentage(gaps));
    }

    @Test void readinessUsesRoleWeights(){
        Skill java=new Skill(1,"Java"),sql=new Skill(3,"SQL");
        List<SkillGap> gaps=SkillGapService.calculate(List.of(new StudentSkill(java,5),new StudentSkill(sql,2)),List.of(new RoleSkill(java,5,1),new RoleSkill(sql,4,2)));
        assertEquals(69,new SkillGapService().matchPercentage(gaps));
    }

    @Test void dependencyPrecedesHigherPrioritySkill(){
        Skill stats=new Skill(14,"Statistics"),ml=new Skill(4,"Machine Learning");
        List<RoadmapItem> built=RoadmapService.build(List.of(new SkillGap(ml,0,5,1.5),new SkillGap(stats,2,4,1.0)),Map.of(),Map.of(),Map.of(ml.getId(),Set.of(stats.getId())));
        assertEquals(List.of("Statistics","Machine Learning"),built.stream().map(item->item.getSkill().getName()).toList());
    }

    @Test void assessmentScoreMapsToDemonstratedLevel(){
        assertEquals(75,AssessmentService.scorePercent(3,4));
        assertEquals(4,AssessmentService.demonstratedLevel(75));
        assertEquals(0,AssessmentService.demonstratedLevel(0));
        assertThrows(IllegalArgumentException.class,()->AssessmentService.scorePercent(0,0));
    }
}
