package trafficdept.data;

/**
 * The eight values the server calculates and the client has to display.
 *
 * Task 2 item (iv) and Task 3 item (x) both list the same eight, so I put them in
 * one object. Returning a single object from the calculation means the server
 * cannot accidentally send seven of them, and it keeps the order of the values in
 * one place instead of repeated at both ends of the socket.
 */
public class FineOutcome {

    private final double baseFine;
    private final int basePenaltyPoints;
    private final int additionalPenaltyPoints;
    private final int totalPenaltyPoints;
    private final double fineAdjustment;
    private final double finalFineAmount;
    private final String safetyStatus;
    private final String recommendation;

    public FineOutcome(double baseFine, int basePenaltyPoints,
                       int additionalPenaltyPoints, int totalPenaltyPoints,
                       double fineAdjustment, double finalFineAmount,
                       String safetyStatus, String recommendation) {
        this.baseFine = baseFine;
        this.basePenaltyPoints = basePenaltyPoints;
        this.additionalPenaltyPoints = additionalPenaltyPoints;
        this.totalPenaltyPoints = totalPenaltyPoints;
        this.fineAdjustment = fineAdjustment;
        this.finalFineAmount = finalFineAmount;
        this.safetyStatus = safetyStatus;
        this.recommendation = recommendation;
    }

    public double getBaseFine() {
        return baseFine;
    }

    public int getBasePenaltyPoints() {
        return basePenaltyPoints;
    }

    public int getAdditionalPenaltyPoints() {
        return additionalPenaltyPoints;
    }

    public int getTotalPenaltyPoints() {
        return totalPenaltyPoints;
    }

    public double getFineAdjustment() {
        return fineAdjustment;
    }

    public double getFinalFineAmount() {
        return finalFineAmount;
    }

    public String getSafetyStatus() {
        return safetyStatus;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
