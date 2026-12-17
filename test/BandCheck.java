// Internal test harness. NOT part of the submission and not listed in the report.
// Checks PenaltyEvaluator against the three rule tables in the brief, exhaustively
// over every band and both sides of every boundary, plus the five end-to-end cases.
//
// Compile and run (from the student folder):
//   javac -encoding UTF-8 -d _internal/_testbuild -cp "TrafficDept_Assignment/01_Source_Code/lib/derbyclient.jar" \
//         <every .java under src> _internal/BandCheck.java
//   java -cp _internal/_testbuild BandCheck

import trafficdept.data.DriverDetails;
import trafficdept.data.FineOutcome;
import trafficdept.data.ViolationDetails;
import trafficdept.logic.PenaltyEvaluator;

public class BandCheck {

    private static int checks = 0;
    private static int failures = 0;

    public static void main(String[] args) {
        System.out.println("=== Additional penalty points, by previous violation count ===");
        // Brief: 0 -> 0, 1-2 -> 1, 3-4 -> 2, 5 or more -> 3.
        expectAdditional(0, 0);
        expectAdditional(1, 1);
        expectAdditional(2, 1);
        expectAdditional(3, 2);
        expectAdditional(4, 2);
        expectAdditional(5, 3);
        expectAdditional(6, 3);
        expectAdditional(10, 3);
        expectAdditional(99, 3);

        System.out.println();
        System.out.println("=== Fine adjustment rate, by total penalty points ===");
        // Brief: 0-2 -> 0%, 3-5 -> 10%, 6-8 -> 20%, above 8 -> 30%.
        for (int points = 0; points <= 2; points++) expectRate(points, 0.00);
        for (int points = 3; points <= 5; points++) expectRate(points, 0.10);
        for (int points = 6; points <= 8; points++) expectRate(points, 0.20);
        for (int points = 9; points <= 15; points++) expectRate(points, 0.30);

        System.out.println();
        System.out.println("=== Safety status and recommendation, by total penalty points ===");
        for (int points = 0; points <= 2; points++) {
            expectStatus(points, "Safe", "No Further Action Required");
        }
        for (int points = 3; points <= 5; points++) {
            expectStatus(points, "Caution", "Mandatory Meeting for one hour counselling");
        }
        for (int points = 6; points <= 8; points++) {
            expectStatus(points, "High Risk", "Mandatory Road Safety Training Recommended");
        }
        for (int points = 9; points <= 15; points++) {
            expectStatus(points, "Critical", "Refer for Legal Review (One-Day Jail Detention)");
        }

        System.out.println();
        System.out.println("=== End-to-end cases against the five database rows ===");
        // licence, prev count, code, base fine, base points,
        //        expected additional, total, adjustment, final fine, status
        expectCase("3028461", 0, "MOB05", 20.00, 1, 0, 1, 0.00, 20.00, "Safe");
        expectCase("5174093", 1, "SBL03", 10.00, 2, 1, 3, 1.00, 11.00, "Caution");
        expectCase("8260537", 4, "RLT08", 35.00, 4, 2, 6, 7.00, 42.00, "High Risk");
        expectCase("1495728", 6, "RKL21", 80.00, 8, 3, 11, 24.00, 104.00, "Critical");
        expectCase("6713840", 10, "SPD12", 25.00, 3, 3, 6, 5.00, 30.00, "High Risk");

        System.out.println();
        System.out.println("=== Critical band reachability ===");
        // With additional capped at 3, a total above 8 needs base points of 6 or more.
        // This confirms the lowest base points that can ever reach Critical.
        for (int basePoints = 1; basePoints <= 9; basePoints++) {
            ViolationDetails v = new ViolationDetails("TST01", "test", 50.00, basePoints);
            DriverDetails worstCase = new DriverDetails("0000000", "test", 30, "Light Vehicle", 99);
            String status = PenaltyEvaluator.evaluate(worstCase, v).getSafetyStatus();
            boolean shouldBeCritical = (basePoints + 3) > 8;
            report("base " + basePoints + " points + worst history -> " + status,
                   shouldBeCritical == status.equals("Critical"));
        }

        System.out.println();
        System.out.println("================================================");
        System.out.println("checks run : " + checks);
        System.out.println("failures   : " + failures);
        System.out.println(failures == 0 ? "ALL BAND CHECKS PASSED" : "BAND CHECKS FAILED");
        System.out.println("================================================");
        if (failures > 0) {
            System.exit(1);
        }
    }

    private static void expectAdditional(int previousCount, int expected) {
        int actual = PenaltyEvaluator.additionalPenaltyPoints(previousCount);
        report("count " + previousCount + " -> " + actual + " additional", actual == expected);
    }

    private static void expectRate(int totalPoints, double expected) {
        double actual = PenaltyEvaluator.fineAdjustmentRate(totalPoints);
        report("total " + totalPoints + " -> " + (int) (actual * 100) + "%",
               Math.abs(actual - expected) < 0.0001);
    }

    private static void expectStatus(int totalPoints, String status, String advice) {
        boolean ok = PenaltyEvaluator.safetyStatus(totalPoints).equals(status)
                  && PenaltyEvaluator.recommendation(totalPoints).equals(advice);
        report("total " + totalPoints + " -> " + status, ok);
    }

    private static void expectCase(String licence, int previousCount, String code,
                                   double baseFine, int basePoints,
                                   int expectedAdditional, int expectedTotal,
                                   double expectedAdjustment, double expectedFinal,
                                   String expectedStatus) {
        DriverDetails driver = new DriverDetails(licence, "n/a", 30, "Light Vehicle", previousCount);
        ViolationDetails violation = new ViolationDetails(code, "n/a", baseFine, basePoints);
        FineOutcome out = PenaltyEvaluator.evaluate(driver, violation);

        boolean ok = out.getAdditionalPenaltyPoints() == expectedAdditional
                  && out.getTotalPenaltyPoints() == expectedTotal
                  && Math.abs(out.getFineAdjustment() - expectedAdjustment) < 0.005
                  && Math.abs(out.getFinalFineAmount() - expectedFinal) < 0.005
                  && out.getSafetyStatus().equals(expectedStatus);

        report(String.format("%s + %s -> %d pts, %.2f OMR, %s",
                licence, code, out.getTotalPenaltyPoints(),
                out.getFinalFineAmount(), out.getSafetyStatus()), ok);
    }

    private static void report(String label, boolean passed) {
        checks++;
        if (!passed) {
            failures++;
        }
        System.out.println((passed ? "  PASS  " : "  FAIL  ") + label);
    }
}
