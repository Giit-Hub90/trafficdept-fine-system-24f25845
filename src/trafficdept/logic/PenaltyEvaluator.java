package trafficdept.logic;

import trafficdept.data.DriverDetails;
import trafficdept.data.FineOutcome;
import trafficdept.data.ViolationDetails;

/**
 * Works out every value the traffic department needs for one violation notice.
 *
 * I kept this class free of sockets and free of JDBC on purpose. Nothing in here
 * opens a connection or reads from the keyboard, so the four rule tables given in
 * the scenario can be tested on their own by calling the methods directly. That is
 * how I checked the band boundaries before the database existed.
 */
public class PenaltyEvaluator {

    /**
     * Extra points the driver earns because of violations already on record.
     * The scenario bands: none gives 0, a count of 1 or 2 gives 1, a count of 3 or 4
     * gives 2, and anything from 5 upward gives 3.
     */
    public static int additionalPenaltyPoints(int violationCount) {
        if (violationCount <= 0) {          // no history at all
            return 0;
        } else if (violationCount <= 2) {   // covers 1 and 2
            return 1;
        } else if (violationCount <= 4) {   // covers 3 and 4
            return 2;
        } else {                            // 5 or more
            return 3;
        }
    }

    /**
     * Percentage added to the base fine, expressed as a rate so the caller can
     * multiply directly. The scenario gives 0%, 10%, 20% and 30% bands.
     */
    public static double fineAdjustmentRate(int totalPenaltyPoints) {
        if (totalPenaltyPoints <= 2) {
            return 0.00;
        } else if (totalPenaltyPoints <= 5) {
            return 0.10;
        } else if (totalPenaltyPoints <= 8) {
            return 0.20;
        } else {                            // above 8
            return 0.30;
        }
    }

    /** Safety label that goes on the notice, taken from the same point bands. */
    public static String safetyStatus(int totalPenaltyPoints) {
        if (totalPenaltyPoints <= 2) {
            return "Safe";
        } else if (totalPenaltyPoints <= 5) {
            return "Caution";
        } else if (totalPenaltyPoints <= 8) {
            return "High Risk";
        } else {
            return "Critical";
        }
    }

    /** The action the department should take, paired with the status above. */
    public static String recommendation(int totalPenaltyPoints) {
        if (totalPenaltyPoints <= 2) {
            return "No Further Action Required";
        } else if (totalPenaltyPoints <= 5) {
            return "Mandatory Meeting for one hour counselling";
        } else if (totalPenaltyPoints <= 8) {
            return "Mandatory Road Safety Training Recommended";
        } else {
            return "Refer for Legal Review (One-Day Jail Detention)";
        }
    }

    /**
     * Builds the complete result for one driver and one violation.
     * The order of the steps matters: the total points have to exist before the
     * adjustment, the status and the recommendation can be decided, because all
     * three of those read the total rather than the base points.
     */
    public static FineOutcome evaluate(DriverDetails driver, ViolationDetails violation) {
        int additional = additionalPenaltyPoints(driver.getViolationCount());
        int total = violation.getBasePenaltyPoints() + additional;

        double rate = fineAdjustmentRate(total);
        double adjustment = round2(violation.getBaseFine() * rate);
        double finalFine = round2(violation.getBaseFine() + adjustment);

        return new FineOutcome(
                violation.getBaseFine(),
                violation.getBasePenaltyPoints(),
                additional,
                total,
                adjustment,
                finalFine,
                safetyStatus(total),
                recommendation(total));
    }

    /**
     * Money is shown to two decimal places, so I round here rather than letting a
     * long binary fraction reach the report. Multiplying by 100, rounding to the
     * nearest whole number and dividing back is enough for the values this system
     * handles.
     */
    private static double round2(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }
}
