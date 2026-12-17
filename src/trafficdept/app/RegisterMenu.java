package trafficdept.app;

import trafficdept.data.ViolationDetails;
import trafficdept.support.ConsoleIO;
import trafficdept.support.InputRules;
import trafficdept.support.ViolationRegister;

/**
 * Task 4. A menu-driven program that maintains the violation register.
 *
 * The program stands alone. Nothing in it reaches for a port or a connection, so a
 * machine with a JDK is the whole requirement and a demonstration needs no server
 * started beforehand.
 *
 * The register begins with the same five violation types that were inserted into
 * the VIOLATION table in Task 1, so the figures on screen match the database, and
 * anything the user adds during the session stays in memory only.
 */
public class RegisterMenu {

    public static void main(String[] args) {
        ConsoleIO screen = new ConsoleIO();

        // (i) Create the object of the utility class for this scenario.
        ViolationRegister register = new ViolationRegister();
        loadStartingEntries(register);

        screen.banner("traffic department - violation register",
                "Utility class menu, Task 4",
                "Aalya Mohammed Nasser Al Rashdi  .  24F25845");

        boolean running = true;
        while (running) {
            showMenu(screen);
            int choice = screen.askWholeNumber("Choose an option (1-5): ", 1, 5);

            switch (choice) {
                case 1:
                    addEntry(screen, register);     // (ii) add via keyboard
                    break;
                case 2:
                    showOneEntry(screen, register); // (ii) display an element
                    break;
                case 3:
                    removeEntry(screen, register);  // (iii) remove an element
                    break;
                case 4:
                    listEverything(screen, register); // (iv) iterate
                    break;
                case 5:
                    running = false;
                    break;
                default:
                    // askWholeNumber already limits the range, so this is unreachable.
                    screen.note("That option does not exist.");
            }
        }

        screen.blank();
        screen.note("Register closed with " + register.size() + " violation type(s) held.");
    }

    /** The five rows that Task 1 inserted into the VIOLATION table. */
    private static void loadStartingEntries(ViolationRegister register) {
        register.add(new ViolationDetails("MOB05",
                "Using a mobile phone while the vehicle is in motion", 20.00, 1));
        register.add(new ViolationDetails("SBL03",
                "Driving without a fastened seat belt", 10.00, 2));
        register.add(new ViolationDetails("SPD12",
                "Exceeding the posted speed limit", 25.00, 3));
        register.add(new ViolationDetails("RLT08",
                "Entering a junction after the signal turned red", 35.00, 4));
        register.add(new ViolationDetails("RKL21",
                "Reckless driving that endangers other road users", 80.00, 8));
    }

    private static void showMenu(ConsoleIO screen) {
        screen.blank();
        screen.divider();
        screen.note("1. Add a violation type to the register");
        screen.note("2. Display one violation type by its code");
        screen.note("3. Remove a violation type from the register");
        screen.note("4. List the whole register");
        screen.note("5. Exit");
        screen.divider();
    }

    /**
     * (ii) Adds an element typed at the keyboard. Every field is checked before it
     * reaches the register, because a fine of minus ten rial or a blank code would
     * be accepted silently otherwise.
     */
    private static void addEntry(ConsoleIO screen, ViolationRegister register) {
        screen.blank();
        screen.note("New violation type");

        String code;
        while (true) {
            String typed = screen.ask("  Violation code (e.g. PRK07): ");
            String complaint = InputRules.checkViolationCode(typed);
            if (complaint == null) {
                code = InputRules.tidy(typed);
                break;
            }
            screen.note("  " + complaint);
        }

        String description;
        while (true) {
            description = screen.ask("  Description: ").trim();
            if (!description.isEmpty()) {
                break;
            }
            screen.note("  The description cannot be empty.");
        }

        double baseFine = readPositiveAmount(screen, "  Base fine in OMR: ");
        int basePoints = screen.askWholeNumber("  Base penalty points (0-12): ", 0, 12);

        boolean wasNew = register.add(
                new ViolationDetails(code, description, baseFine, basePoints));

        screen.blank();
        if (wasNew) {
            screen.note("Added " + code + ". The register now holds "
                    + register.size() + " violation type(s).");
        } else {
            screen.note("Code " + code + " was already on the register, so its "
                    + "details were replaced.");
        }
    }

    /** (ii) Displays a single element, found by its key. */
    private static void showOneEntry(ConsoleIO screen, ViolationRegister register) {
        screen.blank();
        String code = InputRules.tidy(screen.ask("  Violation code to display: "));
        ViolationDetails found = register.find(code);

        if (found == null) {
            screen.note("Nothing is filed under " + code + ".");
            return;
        }

        screen.blank();
        screen.field("Violation code", found.getViolationCode());
        screen.field("Description", found.getDescription());
        screen.money("Base fine", found.getBaseFine());
        screen.field("Base penalty points", found.getBasePenaltyPoints());
    }

    /** (iii) Removes an element and says whether anything was removed. */
    private static void removeEntry(ConsoleIO screen, ViolationRegister register) {
        screen.blank();
        String code = InputRules.tidy(screen.ask("  Violation code to remove: "));

        if (register.remove(code)) {
            screen.note("Removed " + code + ". " + register.size()
                    + " violation type(s) left on the register.");
        } else {
            screen.note("Code " + code + " is not on the register, so nothing was removed.");
        }
    }

    /** (iv) Iterates through the whole utility class. */
    private static void listEverything(ConsoleIO screen, ViolationRegister register) {
        screen.blank();
        if (register.isEmpty()) {
            screen.note("The register is empty.");
            return;
        }
        screen.note("Violation register, in code order:");
        register.printAll();
    }

    /** Reads an amount that has to be a number and cannot be negative. */
    private static double readPositiveAmount(ConsoleIO screen, String prompt) {
        while (true) {
            String typed = screen.ask(prompt).trim();
            try {
                double value = Double.parseDouble(typed);
                if (value < 0) {
                    screen.note("  A fine cannot be negative.");
                    continue;
                }
                return value;
            } catch (NumberFormatException notANumber) {
                screen.note("  '" + typed + "' is not an amount.");
            }
        }
    }
}
