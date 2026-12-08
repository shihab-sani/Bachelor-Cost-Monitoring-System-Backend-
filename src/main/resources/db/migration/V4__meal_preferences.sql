ALTER TABLE members ADD COLUMN meal_preference VARCHAR(20) NOT NULL DEFAULT 'NONE';
ALTER TABLE members ADD COLUMN custom_meal_counts JSONB NOT NULL DEFAULT '{}'::jsonb;

-- Drop old columns since we are moving to dynamic types
ALTER TABLE members DROP COLUMN IF EXISTS default_lunch;
ALTER TABLE members DROP COLUMN IF EXISTS default_dinner;