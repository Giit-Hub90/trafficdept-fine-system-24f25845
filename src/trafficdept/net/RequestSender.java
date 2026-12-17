package trafficdept.net;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import trafficdept.support.ConsoleIO;
import trafficdept.support.NetConfig;

/**
 * The client thread. Task 2 items (i) to (vi) are all carried out here.
 *
 * It extends Thread and overrides run(). Both entries are gathered before start()
 * is called and passed in through the constructor, which keeps this thread out of a
 * contest with main over the keyboard.
 *
 * What is read back has to track the server's writing sequence step for step. A
 * boolean arrives ahead of everything else and says which of the two possible
 * replies is on its way.
 */
public class RequestSender extends Thread {

    private final String licenseNumber;
    private final String violationCode;
    private final ConsoleIO screen;

    public RequestSender(String licenseNumber, String violationCode, ConsoleIO screen) {
        this.licenseNumber = licenseNumber;
        this.violationCode = violationCode;
        this.screen = screen;
        setName("request-sender");
    }

    @Override
    public void run() {
        // (ii) ask for a connection, and (vi) close it on the way out of this block
        try (Socket link = new Socket(NetConfig.HOST, NetConfig.PORT);
             DataOutputStream toServer = new DataOutputStream(link.getOutputStream());
             DataInputStream fromServer = new DataInputStream(link.getInputStream())) {

            screen.note("Connected to the fine calculation server on port "
                    + NetConfig.PORT + ".");

            // (iii) forward the two values the server needs
            toServer.writeUTF(licenseNumber);
            toServer.writeUTF(violationCode);
            toServer.flush();
            screen.note("Request sent. Waiting for the assessment.");

            // The server answers with this flag first, every time.
            boolean recordsFound = fromServer.readBoolean();

            if (!recordsFound) {
                // Task 3 item (ix) arriving at the client end: one message, no values.
                String reason = fromServer.readUTF();
                screen.heading("request could not be processed");
                screen.note(reason);
                screen.divider();
                return;
            }

            // (iv) take in the driver, then the offence, then the eight figures,
            // following the sequence the server used when it wrote them.
            String licence = fromServer.readUTF();
            String driverName = fromServer.readUTF();
            int age = fromServer.readInt();
            String licenceType = fromServer.readUTF();
            int previousCount = fromServer.readInt();

            String code = fromServer.readUTF();
            String description = fromServer.readUTF();

            double baseFine = fromServer.readDouble();
            int basePoints = fromServer.readInt();
            int additionalPoints = fromServer.readInt();
            int totalPoints = fromServer.readInt();
            double adjustment = fromServer.readDouble();
            double finalFine = fromServer.readDouble();
            String status = fromServer.readUTF();
            String recommendation = fromServer.readUTF();

            // Display everything the task asks for, grouped so the notice reads
            // in the order an officer would explain it.
            screen.heading("traffic violation notice");

            screen.note("Driver details");
            screen.field("Licence number", licence);
            screen.field("Driver name", driverName);
            screen.field("Age", age);
            screen.field("Licence type", licenceType);
            screen.field("Previous violations", previousCount);
            screen.divider();

            screen.note("Violation details");
            screen.field("Violation code", code);
            screen.field("Description", description);
            screen.divider();

            screen.note("Assessment");
            screen.money("Base fine", baseFine);
            screen.field("Base penalty points", basePoints);
            screen.field("Additional points", additionalPoints);
            screen.field("Total penalty points", totalPoints);
            screen.money("Fine adjustment", adjustment);
            screen.money("Final fine amount", finalFine);
            screen.field("Driver safety status", status);
            screen.field("Recommendation", recommendation);
            screen.divider();

        } catch (IOException problem) {
            // The usual cause is the server not being started yet, so the message
            // says that rather than printing a stack trace at the user.
            screen.heading("no reply from the server");
            screen.note("The client could not complete the request on port "
                    + NetConfig.PORT + ".");
            screen.note("Reason: " + problem.getMessage());
            screen.note("Start the server program first, then run the client again.");
            screen.divider();
        }
    }
}
