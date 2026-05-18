ALTER TABLE users
    ADD COLUMN auth_provider VARCHAR(50);

UPDATE users
SET auth_provider = 'LOCAL';

ALTER TABLE users
    ALTER COLUMN auth_provider SET NOT NULL;