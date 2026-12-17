// Internal verification only. NOT part of the submission.
//
// Three client JVMs started from a shell do not overlap, because each one spends
// longer starting up than it does talking to the server. That makes the server log
// look sequential even though a thread really is created per connection.
//
// This probe opens three sockets at the same moment and then staggers the moment
// each one sends its request. All three server threads are therefore alive and
// blocked in readUTF() together, so if the server is genuinely multithreaded the
// log lines interleave. If it were a single-threaded accept-and-handle loop, the
// second and third connections would not be logged until the first had finished.

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class ConcurrencyProbe {

    private static final String[][] CASES = {
        {"1495728", "RKL21", "2500"},   // connects first, sends last
        {"3028461", "MOB05", "1200"},
        {"8260537", "RLT08", "200"},    // connects last, sends first
    };

    public static void main(String[] args) throws Exception {
        Thread[] probes = new Thread[CASES.length];

        for (int i = 0; i < CASES.length; i++) {
            final String licence = CASES[i][0];
            final String code = CASES[i][1];
            final long holdMillis = Long.parseLong(CASES[i][2]);
            final int label = i + 1;

            probes[i] = new Thread(() -> {
                try (Socket link = new Socket("localhost", 5845);
                     DataOutputStream out = new DataOutputStream(link.getOutputStream());
                     DataInputStream in = new DataInputStream(link.getInputStream())) {

                    stamp("probe " + label + " connected, holding " + holdMillis + " ms before sending");
                    Thread.sleep(holdMillis);

                    out.writeUTF(licence);
                    out.writeUTF(code);
                    out.flush();
                    stamp("probe " + label + " sent " + licence + " / " + code);

                    boolean found = in.readBoolean();
                    if (!found) {
                        stamp("probe " + label + " refused: " + in.readUTF());
                        return;
                    }
                    in.readUTF(); in.readUTF(); in.readInt(); in.readUTF(); in.readInt();
                    in.readUTF(); in.readUTF();
                    in.readDouble(); in.readInt(); in.readInt(); in.readInt();
                    in.readDouble();
                    double finalFine = in.readDouble();
                    String status = in.readUTF();
                    stamp("probe " + label + " received " + status
                            + ", " + String.format("%.2f", finalFine) + " OMR");

                } catch (Exception failure) {
                    stamp("probe " + label + " failed: " + failure);
                }
            }, "probe-" + label);
        }

        // Start all three as close together as the scheduler allows.
        for (Thread probe : probes) {
            probe.start();
        }
        for (Thread probe : probes) {
            probe.join();
        }
        System.out.println();
        System.out.println("Probe finished. Check the server window: if the three sessions");
        System.out.println("were logged as connected before any of them finished, the server");
        System.out.println("handled them on separate threads at the same time.");
    }

    private static void stamp(String text) {
        System.out.println(System.currentTimeMillis() % 100000 + " ms  " + text);
    }
}
