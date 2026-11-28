-- Seed data for Spa domain: admin, studios, professions, specialists, receptionist and treatments
-- Idempotent inserts (safe to run multiple times)

-- Demo credentials:
-- Admin email: admin@spaservices.bg
-- Admin password: Admin123!
-- Staff password: Spa12345!

-- 1) Admin user
INSERT INTO users (email, name, password, phone, role)
SELECT 'admin@spaservices.bg', 'System Admin', '$2a$10$UtvypdwgGiqXE65dNTGX3OUbbjXkn9AQcWDcS4DomSjnI425voVz6', '0899123456', 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@spaservices.bg'
);

INSERT INTO admin (id)
SELECT u.id
FROM users u
WHERE u.email = 'admin@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM admin a WHERE a.id = u.id);

-- 2) Spa studios
INSERT INTO spa_studio (name, address, manager_id)
SELECT 'Aqua Harmony Spa', 'Sofia, Vitosha Blvd 120', u.id
FROM users u
WHERE u.email = 'admin@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM spa_studio s WHERE s.name = 'Aqua Harmony Spa');

INSERT INTO spa_studio (name, address, manager_id)
SELECT 'Zen Garden Wellness', 'Plovdiv, Knyaz Alexander 45', u.id
FROM users u
WHERE u.email = 'admin@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM spa_studio s WHERE s.name = 'Zen Garden Wellness');

-- 3) Professions
INSERT INTO professions (name)
SELECT 'Масажист' WHERE NOT EXISTS (SELECT 1 FROM professions p WHERE p.name = 'Масажист');

INSERT INTO professions (name)
SELECT 'Козметик' WHERE NOT EXISTS (SELECT 1 FROM professions p WHERE p.name = 'Козметик');

INSERT INTO professions (name)
SELECT 'Терапевт' WHERE NOT EXISTS (SELECT 1 FROM professions p WHERE p.name = 'Терапевт');

INSERT INTO professions (name)
SELECT 'Кинезитерапевт' WHERE NOT EXISTS (SELECT 1 FROM professions p WHERE p.name = 'Кинезитерапевт');

-- 4) Specialist users
INSERT INTO users (email, name, password, phone, role)
SELECT 'stefan.massage@spaservices.bg', 'Стефан Георгиев', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0888123456', 'SPECIALIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'stefan.massage@spaservices.bg');

INSERT INTO users (email, name, password, phone, role)
SELECT 'maria.skin@spaservices.bg', 'Мария Иванова', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0898234567', 'SPECIALIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'maria.skin@spaservices.bg');

INSERT INTO users (email, name, password, phone, role)
SELECT 'nikolay.therapy@spaservices.bg', 'Николай Петров', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0879345678', 'SPECIALIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'nikolay.therapy@spaservices.bg');

INSERT INTO users (email, name, password, phone, role)
SELECT 'elena.kinez@spaservices.bg', 'Елена Димитрова', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0889456789', 'SPECIALIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'elena.kinez@spaservices.bg');

-- 5) Specialists in studios with profession
INSERT INTO specialist (id, profession_id, spa_studio_id)
SELECT u.id, p.id, s.id
FROM users u
JOIN professions p ON p.name = 'Масажист'
JOIN spa_studio s ON s.name = 'Aqua Harmony Spa'
WHERE u.email = 'stefan.massage@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM specialist sp WHERE sp.id = u.id);

INSERT INTO specialist (id, profession_id, spa_studio_id)
SELECT u.id, p.id, s.id
FROM users u
JOIN professions p ON p.name = 'Козметик'
JOIN spa_studio s ON s.name = 'Aqua Harmony Spa'
WHERE u.email = 'maria.skin@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM specialist sp WHERE sp.id = u.id);

INSERT INTO specialist (id, profession_id, spa_studio_id)
SELECT u.id, p.id, s.id
FROM users u
JOIN professions p ON p.name = 'Терапевт'
JOIN spa_studio s ON s.name = 'Zen Garden Wellness'
WHERE u.email = 'nikolay.therapy@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM specialist sp WHERE sp.id = u.id);

INSERT INTO specialist (id, profession_id, spa_studio_id)
SELECT u.id, p.id, s.id
FROM users u
JOIN professions p ON p.name = 'Кинезитерапевт'
JOIN spa_studio s ON s.name = 'Zen Garden Wellness'
WHERE u.email = 'elena.kinez@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM specialist sp WHERE sp.id = u.id);

-- 6) Receptionist users
INSERT INTO users (email, name, password, phone, role)
SELECT 'reception.aqua@spaservices.bg', 'Анна Костова', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0898567890', 'RECEPTIONIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'reception.aqua@spaservices.bg');

INSERT INTO users (email, name, password, phone, role)
SELECT 'reception.zen@spaservices.bg', 'Виктория Илиева', '$2a$10$Sf0zuo3kG85A.q3NbGxLG.ALR5KOo4tPIv4ejb2OOVtY3xbnZVkka', '0888678901', 'RECEPTIONIST'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'reception.zen@spaservices.bg');

INSERT INTO receptionist (id, spa_studio_id)
SELECT u.id, s.id
FROM users u
JOIN spa_studio s ON s.name = 'Aqua Harmony Spa'
WHERE u.email = 'reception.aqua@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM receptionist r WHERE r.id = u.id);

INSERT INTO receptionist (id, spa_studio_id)
SELECT u.id, s.id
FROM users u
JOIN spa_studio s ON s.name = 'Zen Garden Wellness'
WHERE u.email = 'reception.zen@spaservices.bg'
  AND NOT EXISTS (SELECT 1 FROM receptionist r WHERE r.id = u.id);

-- 7) Treatments
INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Relax Massage', 'Full body anti-stress massage', 60, 85.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Relax Massage');

INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Deep Tissue Massage', 'Deep pressure therapy for muscle recovery', 75, 105.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Deep Tissue Massage');

INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Hydrating Facial', 'Intense hydration and skin glow', 50, 79.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Hydrating Facial');

INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Detox Body Ritual', 'Body scrub and detox wrap', 90, 129.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Detox Body Ritual');

INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Aromatherapy Session', 'Relaxation with essential oils', 45, 69.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Aromatherapy Session');

INSERT INTO treatment (name, description, duration_in_minutes, price)
SELECT 'Therapeutic Back Care', 'Back pain relief and mobility improvement', 55, 89.00
WHERE NOT EXISTS (SELECT 1 FROM treatment t WHERE t.name = 'Therapeutic Back Care');

-- 8) Assign treatments to specialists
DO $$
BEGIN
    IF to_regclass('public.service_specialist') IS NOT NULL THEN
        INSERT INTO service_specialist (service_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'stefan.massage@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Relax Massage', 'Deep Tissue Massage', 'Aromatherapy Session')
          AND NOT EXISTS (
              SELECT 1 FROM service_specialist ss WHERE ss.service_id = t.id AND ss.specialist_id = s.id
          );

        INSERT INTO service_specialist (service_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'maria.skin@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Hydrating Facial', 'Detox Body Ritual')
          AND NOT EXISTS (
              SELECT 1 FROM service_specialist ss WHERE ss.service_id = t.id AND ss.specialist_id = s.id
          );

        INSERT INTO service_specialist (service_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'nikolay.therapy@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Therapeutic Back Care', 'Deep Tissue Massage')
          AND NOT EXISTS (
              SELECT 1 FROM service_specialist ss WHERE ss.service_id = t.id AND ss.specialist_id = s.id
          );

        INSERT INTO service_specialist (service_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'elena.kinez@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Therapeutic Back Care', 'Aromatherapy Session')
          AND NOT EXISTS (
              SELECT 1 FROM service_specialist ss WHERE ss.service_id = t.id AND ss.specialist_id = s.id
          );
    ELSIF to_regclass('public.treatment_specialist') IS NOT NULL THEN
        INSERT INTO treatment_specialist (treatment_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'stefan.massage@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Relax Massage', 'Deep Tissue Massage', 'Aromatherapy Session')
          AND NOT EXISTS (
              SELECT 1 FROM treatment_specialist ts WHERE ts.treatment_id = t.id AND ts.specialist_id = s.id
          );

        INSERT INTO treatment_specialist (treatment_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'maria.skin@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Hydrating Facial', 'Detox Body Ritual')
          AND NOT EXISTS (
              SELECT 1 FROM treatment_specialist ts WHERE ts.treatment_id = t.id AND ts.specialist_id = s.id
          );

        INSERT INTO treatment_specialist (treatment_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'nikolay.therapy@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Therapeutic Back Care', 'Deep Tissue Massage')
          AND NOT EXISTS (
              SELECT 1 FROM treatment_specialist ts WHERE ts.treatment_id = t.id AND ts.specialist_id = s.id
          );

        INSERT INTO treatment_specialist (treatment_id, specialist_id)
        SELECT t.id, s.id
        FROM treatment t
        JOIN users u ON u.email = 'elena.kinez@spaservices.bg'
        JOIN specialist s ON s.id = u.id
        WHERE t.name IN ('Therapeutic Back Care', 'Aromatherapy Session')
          AND NOT EXISTS (
              SELECT 1 FROM treatment_specialist ts WHERE ts.treatment_id = t.id AND ts.specialist_id = s.id
          );
    END IF;
END $$;