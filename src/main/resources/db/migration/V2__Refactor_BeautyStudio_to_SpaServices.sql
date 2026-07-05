-- Flyway Migration: Refactor Beauty Studio to Spa Services
-- This migration renames tables and columns to support the Spa & Wellness domain

-- 1. Rename beauty_service table to treatment
ALTER TABLE beauty_service RENAME TO treatment;

-- 2. Rename service_specialist join table to treatment_specialist
ALTER TABLE service_specialist RENAME TO treatment_specialist;

-- 3. Rename beauty_studio table to spa_studio
ALTER TABLE beauty_studio RENAME TO spa_studio;

-- 4. Update foreign key column in specialist table
ALTER TABLE specialist RENAME COLUMN beauty_studio_id TO spa_studio_id;

-- 5. Update foreign key column in receptionist table
ALTER TABLE receptionist RENAME COLUMN beauty_studio_id TO spa_studio_id;

-- 6. Update foreign key column in appointment table (service_id to treatment_id)
ALTER TABLE appointment RENAME COLUMN service_id TO treatment_id;

-- 7. Update foreign key constraint names (if they exist)
-- Update specialist table constraints
ALTER TABLE specialist DROP CONSTRAINT IF EXISTS fk_specialist_beauty_studio;
ALTER TABLE specialist ADD CONSTRAINT fk_specialist_spa_studio FOREIGN KEY (spa_studio_id) REFERENCES spa_studio(id);

-- Update receptionist table constraints
ALTER TABLE receptionist DROP CONSTRAINT IF EXISTS fk_receptionist_beauty_studio;
ALTER TABLE receptionist ADD CONSTRAINT fk_receptionist_spa_studio FOREIGN KEY (spa_studio_id) REFERENCES spa_studio(id);

-- Update appointment table constraints
ALTER TABLE appointment DROP CONSTRAINT IF EXISTS fk_appointment_service;
ALTER TABLE appointment ADD CONSTRAINT fk_appointment_treatment FOREIGN KEY (treatment_id) REFERENCES treatment(id);

-- 8. Update join table constraint (treatment_specialist)
-- This assumes the join table has constraints linking to the old table names
ALTER TABLE treatment_specialist DROP CONSTRAINT IF EXISTS fk_service_specialist_service;
ALTER TABLE treatment_specialist DROP CONSTRAINT IF EXISTS fk_service_specialist_specialist;
ALTER TABLE treatment_specialist ADD CONSTRAINT fk_treatment_specialist_treatment FOREIGN KEY (treatment_id) REFERENCES treatment(id);
ALTER TABLE treatment_specialist ADD CONSTRAINT fk_treatment_specialist_specialist FOREIGN KEY (specialist_id) REFERENCES specialist(id);

-- 9. Verify the migrations by checking table structure (optional, for logging)
-- SELECT * FROM information_schema.tables WHERE table_name IN ('treatment', 'spa_studio', 'treatment_specialist');
