package service;

import dao.*;
import model.*;
import java.sql.SQLException;
import java.util.*;

public class SkillGapService {
    private final StudentSkillDAO studentSkillDAO = new StudentSkillDAO();
    private final CareerRoleDAO careerRoleDAO = new CareerRoleDAO();
    public List<SkillGap> analyze(int studentId, int roleId) throws SQLException {
        Map<Integer, Integer> levels = new HashMap<>();
        for (StudentSkill ss : studentSkillDAO.findByStudentId(studentId)) levels.put(ss.getSkill().getId(), ss.getProficiency());
        List<SkillGap> gaps = new ArrayList<>();
        for (RoleSkill rs : careerRoleDAO.findSkillsForRole(roleId)) gaps.add(new SkillGap(rs.getSkill(), levels.getOrDefault(rs.getSkill().getId(), 0), rs.getRequiredLevel()));
        gaps.sort(Comparator.comparingInt(SkillGap::getGap).reversed().thenComparing(g -> g.getSkill().getName()));
        return gaps;
    }
    public int matchPercentage(List<SkillGap> gaps) {
        if (gaps.isEmpty()) return 0;
        int required = gaps.stream().mapToInt(SkillGap::getRequiredLevel).sum();
        int achieved = gaps.stream().mapToInt(g -> Math.min(g.getStudentLevel(), g.getRequiredLevel())).sum();
        return required == 0 ? 0 : (int) Math.round(achieved * 100.0 / required);
    }
}
