package tests;

import dao.EnrolmentService;
import exception.InvalidEnrolmentException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class EnrolmentServiceTest {
    private final EnrolmentService service = new EnrolmentService();

    @Test
    void rejectsInvalidIdsBeforeOpeningDatabaseConnection() {
        assertThrows(InvalidEnrolmentException.class,
                () -> service.enrol(0, 1));
        assertThrows(InvalidEnrolmentException.class,
                () -> service.enrol(1, 0));
    }

    @Test
    void rejectsInvalidEnrolmentIdBeforeOpeningDatabaseConnection() {
        assertThrows(InvalidEnrolmentException.class,
                () -> service.updateStatus(0, "DROPPED"));
    }
}
