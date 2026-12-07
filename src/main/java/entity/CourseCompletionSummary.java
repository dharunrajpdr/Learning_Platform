package entity;

public record CourseCompletionSummary(
        int courseId,
        String courseName,
        int eligibleEnrolments,
        int completedEnrolments,
        double completionRatePercent) {
}
