package trafficdept.data;

/**
 * One row of the VIOLATION table.
 *
 * Whatever the offence costs and whatever it is worth in points is where the
 * calculation begins, so both stay beside the code and the description here and are
 * not fetched a second time further on.
 */
public class ViolationDetails {

    private final String violationCode;
    private final String description;
    private final double baseFine;             // in Omani Rial
    private final int basePenaltyPoints;

    public ViolationDetails(String violationCode, String description,
                            double baseFine, int basePenaltyPoints) {
        this.violationCode = violationCode;
        this.description = description;
        this.baseFine = baseFine;
        this.basePenaltyPoints = basePenaltyPoints;
    }

    public String getViolationCode() {
        return violationCode;
    }

    public String getDescription() {
        return description;
    }

    public double getBaseFine() {
        return baseFine;
    }

    public int getBasePenaltyPoints() {
        return basePenaltyPoints;
    }
}
