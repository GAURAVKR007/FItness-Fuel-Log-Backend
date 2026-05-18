ALTER TABLE email_verification_tokens
DROP CONSTRAINT fk_email_verification_user;

ALTER TABLE email_verification_tokens
    ADD COLUMN email VARCHAR(255);

UPDATE email_verification_tokens evt
SET email = users.email
    FROM users
WHERE evt.user_id = users.id;

ALTER TABLE email_verification_tokens
    ALTER COLUMN email SET NOT NULL;

ALTER TABLE email_verification_tokens
DROP COLUMN user_id;

ALTER TABLE email_verification_tokens
    ADD COLUMN verified BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE email_verification_tokens
    ADD COLUMN verified_signup_token VARCHAR(255);