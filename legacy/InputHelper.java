// ============================================================
// InputHelper.java
// Centralised input validation — requirement #5.
// All user input goes through here to prevent crashes.
// ============================================================

import java.util.Scanner;

public class InputHelper {

    private static final Scanner sc = new Scanner(System.in);

    // ---- Read a non-empty string ----
    public static String getString(String prompt) {
        String value = "";
        while (value.trim().isEmpty()) {
            System.out.print(prompt);
            value = sc.nextLine();
            if (value.trim().isEmpty())
                System.out.println("  [!] Input cannot be empty. Try again.");
        }
        return value.trim();
    }

    // ---- Read an optional string (can be empty — returns defaultVal) ----
    public static String getOptionalString(String prompt, String defaultVal) {
        System.out.print(prompt + " [" + defaultVal + "]: ");
        String value = sc.nextLine().trim();
        return value.isEmpty() ? defaultVal : value;
    }

    // ---- Read a positive integer ----
    public static int getPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(raw);
                if (v > 0) return v;
                System.out.println("  [!] Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a whole number.");
            }
        }
    }

    // ---- Read an integer >= 0 ----
    public static int getNonNegativeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(raw);
                if (v >= 0) return v;
                System.out.println("  [!] Value cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a whole number.");
            }
        }
    }

    // ---- Read a positive double ----
    public static double getPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(raw);
                if (v > 0) return v;
                System.out.println("  [!] Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a number (e.g. 9.99).");
            }
        }
    }

    // ---- Read a double between 0 and 100 (for discount) ----
    public static double getDiscount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(raw);
                if (v >= 0 && v <= 100) return v;
                System.out.println("  [!] Discount must be between 0 and 100.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Please enter a number (e.g. 10.0).");
            }
        }
    }

    // ---- Read a menu choice integer ----
    public static int getMenuChoice(int min, int max) {
        while (true) {
            System.out.print("  Enter choice [" + min + "-" + max + "]: ");
            String raw = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(raw);
                if (v >= min && v <= max) return v;
                System.out.println("  [!] Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid input. Enter a number.");
            }
        }
    }

    // ---- Yes / No confirmation ----
    public static boolean confirm(String prompt) {
        while (true) {
            System.out.print(prompt + " (y/n): ");
            String ans = sc.nextLine().trim().toLowerCase();
            if (ans.equals("y") || ans.equals("yes")) return true;
            if (ans.equals("n") || ans.equals("no"))  return false;
            System.out.println("  [!] Please type y or n.");
        }
    }

    // ---- Validate email format (basic check) ----
    public static String getEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (value.contains("@") && value.contains(".") && value.length() > 5)
                return value;
            System.out.println("  [!] Please enter a valid email address.");
        }
    }

    // ---- Validate phone (digits only, 7-15 chars) ----
    public static String getPhone(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = sc.nextLine().trim();
            if (value.matches("[0-9+\\-]{7,15}"))
                return value;
            System.out.println("  [!] Phone must be 7-15 digits (numbers, +, - allowed).");
        }
    }

    // ---- Raw line (for search / free input) ----
    public static String getRawLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
