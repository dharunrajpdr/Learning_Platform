package main;

import dao.IEmployeeSkillService;
import entity.EmployeeSkill;
import exception.ProjectException;

import java.io.PrintStream;
import java.time.LocalDateTime;

public class EmployeeSkillConsole {
    private final ConsoleInput input;
    private final PrintStream output;
    private final IEmployeeSkillService service;

    public EmployeeSkillConsole(
            ConsoleInput input, PrintStream output, IEmployeeSkillService service) {
        this.input = input;
        this.output = output;
        this.service = service;
    }

    public void run() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nEmployee Skill Management");
            output.println("1. Add employee skill");
            output.println("2. View employee skill profile");
            output.println("3. Update employee skill level");
            output.println("4. Remove employee skill");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> add();
                case 2 -> list();
                case 3 -> update();
                case 4 -> remove();
                case 0 -> running = false;
                default -> output.println("Invalid employee skill menu option.");
            }
        }
    }

    private void add() throws ProjectException {
        EmployeeSkill skill = readSkill();
        service.add(skill);
        output.println("Employee skill added.");
    }

    private void list() throws ProjectException {
        int employeeId = input.readPositiveInt("Employee id: ");
        for (EmployeeSkill skill : service.findByEmployeeId(employeeId)) {
            output.printf("Skill %d | level %d | updated %s%n",
                    skill.getSkillId(), skill.getCurrentLevel(), skill.getLastUpdated());
        }
    }

    private void update() throws ProjectException {
        EmployeeSkill skill = readSkill();
        service.update(skill);
        output.println("Employee skill updated.");
    }

    private void remove() throws ProjectException {
        int employeeId = input.readPositiveInt("Employee id: ");
        int skillId = input.readPositiveInt("Skill id: ");
        output.println(service.remove(employeeId, skillId)
                ? "Employee skill removed." : "Employee skill not found.");
    }

    private EmployeeSkill readSkill() {
        int employeeId = input.readPositiveInt("Employee id: ");
        int skillId = input.readPositiveInt("Skill id: ");
        int level = input.readSkillLevel("Skill level (1-5): ");
        return new EmployeeSkill(employeeId, skillId, level, LocalDateTime.now());
    }
}
