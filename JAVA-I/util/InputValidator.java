package util;

import java.math.BigDecimal;
import java.util.Scanner;

public class InputValidator {
    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Error: Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid number. Please enter an integer.");
            }
        }
    }

    public static BigDecimal readBigDecimal(Scanner scanner, String prompt, BigDecimal min) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                BigDecimal value = new BigDecimal(input);
                if (min == null || value.compareTo(min) >= 0) {
                    return value;
                }
                System.out.println("Error: Value must be at least " + min + ".");
            } catch (Exception e) {
                System.out.println("Error: Invalid decimal amount. Please try again.");
            }
        }
    }

    public static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Error: Input cannot be empty.");
        }
    }
}
