CREATE SEQUENCE template_quizz_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE template_quizz (
                                id BIGINT DEFAULT nextval('template_quizz_seq') PRIMARY KEY,
                                quizz_id BIGINT NOT NULL UNIQUE REFERENCES quizz(id) ON DELETE CASCADE,
                                description TEXT
);
ALTER TABLE quizz ALTER COLUMN author_id DROP NOT NULL;
ALTER TABLE quizz ALTER COLUMN image DROP NOT NULL;