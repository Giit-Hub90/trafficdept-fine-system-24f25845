package trafficdept.support;

import java.util.ArrayList;
import java.util.Iterator;

import trafficdept.data.ViolationDetails;

/**
 * The violation register used by the Task 4 menu, held in an ArrayList.
 *
 * ArrayList is the utility class here because the register is a plain list of
 * violation types that grows when one is added and shrinks when one is removed.
 * The four operations the task asks for map onto it directly: add puts an item at
 * the end, a search by code finds one, remove takes one out, and an Iterator walks
 * the whole list.
 *
 * The list is kept inside this class instead of being used straight from the menu,
 * so the menu works with violations and codes rather than with list positions.
 */
public class ViolationRegister {

    private final ArrayList<ViolationDetails> register = new ArrayList<>();

    /**
     * Adds a violation type, or replaces the one already filed under the same code.
     * Returns true when the code was new, so the menu can say whether it created an
     * entry or overwrote one rather than doing either silently.
     */
    public boolean add(ViolationDetails violation) {
        int existing = indexOf(violation.getViolationCode());
        if (existing >= 0) {
            register.set(existing, violation);
            return false;
        }
        register.add(violation);
        return true;
    }

    /** Returns the violation filed under that code, or null if there is none. */
    public ViolationDetails find(String violationCode) {
        int position = indexOf(violationCode);
        return position < 0 ? null : register.get(position);
    }

    /** Removes one entry and reports whether anything was actually there. */
    public boolean remove(String violationCode) {
        int position = indexOf(violationCode);
        if (position < 0) {
            return false;
        }
        register.remove(position);
        return true;
    }

    public boolean isEmpty() {
        return register.isEmpty();
    }

    public int size() {
        return register.size();
    }

    /**
     * Walks the whole register with an Iterator.
     *
     * hasNext() asks whether another entry is left and next() returns it and moves
     * on. A for each loop would do the same job in less space, but the task asks for
     * the iteration itself to be shown.
     */
    public void printAll() {
        System.out.println("  Code    Description                                   Fine    Points");
        System.out.println("  ------  --------------------------------------------  ------  ------");

        Iterator<ViolationDetails> walker = register.iterator();
        while (walker.hasNext()) {
            ViolationDetails row = walker.next();
            System.out.printf("  %-6s  %-44s  %6.2f  %6d%n",
                    row.getViolationCode(),
                    shorten(row.getDescription(), 44),
                    row.getBaseFine(),
                    row.getBasePenaltyPoints());
        }

        System.out.println("  ------  --------------------------------------------  ------  ------");
        System.out.println("  " + register.size() + " violation type(s) on the register.");
    }

    /** Finds where a code sits in the list, or -1 when it is not there. */
    private int indexOf(String violationCode) {
        for (int i = 0; i < register.size(); i++) {
            if (register.get(i).getViolationCode().equalsIgnoreCase(violationCode)) {
                return i;
            }
        }
        return -1;
    }

    /** Keeps a long description inside its column instead of breaking the table. */
    private String shorten(String text, int width) {
        if (text == null) {
            return "";
        }
        return text.length() <= width ? text : text.substring(0, width - 3) + "...";
    }
}
