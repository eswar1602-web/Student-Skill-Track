package service;

import model.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Roadmap ordering and assembly, using plain model objects (no database). */
class RoadmapServiceTest {
    private static final Skill JAVA = new Skill(1, "Java");
    private static final Skill PYTHON = new Skill(2, "Python");
    private static final Skill SQL = new Skill(3, "SQL");
    private static final Skill ML = new Skill(4, "Machine Learning");

    private static List<String> names(List<RoadmapItem> items) { return items.stream().map(i -> i.getSkill().getName()).toList(); }
    private static List<RoadmapItem> build(List<SkillGap> gaps) { return RoadmapService.build(gaps, Map.of(), Map.of()); }

    @Test void largestGapComesFirst() {
        List<RoadmapItem> items = build(List.of(new SkillGap(SQL, 3, 4), new SkillGap(ML, 0, 5), new SkillGap(PYTHON, 3, 5)));

        assertEquals(List.of("Machine Learning", "Python", "SQL"), names(items));
        assertEquals(List.of(5, 2, 1), items.stream().map(RoadmapItem::getGap).toList());
    }

    @Test void tiedGaps_higherRequiredLevelFirst() {
        // Both gaps are 2. SQL needs level 5 and Java only 4, so SQL comes first even though
        // "Java" sorts before "SQL" by name (this ordering only holds if the required-level rule is applied).
        List<RoadmapItem> items = build(List.of(new SkillGap(JAVA, 2, 4), new SkillGap(SQL, 3, 5)));

        assertEquals(List.of("SQL", "Java"), names(items));
    }

    @Test void fullyTied_fallsBackToSkillName() {
        List<RoadmapItem> items = build(List.of(new SkillGap(SQL, 1, 4), new SkillGap(JAVA, 1, 4), new SkillGap(ML, 1, 4)));

        assertEquals(List.of("Java", "Machine Learning", "SQL"), names(items));
    }

    @Test void skillsAtOrAboveTheRequirementAreLeftOut() {
        List<RoadmapItem> items = build(List.of(new SkillGap(JAVA, 5, 5), new SkillGap(SQL, 5, 3), new SkillGap(PYTHON, 1, 5)));

        assertEquals(List.of("Python"), names(items));
    }

    @Test void noSkillsEntered_everyRequirementIsAStepAtLevelZero() {
        List<SkillGap> gaps = SkillGapService.calculate(List.of(), List.of(new RoleSkill(SQL, 4), new RoleSkill(JAVA, 5)));
        List<RoadmapItem> items = build(gaps);

        assertEquals(List.of("Java", "SQL"), names(items));
        assertTrue(items.stream().allMatch(i -> i.getCurrentLevel() == 0));
    }

    @Test void roleWithNoRequirements_givesAnEmptyRoadmap() {
        List<RoadmapItem> items = build(SkillGapService.calculate(List.of(new StudentSkill(JAVA, 3)), List.of()));

        assertTrue(items.isEmpty());
        assertEquals(0, RoadmapService.completedCount(items));
    }

    @Test void itemsCarryLevelsResourcesAndCompletion() {
        Resource tutorial = new Resource(1, JAVA.getId(), "Learn Java", "https://dev.java/learn/", "tutorial");
        LocalDateTime done = LocalDateTime.of(2026, 11, 20, 10, 0);

        List<RoadmapItem> items = RoadmapService.build(
                List.of(new SkillGap(JAVA, 2, 5), new SkillGap(SQL, 1, 4)),
                Map.of(JAVA.getId(), List.of(tutorial)),
                Map.of(SQL.getId(), done));

        RoadmapItem java = items.get(0), sql = items.get(1);
        assertEquals(2, java.getCurrentLevel());
        assertEquals(5, java.getRequiredLevel());
        assertEquals(List.of(tutorial), java.getResources());
        assertFalse(java.isCompleted());

        assertTrue(sql.getResources().isEmpty(), "a skill with no resources gets an empty list, not null");
        assertTrue(sql.isCompleted());
        assertEquals(done, sql.getCompletedAt());
        assertEquals(1, RoadmapService.completedCount(items));
    }
}
