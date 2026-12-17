package trafficdept.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Reads the two tables the scenario describes.
 *
 * There are two separate queries here and no join between them. That is not an
 * oversight. Driver and violation hold no column in common, because the offence a
 * driver is answering for gets settled at the counter as the notice is written and
 * leaves no trace on the driver row. A join would want a third table recording
 * issued notices, and this scenario asks for no such thing.
 *
 * Both lookups use a PreparedStatement with a placeholder rather than a string
 * built by joining text together. The database then treats whatever the user typed
 * as a value to compare, never as part of the SQL, so a licence field containing
 * SQL cannot change what the query does.
 */
public class TrafficRepository {

    private static final String FIND_DRIVER =
            "SELECT LICENSE_NUMBER, DRIVER_NAME, AGE, LICENSE_TYPE, VIOLATION_COUNT "
            + "FROM DRIVER WHERE LICENSE_NUMBER = ?";

    private static final String FIND_VIOLATION =
            "SELECT VIOLATION_CODE, VIOLATION_DESC, BASE_FINE, BASE_PENALTY_POINTS "
            + "FROM VIOLATION WHERE VIOLATION_CODE = ?";

    private final Connection connection;

    /** The connection is passed in, so one request uses one connection for both reads. */
    public TrafficRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Task 3 item (iv). Returns null when no driver holds that licence number,
     * which is how the caller learns to send the "not registered" reply instead of
     * a calculated result.
     */
    public DriverDetails findDriver(String licenseNumber) throws SQLException {
        // try-with-resources closes the statement and the result set even if the
        // query throws, so a failed lookup does not leak a cursor on the server.
        try (PreparedStatement statement = connection.prepareStatement(FIND_DRIVER)) {
            statement.setString(1, licenseNumber);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                return new DriverDetails(
                        rows.getString("LICENSE_NUMBER"),
                        rows.getString("DRIVER_NAME"),
                        rows.getInt("AGE"),
                        rows.getString("LICENSE_TYPE"),
                        rows.getInt("VIOLATION_COUNT"));
            }
        }
    }

    /** Task 3 item (v). Same contract: null means the code is not in the table. */
    public ViolationDetails findViolation(String violationCode) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_VIOLATION)) {
            statement.setString(1, violationCode);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    return null;
                }
                return new ViolationDetails(
                        rows.getString("VIOLATION_CODE"),
                        rows.getString("VIOLATION_DESC"),
                        rows.getDouble("BASE_FINE"),
                        rows.getInt("BASE_PENALTY_POINTS"));
            }
        }
    }

}
