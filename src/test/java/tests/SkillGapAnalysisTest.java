package tests;

import entity.SkillGapItem;
import entity.SkillGapReport;
import entity.SkillGapStatus;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SkillGapAnalysisTest {
    @Test
    void missingSkillUsesZeroLevelAndFullRequiredGap() {
        SkillGapItem item = new SkillGapItem(1, "Java", 0, 4);

        assertEquals(4, item.gap());
        assertEquals(SkillGapStatus.MISSING, item.status());
    }

    @Test
    void belowRequiredSkillHasOnlyPositiveGap() {
        SkillGapItem item = new SkillGapItem(1, "Java", 2, 4);

        assertEquals(2, item.gap());
        assertEquals(SkillGapStatus.BELOW_REQUIRED, item.status());
    }

    @Test
    void meetingOrExceedingRequiredLevelHasNoGap() {
        SkillGapItem meeting = new SkillGapItem(1, "Java", 4, 4);
        SkillGapItem exceeding = new SkillGapItem(2, "SQL", 5, 3);

        assertEquals(0, meeting.gap());
        assertEquals(0, exceeding.gap());
        assertEquals(SkillGapStatus.MEETS_OR_EXCEEDS, meeting.status());
        assertEquals(SkillGapStatus.MEETS_OR_EXCEEDS, exceeding.status());
    }

    @Test
    void reportTotalsOnlyPositiveSkillGaps() {
        SkillGapReport report = new SkillGapReport(
                7,
                "Aarav Nair",
                2,
                "Team Lead",
                List.of(
                        new SkillGapItem(1, "Java", 2, 4),
                        new SkillGapItem(2, "SQL", 5, 3),
                        new SkillGapItem(3, "Leadership", 0, 5)));

        assertEquals(7, report.totalGapScore());
    }

    @Test
    void reportDoesNotExposeMutableGapList() {
        List<SkillGapItem> items = new java.util.ArrayList<>();
        items.add(new SkillGapItem(1, "Java", 2, 4));
        SkillGapReport report = new SkillGapReport(7, "Aarav Nair", 2, "Team Lead", items);

        items.clear();

        assertEquals(1, report.skillGaps().size());
        assertThrows(UnsupportedOperationException.class,
                () -> report.skillGaps().clear());
    }
}
