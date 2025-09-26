ALTER TABLE IF EXISTS quizz DROP COLUMN IF EXISTS deleted;

ALTER TABLE IF EXISTS quizz ADD COLUMN IF NOT EXISTS trash boolean NOT NULL DEFAULT FALSE;

ALTER TABLE IF EXISTS quizz ADD COLUMN IF NOT EXISTS deleted_at timestamp NULL;

ALTER TABLE IF EXISTS question ADD COLUMN IF NOT EXISTS deleted_at timestamp NULL;

ALTER TABLE IF EXISTS game_user ADD COLUMN IF NOT EXISTS creation_date timestamp NULL;

-- Update game users already exists before this script
UPDATE game_user
    SET creation_date = NOW()
    WHERE creation_date IS NULL;

ALTER TABLE IF EXISTS game_user ALTER COLUMN creation_date SET NOT NULL;

ALTER TABLE IF EXISTS question ADD COLUMN IF NOT EXISTS creation_date timestamp NULL;

-- Update question already exists before this script
UPDATE question
    SET creation_date = NOW()
    WHERE creation_date IS NULL;

ALTER TABLE IF EXISTS question ALTER COLUMN creation_date SET NOT NULL;
