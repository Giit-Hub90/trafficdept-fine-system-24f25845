package trafficdept.data;

/**
 * One row of the DRIVER table, held in memory.
 *
 * The fields match the five columns the scenario asks for. I made them final and
 * gave the class only getters, because once the server has read a row it never
 * needs to change it: the row is evidence, not working data.
 */
public class DriverDetails {

    private final String licenseNumber;
    private final String driverName;
    private final int age;
    private final String licenseType;
    private final int violationCount;   // violations already on this driver's record

    public DriverDetails(String licenseNumber, String driverName, int age,
                         String licenseType, int violationCount) {
        this.licenseNumber = licenseNumber;
        this.driverName = driverName;
        this.age = age;
        this.licenseType = licenseType;
        this.violationCount = violationCount;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getDriverName() {
        return driverName;
    }

    public int getAge() {
        return age;
    }

    public String getLicenseType() {
        return licenseType;
    }

    public int getViolationCount() {
        return violationCount;
    }
}
