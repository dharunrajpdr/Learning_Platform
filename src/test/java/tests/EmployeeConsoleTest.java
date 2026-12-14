package tests;

import dao.IEmployeeService;
import dao.IRoleService;
import entity.Employee;
import entity.Role;
import main.ConsoleInput;
import main.EmployeeConsole;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeConsoleTest {
    @Test
    void showsRolesAndRepromptsWhenRegistrationUsesUnknownRoleId() throws Exception {
        IEmployeeService employees = mock(IEmployeeService.class);
        IRoleService roles = mock(IRoleService.class);
        when(roles.findAll()).thenReturn(List.of(
                new Role(1, "Software Engineer", "Builds software."),
                new Role(2, "Team Lead", "Leads a team.")));
        when(employees.create(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setEmployeeId(10);
            return employee;
        });

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        EmployeeConsole console = new EmployeeConsole(
                new ConsoleInput(
                        new java.util.Scanner(
                                "1\nDJ\nP\ndj@gmail.com\n\n12\n1\n2023-04-05\n0\n"),
                        new PrintStream(output)),
                new PrintStream(output), employees, roles);

        console.run();

        verify(employees).create(org.mockito.ArgumentMatchers.argThat(
                employee -> employee.getRoleId() == 1
                        && employee.getHireDate().equals(LocalDate.of(2023, 4, 5))));
        assertTrue(output.toString().contains("#1 Software Engineer"));
        assertTrue(output.toString().contains("Role not found. Choose an ID from the available roles."));
        assertTrue(output.toString().contains("Created employee #10"));
    }

    @Test
    void doesNotRegisterWhenNoRolesExist() throws Exception {
        IEmployeeService employees = mock(IEmployeeService.class);
        IRoleService roles = mock(IRoleService.class);
        when(roles.findAll()).thenReturn(List.of());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        EmployeeConsole console = new EmployeeConsole(
                new ConsoleInput(new java.util.Scanner(
                        "1\nDJ\nP\ndj@gmail.com\n\n0\n"), new PrintStream(output)),
                new PrintStream(output), employees, roles);

        assertThrows(IllegalArgumentException.class, console::run);

        verify(employees, org.mockito.Mockito.never()).create(any(Employee.class));
    }
}
