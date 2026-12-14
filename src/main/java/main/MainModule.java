package main;

import dao.EmployeeService;
import dao.EmployeeSkillService;
import dao.IRoleService;
import dao.CourseService;
import dao.CourseSkillService;
import dao.EnrolmentService;
import dao.RoleService;
import dao.RoleSkillRequirementService;
import dao.ReportingService;
import dao.SkillService;
import dao.SkillGapAnalysisService;
import exception.ProjectException;

import java.io.PrintStream;
import java.util.Scanner;

public class MainModule {
    private final ConsoleInput input;
    private final PrintStream output;
    private final EmployeeConsole employees;
    private final ReferenceDataConsole referenceData;
    private final EmployeeSkillConsole employeeSkills;
    private final LearningConsole learning;

    public MainModule(Scanner scanner) {
        this(scanner, System.out);
    }

    public MainModule(Scanner scanner, PrintStream output) {
        this.output = output;
        input = new ConsoleInput(scanner, output);
        IRoleService roles = new RoleService();
        employees = new EmployeeConsole(
                input, output, new EmployeeService(), roles);
        referenceData = new ReferenceDataConsole(
                input, output, roles,
                new SkillService(), new RoleSkillRequirementService());
        employeeSkills = new EmployeeSkillConsole(
                input, output, new EmployeeSkillService());
        learning = new LearningConsole(
                input, output, new CourseService(), new CourseSkillService(),
                new EnrolmentService(), new SkillGapAnalysisService(),
                new ReportingService());
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = input.readInt("Choose an option: ");
            try {
                switch (choice) {
                    case 1 -> employees.run();
                    case 2 -> referenceData.runRoles();
                    case 3 -> referenceData.runSkills();
                    case 4 -> employeeSkills.run();
                    case 5 -> learning.runReports();
                    case 6 -> learning.runCourses();
                    case 7 -> learning.runEnrolments();
                    case 0 -> running = false;
                    default -> output.println("Choose an option from 0 to 7.");
                }
            } catch (ProjectException | IllegalArgumentException exception) {
                output.println("Operation failed: " + exception.getMessage());
            }
        }
        output.println("Goodbye.");
    }

    private void printMenu() {
        output.println();
        output.println("========================================");
        output.println("    SKILL-GAP AND UPSKILLING PLATFORM");
        output.println("========================================");
        output.println("1. Employee Management");
        output.println("2. Role Management");
        output.println("3. Skill Management");
        output.println("4. Employee Skill Management");
        output.println("5. Reports and Analytics");
        output.println("6. Course Management");
        output.println("7. Course Enrolment");
        output.println("0. Exit");
    }

    public static void main(String[] args) {
        new MainModule(new Scanner(System.in)).run();
    }
}
