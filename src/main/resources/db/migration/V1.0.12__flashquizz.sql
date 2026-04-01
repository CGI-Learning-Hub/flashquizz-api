create table if not exists avatar (
    game_user_id bigint not null,
    eyes smallint not null,
    mouth smallint not null,
    primary key (game_user_id)
);

alter table avatar
    drop constraint if exists FK_avatar_game_user;

alter table if exists avatar
    add constraint FK_avatar_game_user
    foreign key (game_user_id)
    references game_user
    on delete cascade;

ALTER TABLE question DROP CONSTRAINT question_type_check;
ALTER TABLE question ADD CONSTRAINT question_type_check CHECK (type between 0 and 4);
ALTER TABLE game_response ADD COLUMN word_cloud_answer VARCHAR(255);
ALTER TABLE question ADD COLUMN color_palette VARCHAR(50);
ALTER TABLE question ADD COLUMN max_words INTEGER;