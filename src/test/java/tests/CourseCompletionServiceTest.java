package tests;

import dao.EnrolmentService;
import entity.UserType;
import exception.InvalidEnrolmentException;
import exception.UnauthorizedOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseCompletionServiceTest {
    private final EnrolmentService service = new EnrolmentService();

    @Test
    void rejectsInvalidEnrolmentIdBeforeOpeningDatabaseConnection() {
        assertThrows(InvalidEnrolmentException.class,
                () -> service.markCompleted(0, UserType.MANAGER));
    }

    @Test
    void rejectsEmployeeAuthorityBeforeOpeningDatabaseConnection() {
        assertThrows(UnauthorizedOperationException.class,
                () -> service.markCompleted(1, UserType.EMPLOYEE));
    }
}
