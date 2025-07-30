create sequence if not exists game_user_SEQ start with 1 increment by 50;

create table if not exists game_user (
                           id bigint not null,
                           username varchar(255) not null,
                           color varchar(255) not null,
                           points bigint,
                           external_id varchar(255),
                           game_id bigint not null,
                           primary key (id)
);

alter table game_user
  drop constraint if exists FK_gameuser_game;

alter table if exists game_user
    add constraint FK_gameuser_game
    foreign key (game_id)
    references game
    on delete cascade;
