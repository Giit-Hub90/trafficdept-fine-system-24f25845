package trafficdept.app;

import trafficdept.net.RequestSender;
import trafficdept.support.ConsoleIO;
import trafficdept.support.InputRules;

/**
 * The client program an officer runs to issue a violation notice. Task 2 item (vii).
 *
 * There is no window anywhere in this program, which is what the brief requires.
 * The main method collects the two entries, checks them, then creates and starts
 * the thread that does the talking.
 */
public class ClientLauncher {

    public static void main(String[] args) {
        ConsoleIO screen = new ConsoleIO();

        screen.banner("traffic department - violation notice terminal",
                "Client program, Task 2",
                "Aalya Mohammed Nasser Al Rashdi  .  24F25845");

        boolean issueAnother = true;
        while (issueAnother) {

            // (v) Validation happens before any socket is opened. An entry of the
            // wrong shape is rejected here with a message that names the problem,
            // and the server is never troubled with it.
            String licenseNumber = readValidLicence(screen);
            String violationCode = readValidCode(screen);

            screen.blank();
            screen.note("Contacting the server.");

            // (vii) Create the Thread object and start it. The client work runs on
            // that thread, not on main.
            RequestSender sender = new RequestSender(licenseNumber, violationCode, screen);
            sender.start();

            try {
                // Waiting for the thread means the next prompt cannot appear in the
                // middle of the printed notice.
                sender.join();
            } catch (InterruptedException interrupted) {
                screen.note("The request was interrupted before it finished.");
                Thread.currentThread().interrupt();
            }

            screen.blank();
            String answer = screen.ask("Issue another notice? (y/n): ").trim();
            issueAnother = answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
            screen.blank();
        }

        screen.note("Client closed. Thank you.");
    }

    /** Keeps asking until the licence number is the right shape. */
    private static String readValidLicence(ConsoleIO screen) {
        while (true) {
            String typed = screen.ask("Enter the 7-digit licence number: ");
            String complaint = InputRules.checkLicenseNumber(typed);
            if (complaint == null) {
                return InputRules.tidy(typed);
            }
            screen.note("Invalid entry. " + complaint);
        }
    }

    /** Same for the violation code, for example SPD12. */
    private static String readValidCode(ConsoleIO screen) {
        while (true) {
            String typed = screen.ask("Enter the violation code (e.g. SPD12): ");
            String complaint = InputRules.checkViolationCode(typed);
            if (complaint == null) {
                return InputRules.tidy(typed);
            }
            screen.note("Invalid entry. " + complaint);
        }
    }
}
