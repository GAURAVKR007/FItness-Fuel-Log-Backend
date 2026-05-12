CREATE TABLE users (
                       id UUID PRIMARY KEY,

                       email VARCHAR(255) NOT NULL UNIQUE,

                       password VARCHAR(255) NOT NULL,

                       full_name VARCHAR(255) NOT NULL,

                       birth_date DATE,

                       enabled BOOLEAN NOT NULL,

                       created_at TIMESTAMP,

                       updated_at TIMESTAMP
);