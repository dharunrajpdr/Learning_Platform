package main;

import java.io.PrintStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;
    private final PrintStream output;

    public ConsoleInput(Scanner scanner, PrintStream output) {
        this.scanner = scanner;
        this.output = output;
    }

    public String readRequiredText(String prompt) {
        while (true) {
            output.print(prompt);
            String value = nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            output.println("A value is required.");
        }
    }

    public String readOptionalText(String prompt) {
        output.print(prompt);
        String value = nextLine().trim();
        return value.isEmpty() ? null : value;
    }

    public int readInt(String prompt) {
        while (true) {
            output.print(prompt);
            String value = nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                output.println("Enter a whole number.");
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            output.println("Enter a number greater than zero.");
        }
    }

    public int readSkillLevel(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 1 && value <= 5) {
                return value;
            }
            output.println("Skill level must be between 1 and 5.");
        }
    }

    public LocalDate readDate(String prompt) {
        while (true) {
            output.print(prompt);
            try {
                return LocalDate.parse(nextLine().trim());
            } catch (DateTimeParseException exception) {
                output.println("Enter a valid date in YYYY-MM-DD format.");
            }
        }
    }

    private String nextLine() {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Console input ended unexpectedly.");
        }
        return scanner.nextLine();
    }
}
