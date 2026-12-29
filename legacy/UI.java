// ============================================================
// UI.java
// Shared console UI helpers — headers, lines, banners.
// Keeps formatting consistent across all manager classes.
// ============================================================

public class UI {

    private static final int WIDTH = 60;

    public static void clearScreen() {
        // Works on most terminals
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printLine(int len) {
        System.out.println("  " + "─".repeat(len));
    }

    public static void sectionHeader(String title) {
        System.out.println();
        System.out.println("  ╔" + "═".repeat(WIDTH - 2) + "╗");
        int pad = (WIDTH - 2 - title.length()) / 2;
        int rpad = (WIDTH - 2 - title.length()) - pad;
        System.out.println("  ║" + " ".repeat(pad) + title + " ".repeat(rpad) + "║");
        System.out.println("  ╚" + "═".repeat(WIDTH - 2) + "╝");
        System.out.println();
    }

    public static void mainBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║        ONLINE SHOPPING (PRODUCT ORDERING) SYSTEM     ║");
        System.out.println("  ║               Group 8  —  OOP Project                ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    public static void pressEnter() {
        System.out.print("\n  Press ENTER to continue...");
        try {
            System.in.read();
            new java.util.Scanner(System.in).nextLine();
        } catch (Exception ignored) {
        }
    }

    public static void showOOPNote(String concept, String explanation) {
        System.out.println("  [OOP:" + concept + "] " + explanation);
    }
}
