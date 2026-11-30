package entity;

public record SkillGapItem(
        int skillId,
        String skillName,
        int currentLevel,
        int requiredLevel) {

    public SkillGapItem {
        if (skillId <= 0) {
            throw new IllegalArgumentException("Skill id must be greater than zero.");
        }
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Skill name is required.");
        }
        if (currentLevel < 0 || currentLevel > 5) {
            throw new IllegalArgumentException("Current skill level must be between 0 and 5.");
        }
        if (requiredLevel < 1 || requiredLevel > 5) {
            throw new IllegalArgumentException("Required skill level must be between 1 and 5.");
        }
    }

    public int gap() {
        return Math.max(0, requiredLevel - currentLevel);
    }

    public SkillGapStatus status() {
        if (currentLevel == 0) {
            return SkillGapStatus.MISSING;
        }
        if (currentLevel < requiredLevel) {
            return SkillGapStatus.BELOW_REQUIRED;
        }
        return SkillGapStatus.MEETS_OR_EXCEEDS;
    }
}
