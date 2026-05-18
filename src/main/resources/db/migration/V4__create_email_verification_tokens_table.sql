CREATE TABLE email_verification_tokens
(

    id UUID PRIMARY KEY,

    user_id UUID NOT NULL,

    code VARCHAR(255) NOT NULL,

    used BOOLEAN NOT NULL,

    expiry_date TIMESTAMP NOT NULL,

    created_at TIMESTAMP,

    updated_at TIMESTAMP,

    CONSTRAINT fk_email_verification_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
);