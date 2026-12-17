package trafficdept.support;

import java.util.Scanner;

/**
 * Keyboard reading and screen layout for the console programs.
 *
 * The client has no window of any kind, which is what the brief asks for, so the
 * only thing standing between the user and a wall of plain text is this class. I
 * kept the printing in one place so the client, the server log and the Task 4 menu
 * all line up the same way instead of each inventing its own spacing.
 */
public class ConsoleIO {

    private static final int LABEL_WIDTH = 26;
    private static final int WIDTH = 64;
    private final Scanner keyboard;

    public ConsoleIO() {
        this.keyboard = new Scanner(System.in);
    }

    /** Shows the prompt and returns whatever was typed, without trimming it yet. */
    public String ask(String prompt) {
        System.out.print(prompt);
        return keyboard.hasNextLine() ? keyboard.nextLine() : "";
    }

    /** Reads a whole number, asking again until one arrives. Used by the Task 4 menu. */
    public int askWholeNumber(String prompt, int lowest, int highest) {
        while (true) {
            String typed = ask(prompt).trim();
            try {
                int value = Integer.parseInt(typed);
                if (value < lowest || value > highest) {
                    System.out.println("  Please enter a number between "
                            + lowest + " and " + highest + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException notANumber) {
                // Parsing failed, so the user typed letters or left it blank.
                System.out.println("  '" + typed + "' is not a whole number.");
            }
        }
    }

    /**
     * Draws the opening box a program shows once, when it starts.
     *
     * The title and the lines under it sit inside one frame so the first thing on
     * screen is a single block rather than text floating between two rules. The
     * frame is built from plain keyboard characters, because a lab machine running
     * the default code page turns anything fancier into question marks.
     */
    public void banner(String title, String... lines) {
        System.out.println();
        System.out.println(frame());
        System.out.println(row(title.toUpperCase()));
        if (lines.length > 0) {
            System.out.println(row(""));
            for (String line : lines) {
                System.out.println(row(line));
            }
        }
        System.out.println(frame());
        System.out.println();
    }

    /** A section title inside a running program, underlined to its own length. */
    public void heading(String text) {
        String title = text.toUpperCase();
        System.out.println();
        System.out.println("  " + title);
        StringBuilder rule = new StringBuilder("  ");
        for (int i = 0; i < title.length(); i++) {
            rule.append('-');
        }
        System.out.println(rule.toString());
    }

    public void divider() {
        System.out.println(line('.'));
    }

    private String frame() {
        StringBuilder bar = new StringBuilder("+");
        for (int i = 0; i < WIDTH - 2; i++) {
            bar.append('-');
        }
        return bar.append('+').toString();
    }

    private String row(String text) {
        StringBuilder cell = new StringBuilder("| ").append(text);
        while (cell.length() < WIDTH - 1) {
            cell.append(' ');
        }
        return cell.append('|').toString();
    }

    /** Prints a label and its value in two aligned columns. */
    public void field(String label, String value) {
        StringBuilder padded = new StringBuilder("  " + label);
        while (padded.length() < LABEL_WIDTH) {
            padded.append(' ');
        }
        System.out.println(padded + ": " + value);
    }

    public void field(String label, int value) {
        field(label, String.valueOf(value));
    }

    /** Money always shows two decimals and names the currency. */
    public void money(String label, double amount) {
        field(label, String.format("%.2f OMR", amount));
    }

    public void note(String text) {
        System.out.println("  " + text);
    }

    public void blank() {
        System.out.println();
    }

    private String line(char character) {
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < 64; i++) {
            bar.append(character);
        }
        return bar.toString();
    }
}
