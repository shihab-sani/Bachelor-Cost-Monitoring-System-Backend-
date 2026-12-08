CREATE TABLE meal_types (
                            id UUID PRIMARY KEY,
                            house_id UUID NOT NULL REFERENCES houses(id),
                            name VARCHAR(50) NOT NULL,
                            active BOOLEAN NOT NULL DEFAULT TRUE,
                            sort_order INT NOT NULL DEFAULT 0,
                            created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                            updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                            version BIGINT NOT NULL DEFAULT 0
);

ALTER TABLE meal_entries DROP COLUMN lunch;
ALTER TABLE meal_entries DROP COLUMN dinner;
ALTER TABLE meal_entries ADD COLUMN meal_counts JSONB NOT NULL DEFAULT '{}'::jsonb;