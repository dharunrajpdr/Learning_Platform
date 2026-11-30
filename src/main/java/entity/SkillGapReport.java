package entity;

import java.util.List;

public record SkillGapReport(
        int employeeId,
        String employeeName,
        int targetRoleId,
        String targetRoleName,
        List<SkillGapItem> skillGaps) {

    public SkillGapReport {
        if (employeeId <= 0 || targetRoleId <= 0) {
            throw new IllegalArgumentException("Employee and role ids must be greater than zero.");
        }
        if (employeeName == null || employeeName.isBlank()) {
            throw new IllegalArgumentException("Employee name is required.");
        }
        if (targetRoleName == null || targetRoleName.isBlank()) {
            throw new IllegalArgumentException("Target role name is required.");
        }
        if (skillGaps == null) {
            throw new IllegalArgumentException("Skill gaps are required.");
        }
        skillGaps = List.copyOf(skillGaps);
    }

    public int totalGapScore() {
        return skillGaps.stream().mapToInt(SkillGapItem::gap).sum();
    }
}
