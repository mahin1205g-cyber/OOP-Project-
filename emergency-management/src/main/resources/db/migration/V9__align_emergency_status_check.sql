-- Keep the database lifecycle constraint aligned with EmergencyStatus.
-- The prior constraint rejected PENDING, the status assigned to every new citizen report.
ALTER TABLE emergencies
    DROP CONSTRAINT IF EXISTS emergencies_status_check;

ALTER TABLE emergencies
    ADD CONSTRAINT emergencies_status_check
    CHECK (status IN (
        'PENDING',
        'APPROVED',
        'ASSIGNED',
        'ACCEPTED',
        'IN_PROGRESS',
        'RESOLVED',
        'REJECTED'
    )) NOT VALID;

-- Validate existing rows before Flyway commits; this preserves data and fails safely
-- if an unrecognized legacy value needs an explicit migration decision.
ALTER TABLE emergencies
    VALIDATE CONSTRAINT emergencies_status_check;
