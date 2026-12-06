package main;

import dao.EmployeeService;
import dao.EmployeeSkillService;
import dao.RoleService;
import dao.RoleSkillRequirementService;
import dao.SkillService;
import exception.ProjectException;

import java.io.PrintStream;
import java.util.Scanner;

public class MainModule {
    private final ConsoleInput input;
    private final PrintStream output;
    private final EmployeeConsole employees;
    private final ReferenceDataConsole referenceData;
    private final EmployeeSkillConsole employeeSkills;

    public MainModule(Scanner scanner) {
        this(scanner, System.out);
    }

    public MainModule(Scanner scanner, PrintStream output) {
        this.output = output;
        input = new ConsoleInput(scanner, output);
        employees = new EmployeeConsole(
                input, output, new EmployeeService());
        referenceData = new ReferenceDataConsole(
                input, output, new RoleService(),
                new SkillService(), new RoleSkillRequirementService());
        employeeSkills = new EmployeeSkillConsole(
                input, output, new EmployeeSkillService());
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
                    case 0 -> running = false;
                    default -> output.println("Choose an option from 0 to 4.");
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
        output.println("0. Exit");
    }

    public static void main(String[] args) {
        new MainModule(new Scanner(System.in)).run();
    }
}
