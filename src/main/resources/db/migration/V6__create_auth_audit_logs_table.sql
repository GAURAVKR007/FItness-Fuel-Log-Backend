CREATE TABLE auth_audit_logs
(

    id UUID PRIMARY KEY,

    event_type VARCHAR(100) NOT NULL,

    user_id UUID,

    ip_address VARCHAR(255) NOT NULL,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_auth_audit_logs_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE SET NULL
);