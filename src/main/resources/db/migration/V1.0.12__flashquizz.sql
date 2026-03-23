ALTER TABLE question DROP CONSTRAINT question_type_check;
ALTER TABLE question ADD CONSTRAINT question_type_check CHECK (type between 0 and 4);
ALTER TABLE game_response ADD COLUMN word_cloud_answer VARCHAR(255);
ALTER TABLE question ADD COLUMN color_palette VARCHAR(50);
ALTER TABLE question ADD COLUMN max_words INTEGER;