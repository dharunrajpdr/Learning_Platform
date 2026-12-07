package tests;

import dao.ICourseService;
import dao.ICourseSkillService;
import dao.IEnrolmentService;
import dao.IReportingService;
import dao.ISkillGapAnalysisService;
import entity.Course;
import entity.CourseCompletionSummary;
import entity.CourseSkill;
import entity.Enrolment;
import entity.SkillGapItem;
import entity.SkillGapReport;
import entity.SkillDemandSummary;
import entity.UserType;
import main.ConsoleInput;
import main.LearningConsole;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LearningConsoleTest {
    @Test
    void showsCourseCapacityAndCompletionStatus() throws Exception {
        ICourseService courses = mock(ICourseService.class);
        when(courses.findAll()).thenReturn(List.of(
                new Course(1, "Java Basics", "Intro", 12, "ACTIVE")));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LearningConsole console = console("2\n0\n", output,
                courses, mock(ICourseSkillService.class),
                mock(IEnrolmentService.class), mock(ISkillGapAnalysisService.class),
                mock(IReportingService.class));

        console.runCourses();

        assertTrue(output.toString().contains("Java Basics"));
        assertTrue(output.toString().contains("capacity 12"));
    }

    @Test
    void reportsGapAgainstUserSelectedTargetRole() throws Exception {
        ISkillGapAnalysisService analysis = mock(ISkillGapAnalysisService.class);
        when(analysis.analyze(3, 5)).thenReturn(new SkillGapReport(
                3, "Divya Iyer", 5, "L&D Admin",
                List.of(new SkillGapItem(2, "SQL", 0, 3))));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LearningConsole console = console("1\n3\n5\n0\n", output,
                mock(ICourseService.class), mock(ICourseSkillService.class),
                mock(IEnrolmentService.class), analysis, mock(IReportingService.class));

        console.runReports();

        verify(analysis).analyze(3, 5);
        assertTrue(output.toString().contains("Total skill-gap score: 3"));
    }

    @Test
    void passesExplicitDemoAuthorityWhenMarkingCompletion() throws Exception {
        IEnrolmentService enrolments = mock(IEnrolmentService.class);
        when(enrolments.markCompleted(42, UserType.MANAGER)).thenReturn(
                new Enrolment(42, 3, 5, "COMPLETED", null,
                        LocalDateTime.now(), LocalDateTime.now()));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LearningConsole console = console("4\n42\n1\n0\n", output,
                mock(ICourseService.class), mock(ICourseSkillService.class),
                enrolments, mock(ISkillGapAnalysisService.class), mock(IReportingService.class));

        console.runEnrolments();

        verify(enrolments).markCompleted(42, UserType.MANAGER);
        assertTrue(output.toString().contains("not authenticated identity"));
    }

    @Test
    void showsCourseCompletionAndSkillDemandReports() throws Exception {
        IReportingService reports = mock(IReportingService.class);
        when(reports.findCourseCompletionReport()).thenReturn(List.of(
                new CourseCompletionSummary(1, "Java Basics", 4, 3, 75.0)));
        when(reports.findMostRequiredSkillsReport()).thenReturn(List.of(
                new SkillDemandSummary(2, "SQL", 5)));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        LearningConsole console = console("2\n3\n0\n", output,
                mock(ICourseService.class), mock(ICourseSkillService.class),
                mock(IEnrolmentService.class), mock(ISkillGapAnalysisService.class), reports);

        console.runReports();

        assertTrue(output.toString().contains("Java Basics | completed 3/4 | 75.00%"));
        assertTrue(output.toString().contains("SQL | required by 5 roles"));
    }

    private LearningConsole console(
            String input,
            ByteArrayOutputStream output,
            ICourseService courses,
            ICourseSkillService courseSkills,
            IEnrolmentService enrolments,
            ISkillGapAnalysisService analysis,
            IReportingService reports) {
        return new LearningConsole(
                new ConsoleInput(new java.util.Scanner(input), new PrintStream(output)),
                new PrintStream(output), courses, courseSkills, enrolments, analysis, reports);
    }
}
