package trafficdept.support;

/**
 * The address the client and the server agree on, written once so the two
 * programs cannot drift apart.
 */
public class NetConfig {

    /** The last four figures of my student ID, so no classmate uses the same port. */
    public static final int PORT = 5845;

    public static final String HOST = "localhost";
}
