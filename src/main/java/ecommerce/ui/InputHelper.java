package ecommerce.ui;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Pattern;

/**
 * Crash-proof console input. EVERY read in the app must go through this class.
 * All methods re-prompt on invalid input; none of them throws on bad user data.
 * Typing {@value #BACK} on a String/number prompt returns {@code null} so the caller can go back.
 */
public final class InputHelper {
    /** Keyword that lets a user cancel the current prompt. */
    public static final String BACK = "0";

    /** Email format, e.g. ali.veli@mail.com. */
    public static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    /** Username: 3-20 letters, digits or _. */
    public static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    /** Name/surname: 2-60 letters (Turkish letters allowed), spaces, ' or -. */
    public static final Pattern NAME = Pattern.compile("^[\\p{L} '-]{2,60}$");
    /** Password: at least 4 characters (seed users have 4-char passwords). */
    public static final Pattern PASSWORD = Pattern.compile("^.{4,}$");

    private static final Scanner SCANNER = new Scanner(System.in, StandardCharsets.UTF_8);

    static {
        // Make Turkish letters print correctly on every terminal.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
    }

    private InputHelper() { }

    /**
     * Reads a raw line (never null). Ends the program if the input is closed.
     *
     * @param prompt prompt text
     * @return trimmed line
     */
    public static String readLine(String prompt) {
        System.out.print(ConsoleUI.paint(ConsoleUI.CYAN, prompt));
        if (!SCANNER.hasNextLine()) {          // input closed (Ctrl+D): leave politely instead of looping
            ConsoleUI.shutdownAnimation();
            System.exit(0);
        }
        return SCANNER.nextLine().trim();
    }

    /**
     * Reads a non-empty string.
     *
     * @param prompt prompt text
     * @return the text, or null if the user typed {@value #BACK}
     */
    public static String readNonEmpty(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (BACK.equals(s)) { return null; }
            if (!s.isEmpty()) { return s; }
            ConsoleUI.error("Input cannot be empty. Type " + BACK + " to go back.");
        }
    }

    /**
     * Reads text until it matches a format (VALIDATION happens here, so it never throws).
     *
     * @param prompt prompt with a format hint, e.g. "E-mail (e.g. ali@mail.com, 0 = back): "
     * @param format one of the patterns above
     * @param error  message shown when the format is wrong
     * @return valid text, or null if the user typed {@value #BACK}
     */
    public static String readMatching(String prompt, Pattern format, String error) {
        while (true) {
            String s = readNonEmpty(prompt);
            if (s == null || format.matcher(s).matches()) { return s; }
            ConsoleUI.error(error);
        }
    }

    /**
     * Reads an integer in [min, max]. Used for menu choices.
     *
     * @param prompt prompt text
     * @param min    lowest valid value
     * @param max    highest valid value
     * @return valid integer
     */
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String s = readLine(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) { return v; }
                ConsoleUI.error("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleUI.error("'" + s + "' is not a valid whole number.");
            }
        }
    }

    /**
     * Reads a whole number in [min, max]; ENTER keeps {@code keep}.
     *
     * @param prompt prompt text
     * @param min    lowest valid value
     * @param max    highest valid value
     * @param keep   value returned on ENTER
     * @return valid integer
     */
    public static int readInt(String prompt, int min, int max, int keep) {
        while (true) {
            String s = readLine(prompt);
            if (s.isEmpty()) { return keep; }
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) { return v; }
                ConsoleUI.error("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                ConsoleUI.error("'" + s + "' is not a valid whole number.");
            }
        }
    }

    /**
     * Reads a decimal in [min, max] (prices, VAT). Accepts "12.5" and "12,5".
     *
     * @param prompt prompt text with an example
     * @param min    lowest valid value
     * @param max    highest valid value
     * @param keep   value returned on ENTER, or null if ENTER is not allowed
     * @return valid value with 2 decimals
     */
    public static BigDecimal readDecimal(String prompt, String min, String max, BigDecimal keep) {
        BigDecimal lo = new BigDecimal(min);
        BigDecimal hi = new BigDecimal(max);
        while (true) {
            String s = readLine(prompt).replace(',', '.');
            if (s.isEmpty() && keep != null) { return keep; }
            try {
                BigDecimal v = new BigDecimal(s);
                if (v.compareTo(lo) >= 0 && v.compareTo(hi) <= 0 && v.scale() <= 2) { return v.setScale(2); }
                ConsoleUI.error("Enter a value between " + min + " and " + max + " with at most 2 decimals.");
            } catch (NumberFormatException e) {
                ConsoleUI.error("'" + s + "' is not a valid number (example: 149.90).");
            }
        }
    }

    /**
     * Reads text; ENTER keeps the current value.
     *
     * @param label   field name
     * @param current current value
     * @return new or current value
     */
    public static String readOrKeep(String label, String current) {
        String s = readLine(label + " [" + current + "] (ENTER = keep): ");
        return s.isEmpty() ? current : s;
    }

    /**
     * Asks a yes/no question.
     *
     * @param prompt question
     * @return true for y/e (evet), false for n/h (hayır)
     */
    public static boolean confirm(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes") || s.equals("e") || s.equals("evet")) { return true; }
            if (s.equals("n") || s.equals("no") || s.equals("h") || s.equals("hayır")) { return false; }
            ConsoleUI.error("Please answer y or n.");
        }
    }

    /** Waits for ENTER. */
    public static void pause() { readLine("\nPress ENTER to continue..."); }

    /**
     * Reads a password (echo hidden when a real console is available).
     *
     * @param prompt prompt text
     * @return the password (may be empty)
     */
    public static String readPassword(String prompt) {
        if (System.console() != null) {
            char[] pw = System.console().readPassword(ConsoleUI.CYAN + prompt + ConsoleUI.RESET);
            return pw == null ? "" : new String(pw);
        }
        return readLine(prompt);
    }
}
