package trafficdept.net;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;

import trafficdept.data.DbLink;
import trafficdept.data.DriverDetails;
import trafficdept.data.FineOutcome;
import trafficdept.data.TrafficRepository;
import trafficdept.data.ViolationDetails;
import trafficdept.logic.PenaltyEvaluator;

/**
 * Handles one client from start to finish. Task 3 items (i) to (xi) all happen here.
 *
 * The listener creates a new SessionWorker for every connection it accepts, so two
 * officers issuing notices at the same time each get their own thread, their own
 * database connection and their own copy of these local variables. Nothing is
 * shared between them, which is why no synchronisation is needed.
 *
 * The reply always begins with a single boolean. True means eight calculated values
 * are following; false means one message is following and nothing else. Without
 * that flag the client would have to guess how many values to read, and a wrong
 * guess on a DataInputStream blocks until the connection times out.
 */
public class SessionWorker extends Thread {

    private final Socket channel;
    private final int sessionNumber;

    public SessionWorker(Socket channel, int sessionNumber) {
        this.channel = channel;
        this.sessionNumber = sessionNumber;
        setName("session-" + sessionNumber);   // shows up in the log and in a stack trace
    }

    @Override
    public void run() {
        log("connected from " + channel.getInetAddress().getHostAddress());

        // One try-with-resources for the socket and both streams. Leaving this block
        // closes all three in the reverse order, which is Task 3 item (xi) for the
        // network side and happens whether the request succeeded or threw.
        try (Socket open = this.channel;
             DataInputStream fromClient = new DataInputStream(open.getInputStream());
             DataOutputStream toClient = new DataOutputStream(open.getOutputStream())) {

            // (ii) accept the two values the client forwarded
            String licenseNumber = fromClient.readUTF();
            String violationCode = fromClient.readUTF();
            log("asked about licence " + licenseNumber + " and code " + violationCode);

            // (iii) open the database for this request only
            try (Connection database = DbLink.open()) {
                TrafficRepository tables = new TrafficRepository(database);

                // (iv) and (v) the two lookups
                DriverDetails driver = tables.findDriver(licenseNumber);
                ViolationDetails violation = tables.findViolation(violationCode);

                // (ix) a missing row is reported, not calculated around
                if (driver == null && violation == null) {
                    refuse(toClient, "No driver is registered under licence "
                            + licenseNumber + ", and violation code "
                            + violationCode + " is not in the violation table.");
                    return;
                }
                if (driver == null) {
                    refuse(toClient, "No driver is registered under licence "
                            + licenseNumber + ". Check the number and try again.");
                    return;
                }
                if (violation == null) {
                    refuse(toClient, "Violation code " + violationCode
                            + " is not in the violation table.");
                    return;
                }

                // (vi) (vii) (viii) every calculated value, in one call
                FineOutcome outcome = PenaltyEvaluator.evaluate(driver, violation);

                // (x) send the results back
                toClient.writeBoolean(true);          // a full result is coming

                toClient.writeUTF(driver.getLicenseNumber());
                toClient.writeUTF(driver.getDriverName());
                toClient.writeInt(driver.getAge());
                toClient.writeUTF(driver.getLicenseType());
                toClient.writeInt(driver.getViolationCount());

                toClient.writeUTF(violation.getViolationCode());
                toClient.writeUTF(violation.getDescription());

                toClient.writeDouble(outcome.getBaseFine());
                toClient.writeInt(outcome.getBasePenaltyPoints());
                toClient.writeInt(outcome.getAdditionalPenaltyPoints());
                toClient.writeInt(outcome.getTotalPenaltyPoints());
                toClient.writeDouble(outcome.getFineAdjustment());
                toClient.writeDouble(outcome.getFinalFineAmount());
                toClient.writeUTF(outcome.getSafetyStatus());
                toClient.writeUTF(outcome.getRecommendation());

                toClient.flush();   // push the last bytes out before the socket closes
                log("sent " + outcome.getSafetyStatus() + ", "
                        + String.format("%.2f", outcome.getFinalFineAmount()) + " OMR");

            } catch (SQLException databaseProblem) {
                // The database refused or disappeared. The client is waiting for a
                // reply, so it gets one rather than being left to time out.
                log("database error: " + databaseProblem.getMessage());
                refuse(toClient, "The traffic database could not be reached. "
                        + "Please report this to the system administrator.");
            }

        } catch (IOException networkProblem) {
            // Nothing can be sent now, because the connection itself is the problem.
            log("connection lost: " + networkProblem.getMessage());
        }

        log("finished");
    }

    /** Sends the false flag and one explanation, which is the whole of reply (ix). */
    private void refuse(DataOutputStream toClient, String message) throws IOException {
        toClient.writeBoolean(false);
        toClient.writeUTF(message);
        toClient.flush();
        log("refused: " + message);
    }

    private void log(String text) {
        System.out.println("[session " + sessionNumber + "] " + text);
    }
}
