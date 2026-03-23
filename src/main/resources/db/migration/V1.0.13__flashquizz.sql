CREATE TABLE template_quizz (
                                id BIGSERIAL PRIMARY KEY,
                                quizz_id BIGINT NOT NULL UNIQUE REFERENCES quizz(id) ON DELETE CASCADE,
                                description TEXT
);