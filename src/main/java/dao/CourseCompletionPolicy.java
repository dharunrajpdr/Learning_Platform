package dao;

import entity.UserType;
import exception.InvalidEnrolmentException;
import exception.UnauthorizedOperationException;

final class CourseCompletionPolicy {
    static final int SKILL_LEVEL_GAIN = 1;

    private CourseCompletionPolicy() {
    }

    static void validateEligibility(String status) throws InvalidEnrolmentException {
        if (!"ENROLLED".equals(status)) {
            throw new InvalidEnrolmentException(
                    "Only an enrolled employee can complete a course.");
        }
    }

    static int improvedLevel(int currentLevel) throws InvalidEnrolmentException {
        if (currentLevel < 0 || currentLevel > 5) {
            throw new InvalidEnrolmentException(
                    "Current skill level must be between 0 and 5.");
        }
        return Math.min(currentLevel + SKILL_LEVEL_GAIN, 5);
    }

    static void validateAuthority(UserType actorType)
            throws UnauthorizedOperationException {
        if (actorType != UserType.MANAGER && actorType != UserType.LD_ADMIN) {
            throw new UnauthorizedOperationException(
                    "Only a manager or L&D admin may record course completion.");
        }
    }
}
