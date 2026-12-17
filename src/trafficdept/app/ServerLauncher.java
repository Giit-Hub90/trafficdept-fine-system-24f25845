package trafficdept.app;

import trafficdept.net.ServerListener;
import trafficdept.support.ConsoleIO;

/**
 * Starts the fine calculation server. This is Task 3 item (xii).
 *
 * This class is short on purpose. It builds the listener, starts it, and waits for
 * it. All the real work belongs to the listener and the workers it creates.
 */
public class ServerLauncher {

    public static void main(String[] args) {
        // The same frame the client and the menu draw, so the three programs are
        // recognisably one system on screen.
        new ConsoleIO().banner("traffic department - fine calculation service",
                "Server program, Task 3",
                "Aalya Mohammed Nasser Al Rashdi  .  24F25845");

        // Instantiate the Thread object, then start it. Calling run() directly
        // instead of start() would execute the accept loop on the main thread and
        // no second thread would ever exist.
        ServerListener listener = new ServerListener();
        listener.start();

        try {
            // Waiting here keeps the main thread alive while the listener works.
            listener.join();
        } catch (InterruptedException interrupted) {
            System.out.println("The server was interrupted while running.");
            // Put the flag back so anything above this call can still see it.
            Thread.currentThread().interrupt();
        }

        System.out.println("Server stopped after handling "
                + listener.getSessionsOpened() + " request(s).");
    }
}
