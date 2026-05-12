CREATE TABLE password_reset_tokens (
                                       id UUID PRIMARY KEY,

                                       code VARCHAR(255) NOT NULL,

                                       user_id UUID NOT NULL,

                                       expiry_date TIMESTAMP NOT NULL,

                                       used BOOLEAN NOT NULL,

                                       created_at TIMESTAMP,

                                       updated_at TIMESTAMP,

                                       CONSTRAINT fk_password_reset_tokens_user
                                           FOREIGN KEY (user_id)
                                               REFERENCES users(id)
                                               ON DELETE CASCADE
);