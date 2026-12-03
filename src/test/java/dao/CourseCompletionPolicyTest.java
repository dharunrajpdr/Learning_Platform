package dao;

import entity.UserType;
import exception.InvalidEnrolmentException;
import exception.UnauthorizedOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseCompletionPolicyTest {
    @Test
    void allowsOnlyEnrolledCompletion() throws Exception {
        CourseCompletionPolicy.validateEligibility("ENROLLED");

        assertThrows(InvalidEnrolmentException.class,
                () -> CourseCompletionPolicy.validateEligibility("WAITLISTED"));
        assertThrows(InvalidEnrolmentException.class,
                () -> CourseCompletionPolicy.validateEligibility("DROPPED"));
        assertThrows(InvalidEnrolmentException.class,
                () -> CourseCompletionPolicy.validateEligibility("COMPLETED"));
    }

    @Test
    void improvesMissingAndExistingSkillsByOneUpToLevelFive() throws Exception {
        assertEquals(1, CourseCompletionPolicy.improvedLevel(0));
        assertEquals(2, CourseCompletionPolicy.improvedLevel(1));
        assertEquals(5, CourseCompletionPolicy.improvedLevel(4));
        assertEquals(5, CourseCompletionPolicy.improvedLevel(5));
    }

    @Test
    void rejectsInvalidSkillLevel() {
        assertThrows(InvalidEnrolmentException.class,
                () -> CourseCompletionPolicy.improvedLevel(-1));
        assertThrows(InvalidEnrolmentException.class,
                () -> CourseCompletionPolicy.improvedLevel(6));
    }

    @Test
    void allowsOnlyManagersAndLdAdminsToRecordCompletion() throws Exception {
        CourseCompletionPolicy.validateAuthority(UserType.MANAGER);
        CourseCompletionPolicy.validateAuthority(UserType.LD_ADMIN);

        assertThrows(UnauthorizedOperationException.class,
                () -> CourseCompletionPolicy.validateAuthority(UserType.EMPLOYEE));
        assertThrows(UnauthorizedOperationException.class,
                () -> CourseCompletionPolicy.validateAuthority(null));
    }
}
