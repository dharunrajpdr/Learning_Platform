package dao;

import exception.InvalidEnrolmentException;
import exception.InvalidCourseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnrolmentPolicyTest {
    @Test
    void enrolsWhileSeatsRemainAndWaitlistsWhenAtCapacity() throws Exception {
        assertEquals("ENROLLED", EnrolmentPolicy.initialStatus(2, 3));
        assertEquals("WAITLISTED", EnrolmentPolicy.initialStatus(3, 3));
        assertEquals("WAITLISTED", EnrolmentPolicy.initialStatus(4, 3));
    }

    @Test
    void rejectsInvalidCapacityState() {
        assertThrows(InvalidEnrolmentException.class,
                () -> EnrolmentPolicy.initialStatus(-1, 3));
        assertThrows(InvalidEnrolmentException.class,
                () -> EnrolmentPolicy.initialStatus(0, 0));
    }

    @Test
    void assignsIncreasingWaitlistPositions() throws Exception {
        assertEquals(1, EnrolmentPolicy.nextWaitlistPosition(0));
        assertEquals(5, EnrolmentPolicy.nextWaitlistPosition(4));
    }

    @Test
    void onlyAllowsWaitlistPromotionAndDropping() throws Exception {
        EnrolmentPolicy.validateTransition("WAITLISTED", "ENROLLED");
        EnrolmentPolicy.validateTransition("WAITLISTED", "DROPPED");
        EnrolmentPolicy.validateTransition("ENROLLED", "DROPPED");

        assertThrows(InvalidEnrolmentException.class,
                () -> EnrolmentPolicy.validateTransition("ENROLLED", "COMPLETED"));
        assertThrows(InvalidEnrolmentException.class,
                () -> EnrolmentPolicy.validateTransition("DROPPED", "ENROLLED"));
    }

    @Test
    void preventsCapacityFromDroppingBelowOccupiedSeats() throws Exception {
        EnrolmentPolicy.validateCapacity(3, 3);

        assertThrows(InvalidCourseException.class,
                () -> EnrolmentPolicy.validateCapacity(4, 3));
    }
}
