-- 1. Add proper local created_date column
ALTER TABLE meal_types ADD COLUMN IF NOT EXISTS created_date DATE;

-- Backfill created_date using Dhaka local timezone
UPDATE meal_types
SET created_date = (created_at AT TIME ZONE 'Asia/Dhaka')::date
WHERE created_date IS NULL;

ALTER TABLE meal_types ALTER COLUMN created_date SET NOT NULL;
ALTER TABLE meal_types ALTER COLUMN created_date SET DEFAULT CURRENT_DATE;

-- 2. Backfill deleted_at for meal types that were deleted before V5 existed
UPDATE meal_types
SET deleted_at = (updated_at AT TIME ZONE 'Asia/Dhaka')::date
WHERE active = false AND deleted_at IS NULL;

-- 3. Deactivate duplicate active meal types with the same name (keep newest)
UPDATE meal_types mt1
SET active = false,
    deleted_at = CURRENT_DATE
WHERE mt1.active = true
  AND EXISTS (
    SELECT 1 FROM meal_types mt2
    WHERE mt2.house_id = mt1.house_id
      AND LOWER(TRIM(mt2.name)) = LOWER(TRIM(mt1.name))
      AND mt2.active = true
      AND (
        mt2.created_at > mt1.created_at
            OR (mt2.created_at = mt1.created_at AND mt2.id > mt1.id)
        )
);
