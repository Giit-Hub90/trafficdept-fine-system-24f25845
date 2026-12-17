package trafficdept.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Hands out a JDBC connection to the traffic department database.
 *
 * This is the only class that knows the database address, so the portable copy of
 * the project runs against an embedded database by replacing this one file.
 */
public class DbLink {

    // Derby 10.16 renamed the client driver, so the old
    // org.apache.derby.jdbc.ClientDriver no longer exists.
    private static final String DRIVER = "org.apache.derby.client.ClientAutoloadedDriver";

    // The database name carries my student ID so two kits can share a lab machine.
    private static final String URL =
            "jdbc:derby://localhost:1527/oman_traffic_db_aalya_24F25845";

    // Derby uses the connection user name as the default schema, which is what puts
    // my tables in AALYA_24F25845 instead of the shared APP schema.
    private static final String USER = "AALYA_24F25845";
    private static final String PASSWORD = "aalya2026";

    /** Opens a connection, or throws so the caller can decide what to tell the user. */
    public static Connection open() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException notFound) {
            throw new SQLException(
                    "The Derby client driver is missing from the classpath. "
                    + "Add lib/derbyclient.jar and try again.", notFound);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Used by the server log so the operator can see which database was reached. */
    public static String describe() {
        return URL + " (schema " + USER + ")";
    }
}
