package ecommerce.ui;

import ecommerce.model.User;

/** Colors, headers, messages and the startup/shutdown animations. Animations: Person 1. */
public final class ConsoleUI {
    private ConsoleUI() { }

    /** Reset. */ public static final String RESET = "\u001B[0m";
    /** Bold. */ public static final String BOLD = "\u001B[1m";
    /** Red. */ public static final String RED = "\u001B[31m";
    /** Green. */ public static final String GREEN = "\u001B[32m";
    /** Yellow. */ public static final String YELLOW = "\u001B[33m";
    /** Blue. */ public static final String BLUE = "\u001B[34m";
    /** Magenta. */ public static final String MAGENTA = "\u001B[35m";
    /** Cyan. */ public static final String CYAN = "\u001B[36m";
    /** Gray. */ public static final String GRAY = "\u001B[90m";

    private static final int WIDTH = 70;

    /**
     * @param color one of the color constants
     * @param text  text
     * @return colored text
     */
    public static String paint(String color, String text) { return color + text + RESET; }

    /** Clears the terminal. */
    public static void clear() {
        System.out.print("\u001B[H\u001B[2J");
        System.out.flush();
    }

    /**
     * Boxed header; shows the user's "Name Surname" and role when logged in.
     *
     * @param title menu title
     * @param user  logged-in user or null
     */
    public static void header(String title, User user) {
        String line = "═".repeat(WIDTH);
        System.out.println(paint(MAGENTA, "╔" + line + "╗"));
        if (user != null) { boxLine(BOLD + YELLOW, "👤 " + user.getFullName() + "  [" + user.getRole() + "]"); }
        boxLine(BOLD + CYAN, title);
        System.out.println(paint(MAGENTA, "╚" + line + "╝"));
    }

    private static void boxLine(String color, String text) {
        System.out.println(paint(MAGENTA, "║ ") + paint(color, pad(text, WIDTH - 2)) + paint(MAGENTA, " ║"));
    }

    /** @param msg success message */ public static void success(String msg) { System.out.println(paint(GREEN, "✔ " + msg)); }
    /** @param msg error message */ public static void error(String msg) { System.out.println(paint(RED, "✖ " + msg)); }
    /** @param msg info message */ public static void info(String msg) { System.out.println(paint(YELLOW, "ℹ " + msg)); }

    /**
     * @param number option number
     * @param label  option text
     */
    public static void option(int number, String label) {
        System.out.println("  " + paint(BOLD + GREEN, "[" + number + "]") + " " + label);
    }

    /**
     * Pads or cuts text to a fixed width (for tables).
     *
     * @param s     text
     * @param width width
     * @return text of exactly {@code width} chars
     */
    public static String pad(String s, int width) {
        if (s == null) { s = ""; }
        return s.length() > width ? s.substring(0, width - 1) + "…" : String.format("%-" + width + "s", s);
    }

    private static final String[] LOGO = {
        "  ____  _                  _____ _____ ",
        " / ___|| |__   ___  _ __  |_   _|_   _|",
        " \\___ \\| '_ \\ / _ \\| '_ \\   | |   | |  ",
        "  ___) | | | | (_) | |_) |  | |   | |  ",
        " |____/|_| |_|\\___/| .__/   |_|   |_|  ",
        "                   |_|                 "
    };

    /** Startup animation (Person 1 may improve it). */
    public static void startupAnimation() {
        clear();
        String[] colors = {RED, YELLOW, GREEN, CYAN, BLUE, MAGENTA};
        for (int i = 0; i < LOGO.length; i++) { System.out.println(paint(colors[i], LOGO[i])); sleep(120); }
        System.out.print(paint(GRAY, "\nLoading "));
        for (int i = 0; i < 20; i++) { System.out.print(paint(GREEN, "█")); sleep(40); }
        System.out.println();
    }

    /** Shutdown animation (Person 1 may improve it). */
    public static void shutdownAnimation() {
        System.out.println();
        "Görüşmek üzere! Goodbye! 👋".codePoints()      // code points, so the emoji is not split in half
                .forEach(cp -> { System.out.print(paint(YELLOW, Character.toString(cp))); sleep(50); });
        System.out.println();
    }

    /**
     * @param amount money
     * @return e.g. "1,234.50 TL"
     */
    public static String money(java.math.BigDecimal amount) {
        return String.format(java.util.Locale.US, "%,.2f TL", amount);
    }

    /**
     * Waits a little (for animations).
     *
     * @param ms milliseconds
     */
    public static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
