package main;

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
import exception.ProjectException;

import java.io.PrintStream;

public class LearningConsole {
    private final ConsoleInput input;
    private final PrintStream output;
    private final ICourseService courses;
    private final ICourseSkillService courseSkills;
    private final IEnrolmentService enrolments;
    private final ISkillGapAnalysisService gapAnalysis;
    private final IReportingService reports;

    public LearningConsole(
            ConsoleInput input,
            PrintStream output,
            ICourseService courses,
            ICourseSkillService courseSkills,
            IEnrolmentService enrolments,
            ISkillGapAnalysisService gapAnalysis,
            IReportingService reports) {
        this.input = input;
        this.output = output;
        this.courses = courses;
        this.courseSkills = courseSkills;
        this.enrolments = enrolments;
        this.gapAnalysis = gapAnalysis;
        this.reports = reports;
    }

    public void runCourses() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nCourse Management");
            output.println("1. Create course");
            output.println("2. List courses");
            output.println("3. Update course");
            output.println("4. Delete course");
            output.println("5. Manage course skills");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> createCourse();
                case 2 -> listCourses();
                case 3 -> updateCourse();
                case 4 -> deleteCourse();
                case 5 -> manageCourseSkills();
                case 0 -> running = false;
                default -> output.println("Invalid course menu option.");
            }
        }
    }

    public void runEnrolments() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nCourse Enrolment");
            output.println("1. Enrol employee");
            output.println("2. View course enrolments");
            output.println("3. View course waitlist");
            output.println("4. Mark enrolment completed (demo authority)");
            output.println("5. Drop enrolment");
            output.println("6. Promote waitlisted enrolment");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> enrolEmployee();
                case 2 -> listCourseEnrolments();
                case 3 -> listWaitlist();
                case 4 -> completeEnrolment();
                case 5 -> dropEnrolment();
                case 6 -> promoteWaitlisted();
                case 0 -> running = false;
                default -> output.println("Invalid enrolment menu option.");
            }
        }
    }

    public void runReports() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nReports and Analytics");
            output.println("1. Employee skill-gap analysis");
            output.println("2. Course completion report");
            output.println("3. Most required skills report");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> showSkillGap();
                case 2 -> showCompletionReport();
                case 3 -> showMostRequiredSkills();
                case 0 -> running = false;
                default -> output.println("Invalid report menu option.");
            }
        }
    }

    private void createCourse() throws ProjectException {
        Course course = readCourse(0);
        output.println("Created course #" + courses.create(course).getCourseId());
    }

    private void listCourses() throws ProjectException {
        for (Course course : courses.findAll()) {
            output.printf("#%d %s | capacity %d | %s%n",
                    course.getCourseId(), course.getCourseName(),
                    course.getCapacity(), course.getStatus());
        }
    }

    private void updateCourse() throws ProjectException {
        int id = input.readPositiveInt("Course id: ");
        courses.findById(id).orElseThrow(() -> new IllegalArgumentException("Course not found."));
        output.println("Updated course #" + courses.update(readCourse(id)).getCourseId());
    }

    private void deleteCourse() throws ProjectException {
        int id = input.readPositiveInt("Course id: ");
        output.println(courses.delete(id) ? "Course deleted." : "Course not found.");
    }

    private void manageCourseSkills() throws ProjectException {
        int courseId = input.readPositiveInt("Course id: ");
        boolean running = true;
        while (running) {
            output.println("1. List mapped skills");
            output.println("2. Map course to skill");
            output.println("3. Remove mapped skill");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> listCourseSkills(courseId);
                case 2 -> addCourseSkill(courseId);
                case 3 -> removeCourseSkill(courseId);
                case 0 -> running = false;
                default -> output.println("Invalid course-skill menu option.");
            }
        }
    }

    private void listCourseSkills(int courseId) throws ProjectException {
        for (CourseSkill mapping : courseSkills.findByCourseId(courseId)) {
            output.printf("Skill %d | gain on successful completion: +%d%n",
                    mapping.getSkillId(), mapping.getSkillLevelGain());
        }
    }

    private void addCourseSkill(int courseId) throws ProjectException {
        int skillId = input.readPositiveInt("Skill id: ");
        courseSkills.add(new CourseSkill(courseId, skillId, 1));
        output.println("Course skill mapped.");
    }

    private void removeCourseSkill(int courseId) throws ProjectException {
        int skillId = input.readPositiveInt("Skill id: ");
        output.println(courseSkills.remove(courseId, skillId)
                ? "Course skill removed." : "Mapping not found.");
    }

    private void enrolEmployee() throws ProjectException {
        int employeeId = input.readPositiveInt("Employee id: ");
        int courseId = input.readPositiveInt("Course id: ");
        Enrolment enrolment = enrolments.enrol(employeeId, courseId);
        output.printf("Enrolment #%d status: %s%s%n",
                enrolment.getEnrolmentId(), enrolment.getStatus(),
                enrolment.getWaitlistPosition() == null
                        ? "" : " (waitlist position " + enrolment.getWaitlistPosition() + ")");
    }

    private void listCourseEnrolments() throws ProjectException {
        int courseId = input.readPositiveInt("Course id: ");
        for (Enrolment enrolment : enrolments.findByCourseId(courseId)) {
            printEnrolment(enrolment);
        }
    }

    private void listWaitlist() throws ProjectException {
        int courseId = input.readPositiveInt("Course id: ");
        for (Enrolment enrolment : enrolments.findWaitlistByCourseId(courseId)) {
            printEnrolment(enrolment);
        }
    }

    private void completeEnrolment() throws ProjectException {
        int id = input.readPositiveInt("Enrolment id: ");
        UserType actor = readDemoAuthority();
        Enrolment completed = enrolments.markCompleted(id, actor);
        output.println("Completed enrolment #" + completed.getEnrolmentId());
    }

    private void dropEnrolment() throws ProjectException {
        int id = input.readPositiveInt("Enrolment id: ");
        enrolments.updateStatus(id, "DROPPED");
        output.println("Enrolment dropped.");
    }

    private void promoteWaitlisted() throws ProjectException {
        int id = input.readPositiveInt("Waitlisted enrolment id: ");
        enrolments.updateStatus(id, "ENROLLED");
        output.println("Enrolment promoted.");
    }

    private UserType readDemoAuthority() {
        output.println("Demo role only; this is not authenticated identity.");
        output.println("1. Manager");
        output.println("2. L&D Admin");
        output.println("3. Employee (not authorized)");
        return switch (input.readInt("Choose demo role: ")) {
            case 1 -> UserType.MANAGER;
            case 2 -> UserType.LD_ADMIN;
            case 3 -> UserType.EMPLOYEE;
            default -> throw new IllegalArgumentException("Invalid demo role.");
        };
    }

    private void showSkillGap() throws ProjectException {
        int employeeId = input.readPositiveInt("Employee id: ");
        int roleId = input.readPositiveInt("Target role id: ");
        SkillGapReport report = gapAnalysis.analyze(employeeId, roleId);
        output.printf("Skill gaps for %s targeting %s%n",
                report.employeeName(), report.targetRoleName());
        for (SkillGapItem item : report.skillGaps()) {
            output.printf("%s | current %d | required %d | gap %d | %s%n",
                    item.skillName(), item.currentLevel(), item.requiredLevel(),
                    item.gap(), item.status());
        }
        output.println("Total skill-gap score: " + report.totalGapScore());
    }

    private void showCompletionReport() throws ProjectException {
        for (CourseCompletionSummary summary : reports.findCourseCompletionReport()) {
            output.printf("%s | completed %d/%d | %.2f%%%n",
                    summary.courseName(), summary.completedEnrolments(),
                    summary.eligibleEnrolments(), summary.completionRatePercent());
        }
    }

    private void showMostRequiredSkills() throws ProjectException {
        for (SkillDemandSummary summary : reports.findMostRequiredSkillsReport()) {
            output.printf("%s | required by %d roles%n",
                    summary.skillName(), summary.requiredFrequency());
        }
    }

    private void printEnrolment(Enrolment enrolment) {
        output.printf("#%d employee %d | status %s | waitlist %s%n",
                enrolment.getEnrolmentId(), enrolment.getEmployeeId(),
                enrolment.getStatus(), enrolment.getWaitlistPosition());
    }

    private Course readCourse(int courseId) {
        String name = input.readRequiredText("Course name: ");
        String description = input.readOptionalText("Description (optional): ");
        int capacity = input.readPositiveInt("Seat capacity: ");
        output.println("1. ACTIVE");
        output.println("2. INACTIVE");
        String status = switch (input.readInt("Course status: ")) {
            case 1 -> "ACTIVE";
            case 2 -> "INACTIVE";
            default -> throw new IllegalArgumentException("Invalid course status.");
        };
        return new Course(courseId, name, description, capacity, status);
    }
}
