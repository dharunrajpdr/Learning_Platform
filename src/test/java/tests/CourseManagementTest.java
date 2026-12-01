package tests;

import dao.CourseService;
import dao.CourseSkillService;
import entity.Course;
import entity.CourseSkill;
import exception.InvalidCourseException;
import exception.InvalidSkillLevelException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CourseManagementTest {
    private final CourseService courseService = new CourseService();
    private final CourseSkillService courseSkillService = new CourseSkillService();

    @Test
    void rejectsUnsupportedCourseStatusBeforeDatabaseAccess() {
        Course course = new Course(0, "Java Basics", "Description", 10, "PENDING");

        assertThrows(InvalidCourseException.class, () -> courseService.create(course));
    }

    @Test
    void acceptsValidCourseEntity() {
        Course course = new Course(0, "Java Basics", "Description", 10, "ACTIVE");

        assertDoesNotThrow(course::validate);
        assertEquals("ACTIVE", course.getStatus());
    }

    @Test
    void rejectsInvalidCourseSkillLevelGain() {
        CourseSkill mapping = new CourseSkill(1, 1, 1);
        mapping.setSkillLevelGain(2);

        assertThrows(InvalidSkillLevelException.class,
                () -> courseSkillService.add(mapping));
    }

    @Test
    void rejectsInvalidCourseSkillIdentifiers() {
        CourseSkill mapping = new CourseSkill(1, 1, 1);
        mapping.setCourseId(0);

        assertThrows(InvalidCourseException.class,
                () -> courseSkillService.add(mapping));
    }
}
