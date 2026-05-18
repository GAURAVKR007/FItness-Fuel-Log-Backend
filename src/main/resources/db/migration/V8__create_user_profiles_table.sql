ALTER TABLE users
DROP COLUMN full_name;

ALTER TABLE users
DROP COLUMN birth_date;


CREATE TABLE user_profiles
(

    id UUID PRIMARY KEY,

    user_id UUID NOT NULL UNIQUE,

    full_name VARCHAR(255) NOT NULL,

    birth_date DATE NOT NULL,

    gender VARCHAR(50) NOT NULL,

    height_cm DOUBLE PRECISION,

    current_weight_kg DOUBLE PRECISION,

    goal_weight_kg DOUBLE PRECISION,

    activity_level VARCHAR(50),

    goal_type VARCHAR(50),

    weekly_goal_rate DOUBLE PRECISION,

    onboarding_step VARCHAR(50) NOT NULL,

    onboarding_completed BOOLEAN NOT NULL,

    onboarding_completed_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_user_profiles_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE
);