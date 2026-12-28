package service;

import dao.*;
import model.*;
import java.sql.SQLException;
import java.util.*;

public class SkillGapService {
    private final StudentSkillDAO studentSkillDAO;
    private final CareerRoleDAO careerRoleDAO;

    public SkillGapService() { this(new StudentSkillDAO(), new CareerRoleDAO()); }
    public SkillGapService(StudentSkillDAO studentSkillDAO, CareerRoleDAO careerRoleDAO) { this.studentSkillDAO = studentSkillDAO; this.careerRoleDAO = careerRoleDAO; }

    public List<SkillGap> analyze(int studentId, int roleId) throws SQLException {
        return calculate(studentSkillDAO.findByStudentId(studentId), careerRoleDAO.findSkillsForRole(roleId));
    }

    /**
     * Pure gap calculation: one SkillGap per role requirement, largest gap first, then by skill name.
     * A required skill the student has not entered counts as level 0; levels above the requirement give gap 0.
     */
    public static List<SkillGap> calculate(List<StudentSkill> studentSkills, List<RoleSkill> requirements) {
        Map<Integer, StudentSkill> levels = new HashMap<>();
        for (StudentSkill ss : studentSkills) levels.put(ss.getSkill().getId(), ss);
        List<SkillGap> gaps = new ArrayList<>();
        for (RoleSkill rs : requirements) {
            StudentSkill current = levels.get(rs.getSkill().getId());
            gaps.add(new SkillGap(rs.getSkill(), current == null ? 0 : current.getProficiency(), current == null ? null : current.getDemonstratedLevel(), rs.getRequiredLevel(), rs.getWeight()));
        }
        gaps.sort(Comparator.comparingDouble(SkillGap::getPriorityScore).reversed()
                .thenComparing(Comparator.comparingInt(SkillGap::getGap).reversed()).thenComparing(g -> g.getSkill().getName()));
        return gaps;
    }

    /** Readiness: achieved levels (capped at each requirement) over total required levels. 0 when the role has no requirements. */
    public int matchPercentage(List<SkillGap> gaps) {
        if (gaps.isEmpty()) return 0;
        double required = gaps.stream().mapToDouble(g -> g.getRequiredLevel() * g.getWeight()).sum();
        double achieved = gaps.stream().mapToDouble(g -> Math.min(g.getStudentLevel(), g.getRequiredLevel()) * g.getWeight()).sum();
        return required <= 0 ? 0 : (int) Math.round(achieved * 100.0 / required);
    }
}
