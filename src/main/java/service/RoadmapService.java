package service;

import dao.*;
import model.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Turns a student's skill gaps for their target role into an ordered learning roadmap.
 *
 * Order: largest gap first. role_skills has no importance/priority column, so ties are broken by
 * the higher required level (the role leans on that skill more), then by skill name so the order is stable.
 * Skills already at or above the requirement are not roadmap steps and are left out.
 */
public class RoadmapService {
    static final Comparator<SkillGap> ORDER = Comparator.comparingDouble(SkillGap::getPriorityScore).reversed()
            .thenComparing(Comparator.comparingInt(SkillGap::getGap).reversed())
            .thenComparing(Comparator.comparingInt(SkillGap::getRequiredLevel).reversed())
            .thenComparing(g -> g.getSkill().getName());

    private final StudentSkillDAO studentSkills;
    private final CareerRoleDAO roles;
    private final ResourceDAO resources;
    private final MilestoneDAO milestones;
    private final SkillDependencyDAO dependencies;

    public RoadmapService() { this(new StudentSkillDAO(), new CareerRoleDAO(), new ResourceDAO(), new MilestoneDAO(), new SkillDependencyDAO()); }
    public RoadmapService(StudentSkillDAO studentSkills, CareerRoleDAO roles, ResourceDAO resources, MilestoneDAO milestones) {
        this(studentSkills,roles,resources,milestones,new SkillDependencyDAO());
    }
    public RoadmapService(StudentSkillDAO studentSkills, CareerRoleDAO roles, ResourceDAO resources, MilestoneDAO milestones, SkillDependencyDAO dependencies) {
        this.studentSkills = studentSkills; this.roles = roles; this.resources = resources; this.milestones = milestones; this.dependencies=dependencies;
    }

    /** The roadmap for a student working toward a role, loaded from the database. */
    public List<RoadmapItem> forStudent(int studentId, int roleId) throws SQLException {
        List<SkillGap> gaps = SkillGapService.calculate(studentSkills.findByStudentId(studentId), roles.findSkillsForRole(roleId));
        Set<Integer> gapSkillIds = new HashSet<>();
        for (SkillGap g : gaps) if (g.getGap() > 0) gapSkillIds.add(g.getSkill().getId());
        return build(gaps, resources.findBySkillIds(gapSkillIds), milestones.findCompleted(studentId), dependencies.findForSkills(gapSkillIds));
    }

    /**
     * Pure roadmap construction (no database).
     *
     * @param gaps      the student's gaps for the role, in any order
     * @param resources learning resources by skill id (missing skills get an empty list)
     * @param completed completion time by skill id for milestones marked complete
     */
    public static List<RoadmapItem> build(List<SkillGap> gaps, Map<Integer, List<Resource>> resources, Map<Integer, LocalDateTime> completed) {
        return build(gaps,resources,completed,Map.of());
    }

    /** Dependency order wins first. Weighted gap priority determines the order among ready steps. */
    public static List<RoadmapItem> build(List<SkillGap> gaps, Map<Integer, List<Resource>> resources, Map<Integer, LocalDateTime> completed, Map<Integer,Set<Integer>> prerequisites) {
        Map<Integer,SkillGap> remaining=new HashMap<>();for(SkillGap gap:gaps)if(gap.getGap()>0)remaining.put(gap.getSkill().getId(),gap);
        List<SkillGap> ordered=new ArrayList<>();Set<Integer> done=new HashSet<>();
        while(!remaining.isEmpty()){
            List<SkillGap> ready=remaining.values().stream().filter(g->prerequisites.getOrDefault(g.getSkill().getId(),Set.of()).stream().noneMatch(id->remaining.containsKey(id)&&!done.contains(id))).sorted(ORDER).toList();
            if(ready.isEmpty()){remaining.values().stream().sorted(ORDER).forEach(ordered::add);break;}
            SkillGap next=ready.get(0);ordered.add(next);done.add(next.getSkill().getId());remaining.remove(next.getSkill().getId());
        }
        return ordered.stream().map(g->new RoadmapItem(g,resources.getOrDefault(g.getSkill().getId(),List.of()),completed.get(g.getSkill().getId()))).toList();
    }

    public static long completedCount(List<RoadmapItem> items) { return items.stream().filter(RoadmapItem::isCompleted).count(); }
}
