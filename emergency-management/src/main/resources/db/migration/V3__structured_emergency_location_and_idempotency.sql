ALTER TABLE emergencies ADD COLUMN admin_division VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN admin_district VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN admin_area VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN admin_sub_area VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN admin_ward VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN locality VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN landmark VARCHAR(255);
ALTER TABLE emergencies ADD COLUMN submission_key UUID;

CREATE UNIQUE INDEX idx_emergencies_submission_key ON emergencies(submission_key)
WHERE submission_key IS NOT NULL;
