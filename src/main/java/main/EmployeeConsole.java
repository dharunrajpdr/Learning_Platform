package main;

import dao.IEmployeeService;
import entity.Employee;
import exception.ProjectException;

import java.io.PrintStream;
import java.time.LocalDate;

public class EmployeeConsole {
    private final ConsoleInput input;
    private final PrintStream output;
    private final IEmployeeService service;

    public EmployeeConsole(ConsoleInput input, PrintStream output, IEmployeeService service) {
        this.input = input;
        this.output = output;
        this.service = service;
    }

    public void run() throws ProjectException {
        boolean running = true;
        while (running) {
            output.println("\nEmployee Management");
            output.println("1. Register employee");
            output.println("2. List employees");
            output.println("3. Update employee");
            output.println("4. Delete employee");
            output.println("5. Assign employee role");
            output.println("0. Back");
            switch (input.readInt("Choose an option: ")) {
                case 1 -> create();
                case 2 -> list();
                case 3 -> update();
                case 4 -> delete();
                case 5 -> assignRole();
                case 0 -> running = false;
                default -> output.println("Invalid employee menu option.");
            }
        }
    }

    private void create() throws ProjectException {
        Employee employee = readEmployee(0);
        output.println("Created employee #" + service.create(employee).getEmployeeId());
    }

    private void list() throws ProjectException {
        for (Employee employee : service.findAll()) {
            print(employee);
        }
    }

    private void update() throws ProjectException {
        int id = input.readPositiveInt("Employee id: ");
        Employee existing = service.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found."));
        Employee updated = readEmployee(existing.getEmployeeId());
        output.println("Updated employee #" + service.update(updated).getEmployeeId());
    }

    private void delete() throws ProjectException {
        int id = input.readPositiveInt("Employee id: ");
        output.println(service.delete(id) ? "Employee deleted." : "Employee not found.");
    }

    private void assignRole() throws ProjectException {
        int employeeId = input.readPositiveInt("Employee id: ");
        int roleId = input.readPositiveInt("Role id: ");
        service.assignRole(employeeId, roleId);
        output.println("Role assigned.");
    }

    private Employee readEmployee(int employeeId) {
        String firstName = input.readRequiredText("First name: ");
        String lastName = input.readRequiredText("Last name: ");
        String email = input.readRequiredText("Email: ");
        String phone = input.readOptionalText("Phone (optional): ");
        int roleId = input.readPositiveInt("Role id: ");
        LocalDate hireDate = input.readDate("Hire date (YYYY-MM-DD): ");
        return new Employee(employeeId, firstName, lastName, email,
                phone, roleId, hireDate);
    }

    private void print(Employee employee) {
        output.printf("#%d %s %s | %s | role %d | hired %s%n",
                employee.getEmployeeId(), employee.getFirstName(),
                employee.getLastName(), employee.getEmail(),
                employee.getRoleId(), employee.getHireDate());
    }
}
