CONNECT 'jdbc:derby://localhost:1527/oman_traffic_db_aalya_24F25845;user=AALYA_24F25845;password=aalya2026';
SET SCHEMA AALYA_24F25845;

-- Five drivers. The violation counts 0, 1, 4, 6 and 10 cover every band.
INSERT INTO DRIVER (LICENSE_NUMBER, DRIVER_NAME, AGE, LICENSE_TYPE, VIOLATION_COUNT) VALUES
    ('3028461', 'Aalya Mohammed Nasser Al Rashdi', 24, 'Light Vehicle',  0),
    ('5174093', 'Jokha Talib Al Nabhani',    37, 'Heavy Vehicle',  1),
    ('8260537', 'Thuraya Hamad Al Shanfari',  29, 'Light Vehicle',  4),
    ('1495728', 'Rahma Majid Al Humaidi',     45, 'Heavy Vehicle',  6),
    ('6713840', 'Nawal Saif Al Sinani',      52, 'Light Vehicle', 10);

-- Five violation types. Sample data for this assignment, not an official tariff.
INSERT INTO VIOLATION (VIOLATION_CODE, VIOLATION_DESC, BASE_FINE, BASE_PENALTY_POINTS) VALUES
    ('MOB05', 'Using a mobile phone while the vehicle is in motion', 20.00, 1),
    ('SBL03', 'Driving without a fastened seat belt',                10.00, 2),
    ('SPD12', 'Exceeding the posted speed limit',                    25.00, 3),
    ('RLT08', 'Entering a junction after the signal turned red',      35.00, 4),
    ('RKL21', 'Reckless driving that endangers other road users',     80.00, 8);
