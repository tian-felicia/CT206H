package com.cafeteria.util;

import java.math.BigDecimal;
import java.util.Scanner;

public class InputUtil {

    private static final Scanner SCANNER = new Scanner(System.in);

    private InputUtil() {
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    public static String readNonEmptyString(String prompt) {
        while (true) {
            String value = readString(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Khong duoc de trong. Vui long nhap lai!");
        }
    }

    public static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap mot so nguyen hop le!");
            }
        }
    }

    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.printf("Vui long nhap so trong khoang [%d - %d]!%n", min, max);
        }
    }

    public static BigDecimal readPositiveBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                BigDecimal value = new BigDecimal(line);
                if (value.compareTo(BigDecimal.ZERO) >= 0) {
                    return value;
                }
                System.out.println("Gia tri phai >= 0!");
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap mot so hop le (VD: 25000)!");
            }
        }
    }

    public static boolean readConfirmation(String prompt) {
        while (true) {
            String input = readString(prompt + " (y/n): ").toLowerCase();
            if ("y".equals(input) || "yes".equals(input)) {
                return true;
            }
            if ("n".equals(input) || "no".equals(input)) {
                return false;
            }
            System.out.println("Vui long nhap 'y' hoac 'n'!");
        }
    }

    public static void pressEnterToContinue() {
        System.out.print("\nNhan Enter de tiep tuc...");
        SCANNER.nextLine();
    }
}
