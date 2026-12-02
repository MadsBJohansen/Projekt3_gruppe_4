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
    ('Demo',   'Demosen',  'demo',   @demo, 'ADMIN'),
    ('Mads',   'Johansen', 'mads',   @demo, 'ADMIN'),
    ('Gustav', 'Clement',  'gustav', @demo, 'BUSINESS_DEVELOPER'),
    ('Al',     'Agami',    'al',     @demo, 'DATA_REGISTRATION'),
    ('Rasmus', 'Gøtze',    'rasmus', @demo, 'DAMAGE_AND_REPAIR');

INSERT INTO customer (first_name, last_name, email, phone_number, street_address, zip_code_id)
VALUES  ('Bjørn', 'Programmering',   'bjoern@example.com', '+4511223344', 'Guldbergsgade 29', 1),   -- id 1
        ('Oskar', 'It&Forret',       'oskar@example.com',  '+4522334455', 'Guldbergsgade 29', 1),   -- id 2
        ('Jaron', 'Systemudvikling', 'jaron@example.com',  '+4533445566', 'Guldbergsgade 29', 1),   -- id 3
        ('Sofie', 'Hansen',          'sofie@example.com',  '+4544556677', 'Vesterbrogade 12', 4),   -- id 4
        ('Emil',  'Nielsen',         'emil@example.com',   '+4555667788', 'Kongensgade 8',    5),   -- id 5
        ('Laura', 'Pedersen',        'laura@example.com',  '+4566778899', 'Strøget 40',       6);   -- id 6

INSERT INTO location (name, street_address, zip_code_id)
VALUES  ('Bilabonnement A/S', 'Vibeholmsvej', 3);

-- 10 biler - alle CarStatus-værdier er repræsenteret (se car_status_log)
INSERT INTO car (vin, trim_level, mileage, base_price, co2_emission,
                 license_plate, current_location_id, brand, model, year)
VALUES
    ('HBUSRJGF9CBFPR9BN', 'allure',     61860, 140000.00, 105.0, 'AB12345', 1, 'Fiat',       '500 Vita comfort 70 HK',             2023),  -- id 1  AVAILABLE
    ('2T1BURHE7JC019482', 'rivoli',     27160, 330000.00,   0.0, 'CD67890', 1, 'Polestar',   '2 Plus Standard Range Single Motor', 2022),  -- id 2  RENTED
    ('WVWZZZE1ZMP012345', 'Life',       48500, 290000.00,   0.0, 'EF23456', 1, 'Volkswagen', 'ID.3 Pro 58 kWh',                    2021),  -- id 3  SOLD
    ('VF3UPHNSKPL123456', 'Allure',     22400, 210000.00,  98.0, 'GH34567', 1, 'Peugeot',    '208 1.2 PureTech 100 HK',            2023),  -- id 4  RENTED (periode udløbet, ikke returneret)
    ('JTDKB3FU803456789', 'Active',     35900, 195000.00,  92.0, 'IJ45678', 1, 'Toyota',     'Yaris 1.5 Hybrid 116 HK',            2022),  -- id 5  RETURNED
    ('KNAB3512AP1234567', 'Prestige',   15200, 155000.00, 108.0, 'KL56789', 1, 'Kia',        'Picanto 1.0 MPI 67 HK',              2023),  -- id 6  DAMAGED
    ('TMBJC7NY8P1234567', 'Sportline',  41000, 420000.00,   0.0, 'MN67890', 1, 'Skoda',      'Enyaq 80 Sportline',                 2023),  -- id 7  UNDER_REPAIR
    ('5YJ3E7EB4PF123456', 'Long Range',  9800, 450000.00,   0.0, 'OP78901', 1, 'Tesla',      'Model 3 Long Range AWD',             2024),  -- id 8  READY_FOR_PICKUP
    ('VF1AG000X64123456', 'Techno',     12300, 260000.00,   0.0, 'QR89012', 1, 'Renault',    'Zoe R135 52 kWh',                    2023),  -- id 9  RESERVED
    ('VF7SXHMZ6KT123456', 'Feel',       98700, 150000.00, 112.0, 'ST90123', 1, 'Citroën',    'C3 1.2 PureTech 83 HK',              2019);  -- id 10 DISCHARGED

INSERT INTO contract (customer_id, car_id, location_id, user_id, start_date, car_return_date, canceled_at, period, monthly_price)
VALUES
    -- Oprindelige kontrakter (id 1-7) - uændret
    (1, 2, 1, 2, '2026-11-24', NULL,         NULL, 6,  3999.00),   -- id 1,  bil 2, AKTIV, slut 2027-05-24
    (2, 1, 1, 4, '2025-09-01', '2026-03-01', NULL, 6,  2999.00),   -- id 2,  bil 1, slut 2026-03-01
    (3, 1, 1, 4, '2026-03-15', '2026-09-15', NULL, 6,  2999.00),   -- id 3,  bil 1, slut 2026-09-15
    (1, 2, 1, 4, '2026-03-01', '2026-09-01', NULL, 6,  3999.00),   -- id 4,  bil 2, slut 2026-09-01
    (2, 1, 1, 4, '2025-01-10', '2025-07-10', NULL, 6,  2999.00),   -- id 5,  bil 1, slut 2025-07-10
    (3, 2, 1, 4, '2025-06-01', '2025-12-01', NULL, 6,  3999.00),   -- id 6,  bil 2, slut 2025-12-01
    (1, 2, 1, 4, '2024-11-01', '2025-02-01', NULL, 3,  3999.00),   -- id 7,  bil 2, slut 2025-02-01

    -- Nye kontrakter (id 8-15)
    (4, 3, 1, 4, '2025-03-01', '2025-09-01', NULL, 6,  3499.00),   -- id 8,  bil 3, afsluttet - bilen er senere solgt
    (5, 4, 1, 4, '2026-05-25', NULL,         NULL, 6,  2799.00),   -- id 9,  bil 4, slut 2026-11-25 men IKKE returneret (test US-14)
    (6, 5, 1, 4, '2026-05-20', '2026-11-20', NULL, 6,  2599.00),   -- id 10, bil 5, returneret, ingen skadesrapport
    (4, 6, 1, 4, '2026-05-01', '2026-11-01', NULL, 6,  2299.00),   -- id 11, bil 6, returneret, skadesrapport ikke afsluttet
    (5, 7, 1, 4, '2026-02-15', '2026-08-15', NULL, 6,  4999.00),   -- id 12, bil 7, returneret, skadesrapport afsluttet
    (6, 8, 1, 4, '2026-12-03', NULL,         NULL, 3,  5499.00),   -- id 13, bil 8, starter 2026-12-03 (klar til afhentning)
    (2, 9, 1, 4, '2027-01-04', NULL,         NULL, 12, 3299.00),   -- id 14, bil 9, starter 2027-01-04 (reserveret)
    (3, 1, 1, 4, '2026-11-10', '2026-11-12', '2026-11-12 10:15:00', 6, 2999.00);  -- id 15, bil 1, ANNULLERET

-- Seneste række pr. bil (changed_at) er bilens nuværende status
INSERT INTO car_status_log (car_id, changed_at, status)
VALUES  -- Bil 1: AVAILABLE (annulleret kontrakt 15)
        (1,  '2026-11-10 10:00:00', 'RENTED'),
        (1,  '2026-11-12 10:15:00', 'AVAILABLE'),
        (1,  '2026-11-20 09:00:00', 'AVAILABLE'),
        -- Bil 2: RENTED
        (2,  '2026-11-20 09:00:00', 'AVAILABLE'),
        (2,  '2026-11-24 10:00:00', 'RENTED'),
        -- Bil 3: SOLD
        (3,  '2025-02-20 09:00:00', 'AVAILABLE'),
        (3,  '2025-03-01 10:00:00', 'RENTED'),
        (3,  '2025-09-01 12:00:00', 'RETURNED'),
        (3,  '2025-09-05 09:00:00', 'AVAILABLE'),
        (3,  '2026-06-15 13:00:00', 'SOLD'),
        -- Bil 4: RENTED (periode udløbet, ikke returneret)
        (4,  '2026-05-20 09:00:00', 'AVAILABLE'),
        (4,  '2026-05-25 10:00:00', 'RENTED'),
        -- Bil 5: RETURNED
        (5,  '2026-05-15 09:00:00', 'AVAILABLE'),
        (5,  '2026-05-20 10:00:00', 'RENTED'),
        (5,  '2026-11-20 14:00:00', 'RETURNED'),
        -- Bil 6: DAMAGED
        (6,  '2026-04-25 09:00:00', 'AVAILABLE'),
        (6,  '2026-05-01 10:00:00', 'RENTED'),
        (6,  '2026-11-01 12:00:00', 'RETURNED'),
        (6,  '2026-11-02 11:00:00', 'DAMAGED'),
        -- Bil 7: UNDER_REPAIR
        (7,  '2026-02-10 09:00:00', 'AVAILABLE'),
        (7,  '2026-02-15 10:00:00', 'RENTED'),
        (7,  '2026-08-15 12:00:00', 'RETURNED'),
        (7,  '2026-08-16 11:00:00', 'DAMAGED'),
        (7,  '2026-11-25 08:30:00', 'UNDER_REPAIR'),
        -- Bil 8: READY_FOR_PICKUP
        (8,  '2026-11-15 09:00:00', 'AVAILABLE'),
        (8,  '2026-12-01 08:00:00', 'READY_FOR_PICKUP'),
        -- Bil 9: RESERVED
        (9,  '2026-11-15 09:00:00', 'AVAILABLE'),
        (9,  '2026-11-28 15:00:00', 'RESERVED'),
        -- Bil 10: DISCHARGED
        (10, '2024-06-01 09:00:00', 'AVAILABLE'),
        (10, '2026-10-01 09:00:00', 'DISCHARGED');

-- Rapporter på kontrakt 2, 4, 5, 6, 8, 11 og 12
-- Fri til dropdownen (afsluttet uden rapport): kontrakt 3, 7, 9 og 10
INSERT INTO damage_report (contract_id, user_id, date, finished)
VALUES
    (2,  5, '2026-03-02', TRUE),    -- report 1
    (4,  5, '2026-09-02', TRUE),    -- report 2
    (5,  5, '2025-07-11', TRUE),    -- report 3
    (6,  5, '2025-12-02', FALSE),   -- report 4 (ingen skader, til test af tom liste)
    (11, 5, '2026-11-02', FALSE),   -- report 5 (bil 6, DAMAGED, ikke afsluttet)
    (12, 5, '2026-08-16', TRUE),    -- report 6 (bil 7, UNDER_REPAIR)
    (8,  5, '2025-09-02', TRUE);    -- report 7 (bil 3, ingen skader)

INSERT INTO damage (damage_report_id, description, repair_cost)
VALUES
    (1, 'Paint damage, front bumper',          1500.00),
    (1, 'Scratched alloy wheel, rear left',     400.00),
    (1, 'Cracked windscreen',                  3000.00),
    (2, 'Scratched alloy wheel, front right',   400.00),
    (2, 'Dent in driver door',                 1500.00),
    (3, 'Paint damage, tailgate',              1500.00),
    (5, 'Broken side mirror, right',           1200.00),
    (5, 'Scratch along passenger side',        2500.00),
    (6, 'Damaged rear bumper',                 4500.00),
    (6, 'Cracked headlight, left',             3200.00);