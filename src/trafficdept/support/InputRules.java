package trafficdept.support;

/**
 * Checks what the user typed before the client opens a socket.
 *
 * Stopping a blank or misshapen entry at this point spares the server a search for
 * something that was never capable of existing, and it hands the user a sentence
 * that names the real fault. Task 2 item (v) asks for these messages, and they
 * are a different thing from Task 3 item (ix): this class rejects input that is the
 * wrong shape, while the server reports input that is well formed but not on file.
 */
public class InputRules {

    /** Licence numbers in the DRIVER table are seven digits. */
    private static final int LICENSE_LENGTH = 7;

    /** Violation codes are three letters followed by two digits, such as SPD12. */
    private static final int CODE_LENGTH = 5;

    /**
     * Returns null when the licence number is acceptable, otherwise the message to
     * show the user. Returning the message instead of a boolean keeps the reason
     * attached to the decision, so the caller does not have to guess which rule failed.
     */
    public static String checkLicenseNumber(String entered) {
        if (entered == null || entered.trim().isEmpty()) {
            return "Licence number cannot be left empty.";
        }
        String value = entered.trim();
        if (value.length() != LICENSE_LENGTH) {
            return "Licence number must be exactly " + LICENSE_LENGTH
                    + " digits. You typed " + value.length() + ".";
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return "Licence number must contain digits only. '"
                        + value.charAt(i) + "' is not a digit.";
            }
        }
        return null;   // nothing wrong with it
    }

    /** Same idea for the violation code: three letters then two digits. */
    public static String checkViolationCode(String entered) {
        if (entered == null || entered.trim().isEmpty()) {
            return "Violation code cannot be left empty.";
        }
        String value = entered.trim().toUpperCase();
        if (value.length() != CODE_LENGTH) {
            return "Violation code must be " + CODE_LENGTH
                    + " characters, for example SPD12.";
        }
        for (int i = 0; i < 3; i++) {
            if (!Character.isLetter(value.charAt(i))) {
                return "The first three characters of the violation code must be letters.";
            }
        }
        for (int i = 3; i < CODE_LENGTH; i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return "The last two characters of the violation code must be digits.";
            }
        }
        return null;
    }

    /** Tidies an entry into the form the database stores, once it has passed the checks. */
    public static String tidy(String entered) {
        return entered == null ? "" : entered.trim().toUpperCase();
    }
}
