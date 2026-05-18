CREATE TABLE weight_logs
(

    id UUID PRIMARY KEY,

    user_id UUID NOT NULL,

    weight_kg NUMERIC(5,2) NOT NULL,

    logged_at TIMESTAMP NOT NULL,

    source VARCHAR(50) NOT NULL,

    created_at TIMESTAMP,

    updated_at TIMESTAMP,

    CONSTRAINT fk_weight_logs_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE
);