CREATE TABLE nutrition_targets
(

    id UUID PRIMARY KEY,

    user_id UUID NOT NULL UNIQUE,

    bmr INTEGER NOT NULL,

    tdee INTEGER NOT NULL,

    target_calories INTEGER NOT NULL,

    protein_grams INTEGER NOT NULL,

    carbs_grams INTEGER NOT NULL,

    fats_grams INTEGER NOT NULL,

    water_liters NUMERIC(4,2) NOT NULL,

    calculated_at TIMESTAMP NOT NULL,

    created_at TIMESTAMP,

    updated_at TIMESTAMP,

    CONSTRAINT fk_nutrition_targets_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE
);