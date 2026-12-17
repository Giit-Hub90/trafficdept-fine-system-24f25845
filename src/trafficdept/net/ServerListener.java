package trafficdept.net;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import trafficdept.data.DbLink;
import trafficdept.support.NetConfig;

/**
 * Waits for clients and gives each one its own worker thread.
 *
 * This is the thread the main class starts, which is Task 3 items (i) and (xii).
 * It extends Thread and does its waiting inside run(), so the main method is free
 * the moment start() returns.
 *
 * The loop accepts and immediately hands off. If the calculation ran here instead,
 * the second officer to connect would sit in the operating system's backlog until
 * the first notice was finished, and the program would be a queue rather than a
 * multithreaded server.
 */
public class ServerListener extends Thread {

    private volatile boolean keepRunning = true;
    private int sessionsOpened = 0;

    public ServerListener() {
        setName("listener");
    }

    @Override
    public void run() {
        // The ServerSocket is closed by try-with-resources when the loop ends, which
        // releases the port instead of leaving it held until the JVM exits.
        try (ServerSocket gate = new ServerSocket(NetConfig.PORT)) {
            System.out.println("Fine calculation server is listening on port "
                    + NetConfig.PORT + ".");
            System.out.println("Database: " + DbLink.describe());
            System.out.println("Press Ctrl+C in this window to stop the server.");
            System.out.println();

            while (keepRunning) {
                Socket caller = gate.accept();      // blocks until a client arrives
                sessionsOpened++;

                // A fresh thread per connection. Starting it is what makes the
                // accept loop available again straight away.
                SessionWorker worker = new SessionWorker(caller, sessionsOpened);
                worker.start();
            }

        } catch (IOException portProblem) {
            if (keepRunning) {
                System.out.println("The server could not use port " + NetConfig.PORT + ".");
                System.out.println("Reason: " + portProblem.getMessage());
                System.out.println("Another program may already be listening on it.");
            }
        }
    }

    /** Lets the main class ask the loop to finish rather than killing the process. */
    public void requestStop() {
        this.keepRunning = false;
    }

    public int getSessionsOpened() {
        return sessionsOpened;
    }
}
