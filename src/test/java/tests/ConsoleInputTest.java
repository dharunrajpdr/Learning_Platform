package tests;

import main.ConsoleInput;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConsoleInputTest {
    @Test
    void retriesInvalidIntegerAndRejectsOutOfRangeSkillLevel() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ConsoleInput input = new ConsoleInput(
                new Scanner("abc\n0\n6\n5\n"), new PrintStream(output));

        assertEquals(5, input.readSkillLevel("Level: "));
        String prompts = output.toString();
        org.junit.jupiter.api.Assertions.assertTrue(prompts.contains("Enter a whole number."));
        org.junit.jupiter.api.Assertions.assertTrue(prompts.contains(
                "Skill level must be between 1 and 5."));
    }

    @Test
    void reportsUnexpectedEndOfInput() {
        ConsoleInput input = new ConsoleInput(
                new Scanner(""), new PrintStream(new ByteArrayOutputStream()));

        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalStateException.class, () -> input.readInt("Choice: "));
    }
}
