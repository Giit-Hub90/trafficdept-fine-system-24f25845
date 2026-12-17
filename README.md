# Oman Traffic Violation and Fine Management System

Java client and server written for Advanced Programming (COMP 20014.1),
Middle East College.

An officer enters a licence number and a violation code at the client. The server
reads both from a Derby database, works out the penalty points, the fine and the
driver safety status, and sends the notice back.

```
src/trafficdept/    the 16 classes, in five packages
test/               BandCheck and ConcurrencyProbe
sql/                create, insert, verify
```

Needs JDK 17 or newer and the Apache Derby jars on the classpath. The licence
numbers, fines and violation codes in `sql/` are test data written for this
assignment.
