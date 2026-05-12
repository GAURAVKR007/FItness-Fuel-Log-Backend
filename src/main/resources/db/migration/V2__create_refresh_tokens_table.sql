CREATE TABLE refresh_tokens (
                                id UUID PRIMARY KEY,

                                token VARCHAR(500) NOT NULL UNIQUE,

                                user_id UUID NOT NULL,

                                expiry_date TIMESTAMP NOT NULL,

                                revoked BOOLEAN NOT NULL,

                                created_at TIMESTAMP,

                                updated_at TIMESTAMP,

                                CONSTRAINT fk_refresh_tokens_user
                                    FOREIGN KEY (user_id)
                                        REFERENCES users(id)
                                        ON DELETE CASCADE
);