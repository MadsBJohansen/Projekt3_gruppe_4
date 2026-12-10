USE projekt3_gruppe_4_db;

INSERT INTO zip_code(zip_code, city)
VALUES  ('2200', 'København N'),
        ('2600', 'Glostrup'),
        ('2605', 'Brøndby'),
        ('2300', 'København S'),
        ('5000', 'Odense C'),
        ('8000', 'Aarhus C'),
        ('9000', 'Aalborg');

-- Password = 'demo' (BCrypt, virker med Spring Securitys BCryptPasswordEncoder)
SET @demo = '$2a$10$Y/lmprXp2F9azH1kYbZ5sOB/nXUS2b6vTAgZX8QIjD1UXkPlcrCRK';

INSERT INTO user (first_name, last_name, username, password_hash, role)
VALUES
    ('Demo',   'Demosen',  'demo',   @demo, 'ADMIN'),               -- id 1
    ('Mads',   'Johansen', 'mads',   @demo, 'ADMIN'),               -- id 2
    ('Gustav', 'Clement',  'gustav', @demo, 'BUSINESS_DEVELOPER'),  -- id 3
    ('Al',     'Agami',    'al',     @demo, 'DATA_REGISTRATION'),   -- id 4
    ('Rasmus', 'Gøtze',    'rasmus', @demo, 'DAMAGE_AND_REPAIR'),   -- id 5
    ('sql',    'sql',      'sql',    @demo, 'ADMIN');               -- id 6

INSERT INTO customer (first_name, last_name, email, phone_number, street_address, zip_code_id)
VALUES  ('Bjørn', 'Programmering',   'bjoern@example.com', '+4511223344', 'Guldbergsgade 29', 1),   -- id 1
        ('Oskar', 'It&Forret',       'oskar@example.com',  '+4522334455', 'Guldbergsgade 29', 1),   -- id 2
        ('Jaron', 'Systemudvikling', 'jaron@example.com',  '+4533445566', 'Guldbergsgade 29', 1),   -- id 3
        ('Sofie', 'Hansen',          'sofie@example.com',  '+4544556677', 'Vesterbrogade 12', 4),   -- id 4
        ('Emil',  'Nielsen',         'emil@example.com',   '+4555667788', 'Kongensgade 8',    5),   -- id 5
        ('Laura', 'Pedersen',        'laura@example.com',  '+4566778899', 'Strøget 40',       6);   -- id 6

INSERT INTO location (name, street_address, zip_code_id)
VALUES  ('Bilabonnement A/S', 'Vibeholmsvej', 3);

-- 10 biler: 4 i en igangværende lejeperiode, 3 med en kontrakt, der ikke er startet, og 3 ledige.
INSERT INTO car (vin, trim_level, mileage, base_price, co2_emission,
                 license_plate, current_location_id, brand, model, year)
VALUES
    ('HBUSRJGF9CBFPR9BN', 'allure',     61860, 140000.00, 105.0, 'AB12345', 1, 'Fiat',       '500 Vita comfort 70 HK',             2023),  -- id 1  AVAILABLE
    ('2T1BURHE7JC019482', 'rivoli',     27160, 330000.00,   0.0, 'CD67890', 1, 'Polestar',   '2 Plus Standard Range Single Motor', 2022),  -- id 2  RENTED (startet)
    ('WVWZZZE1ZMP012345', 'Life',       48500, 290000.00,   0.0, 'EF23456', 1, 'Volkswagen', 'ID.3 Pro 58 kWh',                    2021),  -- id 3  AVAILABLE
    ('VF3UPHNSKPL123456', 'Allure',     22400, 210000.00,  98.0, 'GH34567', 1, 'Peugeot',    '208 1.2 PureTech 100 HK',            2023),  -- id 4  RENTED (startet)
    ('JTDKB3FU803456789', 'Active',     35900, 195000.00,  92.0, 'IJ45678', 1, 'Toyota',     'Yaris 1.5 Hybrid 116 HK',            2022),  -- id 5  RENTED (startet)
    ('KNAB3512AP1234567', 'Prestige',   15200, 155000.00, 108.0, 'KL56789', 1, 'Kia',        'Picanto 1.0 MPI 67 HK',              2023),  -- id 6  RENTED (startet)
    ('TMBJC7NY8P1234567', 'Sportline',  41000, 420000.00,   0.0, 'MN67890', 1, 'Skoda',      'Enyaq 80 Sportline',                 2023),  -- id 7  RENTED (ikke startet)
    ('5YJ3E7EB4PF123456', 'Long Range',  9800, 450000.00,   0.0, 'OP78901', 1, 'Tesla',      'Model 3 Long Range AWD',             2024),  -- id 8  RENTED (ikke startet)
    ('VF1AG000X64123456', 'Techno',     12300, 260000.00,   0.0, 'QR89012', 1, 'Renault',    'Zoe R135 52 kWh',                    2023),  -- id 9  RENTED (ikke startet)
    ('VF7SXHMZ6KT123456', 'Feel',       98700, 150000.00, 112.0, 'ST90123', 1, 'Citroën',    'C3 1.2 PureTech 83 HK',              2019);  -- id 10 AVAILABLE

-- Ingen afsluttede kontrakter: ingen er returneret eller annulleret.
-- Startet = kan kun returneres. Ikke startet = kan kun annulleres.
-- Månedspris = ContractService.calculateMonthlyPrice x rabat (3 mdr. 0 %, 6 mdr. 5 %, 12 mdr. 10 %).
INSERT INTO contract (customer_id, car_id, location_id, user_id, start_date, car_return_date, return_mileage, canceled_at, period, monthly_price)
VALUES
    -- Startet
    (1, 2, 1, 4, '2026-11-24', NULL, NULL, NULL, 6,  3396.25),  -- id 1, bil 2, slut 2027-05-24
    (2, 4, 1, 4, '2026-10-01', NULL, NULL, NULL, 3,  2275.00),  -- id 2, bil 4, slut 2027-01-01
    (3, 5, 1, 4, '2026-09-15', NULL, NULL, NULL, 12, 1901.25),  -- id 3, bil 5, slut 2027-09-15
    (4, 6, 1, 2, '2026-11-01', NULL, NULL, NULL, 6,  1595.21),  -- id 4, bil 6, slut 2027-05-01
    -- Ikke startet
    (5, 7, 1, 4, '2027-03-01', NULL, NULL, NULL, 6,  4322.50),  -- id 5, bil 7
    (6, 8, 1, 4, '2027-04-01', NULL, NULL, NULL, 3,  4875.00),  -- id 6, bil 8
    (1, 9, 1, 4, '2027-05-01', NULL, NULL, NULL, 12, 2535.00);  -- id 7, bil 9

-- Seneste række pr. bil (changed_at) er bilens nuværende status.
-- Bilen oprettes som AVAILABLE, og createContract sætter den til RENTED.
INSERT INTO car_status_log (car_id, changed_at, status)
VALUES  (1,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (2,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (2,  '2026-11-20 10:00:00', 'RENTED'),
        (3,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (4,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (4,  '2026-09-25 10:00:00', 'RENTED'),
        (5,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (5,  '2026-09-10 10:00:00', 'RENTED'),
        (6,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (6,  '2026-10-28 10:00:00', 'RENTED'),
        (7,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (7,  '2026-11-30 10:00:00', 'RENTED'),
        (8,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (8,  '2026-12-01 10:00:00', 'RENTED'),
        (9,  '2026-08-01 09:00:00', 'AVAILABLE'),
        (9,  '2026-12-02 10:00:00', 'RENTED'),
        (10, '2026-08-01 09:00:00', 'AVAILABLE');

-- Ingen skaderapporter: de opstår, når I selv registrerer en returnering.
