package tests;

import main.MainModule;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainModuleTest {
    @Test
    void displaysCoreMenusAndExitsCleanly() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MainModule module = new MainModule(
                new Scanner("0\n"), new PrintStream(output));

        module.run();

        assertTrue(output.toString().contains("Employee Management"));
        assertTrue(output.toString().contains("Employee Skill Management"));
        assertTrue(output.toString().contains("Reports and Analytics"));
        assertTrue(output.toString().contains("Course Management"));
        assertTrue(output.toString().contains("Course Enrolment"));
        assertTrue(output.toString().contains("Goodbye."));
    }

    @Test
    void rejectsUnknownTopLevelMenuOption() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MainModule module = new MainModule(
                new Scanner("9\n0\n"), new PrintStream(output));

        module.run();

        assertTrue(output.toString().contains("Choose an option from 0 to 7."));
    }

    @Test
    void navigatesToReportsCoursesAndEnrolmentsWithoutDatabaseOperations() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MainModule module = new MainModule(
                new Scanner("5\n0\n6\n0\n7\n0\n0\n"), new PrintStream(output));

        module.run();

        assertTrue(output.toString().contains("Employee skill-gap analysis"));
        assertTrue(output.toString().contains("Course Management"));
        assertTrue(output.toString().contains("Course Enrolment"));
        assertTrue(output.toString().contains("Goodbye."));
    }
}
