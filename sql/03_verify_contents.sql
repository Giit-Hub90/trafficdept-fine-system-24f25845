CONNECT 'jdbc:derby://localhost:1527/oman_traffic_db_aalya_24F25845;user=AALYA_24F25845;password=aalya2026';
SET SCHEMA AALYA_24F25845;

-- What the two tables hold.
SELECT * FROM DRIVER  ORDER BY VIOLATION_COUNT;
SELECT * FROM VIOLATION ORDER BY BASE_PENALTY_POINTS;

SELECT 'DRIVER' AS TABLE_NAME, COUNT(*) AS RECORDS FROM DRIVER
UNION ALL
SELECT 'VIOLATION', COUNT(*) FROM VIOLATION;

-- The next five statements must all fail.
INSERT INTO DRIVER VALUES ('3028461', 'Duplicate Licence Test', 30, 'Light Vehicle', 0);

INSERT INTO DRIVER VALUES ('4000001', 'Underage Test', 16, 'Light Vehicle', 0);

INSERT INTO DRIVER VALUES ('4000002', 'Negative Count Test', 30, 'Light Vehicle', -2);

INSERT INTO VIOLATION VALUES ('ZZZ99', 'Zero fine test', 0.00, 2);

INSERT INTO VIOLATION VALUES ('ZZZ98',
    'This description is deliberately far longer than the eighty characters the column was declared to hold',
    15.00, 2);

SELECT 'DRIVER' AS TABLE_NAME, COUNT(*) AS RECORDS FROM DRIVER
UNION ALL
SELECT 'VIOLATION', COUNT(*) FROM VIOLATION;
