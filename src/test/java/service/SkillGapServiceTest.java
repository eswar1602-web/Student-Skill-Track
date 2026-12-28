package service;

import model.*;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Gap calculation and readiness percentage, using plain model objects (no database). */
class SkillGapServiceTest {
    private static final Skill JAVA = new Skill(1, "Java");
    private static final Skill PYTHON = new Skill(2, "Python");
    private static final Skill SQL = new Skill(3, "SQL");
    private static final Skill HTML = new Skill(5, "HTML");

    private final SkillGapService service = new SkillGapService();

    private static StudentSkill has(Skill s, int level) { return new StudentSkill(s, level); }
    private static RoleSkill needs(Skill s, int level) { return new RoleSkill(s, level); }

    @Test void noSkillsEntered_everyRequirementIsAFullGap() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(), List.of(needs(JAVA, 5), needs(SQL, 4)));

        assertEquals(2, gaps.size());
        for (SkillGap g : gaps) {
            assertEquals(0, g.getStudentLevel());
            assertEquals(g.getRequiredLevel(), g.getGap());
        }
        assertEquals(0, service.matchPercentage(gaps));
    }

    @Test void skillAboveRequiredLevel_hasZeroGapAndDoesNotInflateReadiness() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(has(JAVA, 5), has(SQL, 5)), List.of(needs(JAVA, 3), needs(SQL, 4)));

        assertTrue(gaps.stream().allMatch(g -> g.getGap() == 0));
        assertEquals(100, service.matchPercentage(gaps), "levels above the requirement are capped, so readiness tops out at 100");
    }

    @Test void surplusInOneSkillDoesNotOffsetAGapInAnother() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(has(JAVA, 5), has(SQL, 0)), List.of(needs(JAVA, 1), needs(SQL, 4)));

        // achieved = min(5,1) + min(0,4) = 1 of required 5 -> 20%
        assertEquals(20, service.matchPercentage(gaps));
    }

    @Test void roleWithNoRequirements_hasNoGapsAndZeroReadiness() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(has(JAVA, 4)), List.of());

        assertTrue(gaps.isEmpty());
        assertEquals(0, service.matchPercentage(gaps));
    }

    @Test void skillsTheRoleDoesNotNeedAreIgnored() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(has(HTML, 5), has(JAVA, 2)), List.of(needs(JAVA, 5)));

        assertEquals(1, gaps.size());
        assertEquals(JAVA.getId(), gaps.get(0).getSkill().getId());
        assertEquals(3, gaps.get(0).getGap());
    }

    @Test void gapsAreSortedLargestFirst_tiesBySkillName() {
        List<SkillGap> gaps = SkillGapService.calculate(
                List.of(has(JAVA, 3), has(PYTHON, 3), has(SQL, 2)),
                List.of(needs(SQL, 3), needs(PYTHON, 5), needs(JAVA, 5)));

        assertEquals(List.of("Java", "Python", "SQL"), gaps.stream().map(g -> g.getSkill().getName()).toList(),
                "Java and Python tie on gap 2, so name order decides; SQL has the smaller gap");
        assertEquals(List.of(2, 2, 1), gaps.stream().map(SkillGap::getGap).toList());
    }

    @Test void readinessIsRounded() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(has(JAVA, 2)), List.of(needs(JAVA, 3)));
        assertEquals(67, service.matchPercentage(gaps)); // 2/3 = 66.7%
    }

    @Test void highPriorityMeansAGapOfThreeOrMore() {
        assertTrue(new SkillGap(JAVA, 2, 5).isHighPriority());
        assertFalse(new SkillGap(JAVA, 3, 5).isHighPriority());
    }
}
